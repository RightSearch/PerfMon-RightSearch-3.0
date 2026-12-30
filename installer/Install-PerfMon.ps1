param(
    [Parameter(Position = 0)]
    [string]$JmeterHome = ""
)

$ErrorActionPreference = "Stop"
$BundleJarName = "jmeter-plugins-perfmon-3.0.1-all-in-one.jar"
$AgentZipName = "ServerAgent-Windows-Only-3.0.0.zip"

function Resolve-JmeterHome {
    param([string]$PathText)
    if ([string]::IsNullOrWhiteSpace($PathText)) { return $null }
    $candidate = $PathText.Trim().Trim('"').Trim("'")
    if (Test-Path -LiteralPath $candidate -PathType Leaf) {
        $item = Get-Item -LiteralPath $candidate
        if ($item.Name -ieq "jmeter.bat" -or $item.Name -ieq "jmeter") {
            $parent = Split-Path -Parent $item.FullName
            if ((Split-Path -Leaf $parent) -ieq "bin") { return (Split-Path -Parent $parent) }
        }
        return $null
    }
    if (Test-Path -LiteralPath $candidate -PathType Container) {
        $dir = (Resolve-Path -LiteralPath $candidate).Path
        if ((Test-Path -LiteralPath (Join-Path $dir "bin\jmeter.bat")) -and (Test-Path -LiteralPath (Join-Path $dir "lib\ext"))) {
            return $dir
        }
        if ((Split-Path -Leaf $dir) -ieq "bin" -and (Test-Path -LiteralPath (Join-Path $dir "jmeter.bat"))) {
            return (Split-Path -Parent $dir)
        }
    }
    return $null
}

function Find-JmeterCandidates {
    $result = New-Object System.Collections.Generic.List[string]
    $seen = @{}
    if ($env:JMETER_HOME) {
        $h = Resolve-JmeterHome $env:JMETER_HOME
        if ($h) { $key = $h.ToLowerInvariant(); if (-not $seen.ContainsKey($key)) { $seen[$key] = $true; $result.Add($h) } }
    }
    $roots = @("C:\", "D:\", [Environment]::GetFolderPath("Desktop"))
    foreach ($root in $roots) {
        if (-not (Test-Path -LiteralPath $root)) { continue }
        $dirs = Get-ChildItem -LiteralPath $root -Directory -ErrorAction SilentlyContinue |
            Where-Object { $_.Name -like "apache-jmeter*" -or $_.Name -like "jmeter-*" }
        foreach ($d in $dirs) {
            $h = Resolve-JmeterHome $d.FullName
            if ($h) { $key = $h.ToLowerInvariant(); if (-not $seen.ContainsKey($key)) { $seen[$key] = $true; $result.Add($h) } }
        }
    }
    $desktop = [Environment]::GetFolderPath("Desktop")
    if ($desktop -and (Test-Path -LiteralPath $desktop)) {
        $nested = Get-ChildItem -LiteralPath $desktop -Directory -Recurse -Depth 2 -ErrorAction SilentlyContinue |
            Where-Object { $_.Name -like "apache-jmeter*" }
        foreach ($d in $nested) {
            $h = Resolve-JmeterHome $d.FullName
            if ($h) { $key = $h.ToLowerInvariant(); if (-not $seen.ContainsKey($key)) { $seen[$key] = $true; $result.Add($h) } }
        }
    }
    return $result
}

Write-Host ""
Write-Host "============================================================" -ForegroundColor Cyan
Write-Host " PerfMon RightSearch 3.0.3 - 一键安装器 / One-Click Installer" -ForegroundColor Cyan
Write-Host "============================================================" -ForegroundColor Cyan
Write-Host "中文：安装器会自动识别并备份旧的 PerfMon 插件 JAR，不需要你手动寻找或删除；旧文件可恢复。"
Write-Host "EN:   The installer finds and backs up old PerfMon plugin JARs for you."
Write-Host "      You do not need to find or delete them manually; backups are reversible."
Write-Host ""

$sourceJar = Join-Path $PSScriptRoot $BundleJarName
$agentZip = Join-Path $PSScriptRoot $AgentZipName
if (-not (Test-Path -LiteralPath $sourceJar -PathType Leaf)) {
    throw "安装包缺少 $BundleJarName，请重新解压完整的安装 ZIP。 / Missing $BundleJarName. Please extract the complete installer ZIP again."
}
if ((Get-Item -LiteralPath $sourceJar).Length -lt 300000) {
    throw "安装包中的 $BundleJarName 不完整，请重新下载或重新解压。 / The bundled $BundleJarName is incomplete. Download and extract the ZIP again."
}

Write-Host ""
Write-Host "ServerAgent 使用说明 / How to use ServerAgent" -ForegroundColor Cyan
if (Test-Path -LiteralPath $agentZip -PathType Leaf) {
    Write-Host "本安装包已内置配套 Agent：$AgentZipName"
    Write-Host "The matching Agent is bundled in this installer package: $AgentZipName"
    Write-Host "Agent ZIP 位置 / Agent ZIP path: $agentZip"
} else {
    Write-Host "安装包中未找到 $AgentZipName，请从 GitHub Release 单独下载。"
    Write-Host "$AgentZipName was not found in this package; download it from the GitHub Release."
}
Write-Host "1. 本机监控：把 $AgentZipName 解压到独立文件夹（不要放进 JMeter 目录），"
Write-Host "   运行 startAgent.bat --tcp-port 4444 --udp-port 0，并保持窗口打开。"
Write-Host "   Local monitoring: extract $AgentZipName to a separate folder (not inside JMeter),"
Write-Host "   run startAgent.bat --tcp-port 4444 --udp-port 0 and keep that window open."
Write-Host "2. 监控其他 Windows 服务器：把解压后的整个文件夹复制到那台机器再运行；"
Write-Host "   确保该机器防火墙允许 TCP 4444 入站。"
Write-Host "   Remote monitoring: copy the extracted folder to that Windows server and run it there;"
Write-Host "   allow inbound TCP 4444 in that server's firewall."
Write-Host "3. 然后启动 JMeter，在 PerfMon 监听器里填写：主机 localhost（本机）或服务器 IP（远程），端口 4444。"
Write-Host "   Then start JMeter and set Host to localhost (local Agent) or the server IP (remote), Port 4444."
Write-Host "4. 若 Agent 没有启动，插件会显示中英文提示，不会抛出一屏 Java 异常。"
Write-Host "   If the Agent is not running, the plugin shows a bilingual notice instead of a Java error stack trace."
Write-Host ""

$homePath = Resolve-JmeterHome $JmeterHome
if (-not $homePath) {
    $found = @(Find-JmeterCandidates)
    if ($found.Count -eq 1) {
        $homePath = $found[0]
        Write-Host "自动找到 JMeter / Found JMeter automatically: $homePath" -ForegroundColor Green
    } elseif ($found.Count -gt 1) {
        Write-Host "找到多个 JMeter 目录，请选择要安装的编号 / Multiple JMeter folders found; choose one:" -ForegroundColor Yellow
        for ($i = 0; $i -lt $found.Count; $i++) { Write-Host ("  [{0}] {1}" -f ($i + 1), $found[$i]) }
        $choice = Read-Host "输入编号或粘贴 JMeter 安装目录 / Enter a number or paste the JMeter folder path"
        $num = 0
        if ([int]::TryParse($choice, [ref]$num) -and $num -ge 1 -and $num -le $found.Count) {
            $homePath = $found[$num - 1]
        } else {
            $homePath = Resolve-JmeterHome $choice
        }
    }
}

while (-not $homePath) {
    Write-Host ""
    Write-Host "没有自动找到 JMeter。请粘贴完整路径，或把 JMeter 文件夹拖到 Install-PerfMon.bat 上。" -ForegroundColor Yellow
    Write-Host "JMeter was not found automatically. Paste its full path, or drag the JMeter folder onto Install-PerfMon.bat."
    Write-Host "示例 / Example: D:\apache-jmeter-5.6.3  or  C:\apache-jmeter-5.6.3"
    $typed = Read-Host "JMeter 安装目录 / JMeter folder"
    $homePath = Resolve-JmeterHome $typed
    if (-not $homePath -and $typed) {
        Write-Host "这个路径不是有效的 JMeter 目录（应包含 bin\jmeter.bat 和 lib\ext）。 / Not a valid JMeter folder (expected bin\jmeter.bat and lib\ext). Try again." -ForegroundColor Yellow
    }
}

Write-Host ""
Write-Host "目标 JMeter / Target JMeter: $homePath" -ForegroundColor Green
$extDir = Join-Path $homePath "lib\ext"
if (-not (Test-Path -LiteralPath $extDir)) { throw "找不到 $extDir，这不是有效的 JMeter 目录。 / Cannot find $extDir. This is not a valid JMeter folder." }

# 避免在 JMeter 正在运行时移动/覆盖 JAR（Windows 会锁住文件）。
$running = @(Get-CimInstance Win32_Process -Filter "Name='java.exe'" -ErrorAction SilentlyContinue |
    Where-Object { $_.CommandLine -and $_.CommandLine.ToLowerInvariant().Contains($homePath.ToLowerInvariant()) -and $_.CommandLine -match 'ApacheJMeter|jmeter' })
if ($running.Count -gt 0) {
    throw "检测到这个 JMeter 正在运行，请先关闭所有 JMeter 窗口后再运行安装器。 / JMeter is running. Close all JMeter windows and run the installer again."
}

$oldJars = New-Object System.Collections.Generic.List[System.IO.FileInfo]
$perfmonJars = Get-ChildItem -LiteralPath $extDir -File -ErrorAction SilentlyContinue |
    Where-Object { $_.Name -match '(?i)perfmon.*\.jar$' }
foreach ($j in $perfmonJars) { $oldJars.Add($j) }

# 如果 lib/ext 里有一份公共库，而 lib 里也有同名公共库（之前解压位置不对产生的重复），
# 把 lib/ext 里那一份也备份走；lib 中的公共库保持不动，不影响其他 JMeter 插件。
$cmnExt = Get-ChildItem -LiteralPath $extDir -File -ErrorAction SilentlyContinue |
    Where-Object { $_.Name -match '(?i)^jmeter-plugins-cmn-jmeter-.*\.jar$' }
foreach ($j in $cmnExt) {
    if (Test-Path -LiteralPath (Join-Path $homePath ("lib\" + $j.Name))) {
        if (-not ($oldJars | Where-Object { $_.FullName -ieq $j.FullName })) { $oldJars.Add($j) }
    }
}

$stamp = Get-Date -Format "yyyyMMdd-HHmmss"
$backupDir = Join-Path $homePath ("backup\PerfMon-RightSearch\" + $stamp)
$moved = New-Object System.Collections.Generic.List[string]

if ($oldJars.Count -gt 0) {
    New-Item -ItemType Directory -Path $backupDir -Force | Out-Null
    Write-Host ""
    Write-Host "发现旧 PerfMon 相关 JAR，将移动到备份目录（不删除） / Old PerfMon JARs will be moved to backup (not deleted):" -ForegroundColor Yellow
    try {
        foreach ($j in $oldJars) {
            Move-Item -LiteralPath $j.FullName -Destination (Join-Path $backupDir $j.Name) -Force
            $moved.Add($j.Name)
            Write-Host ("  - " + $j.Name) -ForegroundColor Yellow
        }
    } catch {
        # 如果中途移动失败，尽量把已经移动的文件放回去
        foreach ($name in $moved) {
            $bak = Join-Path $backupDir $name
            if (Test-Path -LiteralPath $bak) { Move-Item -LiteralPath $bak -Destination (Join-Path $extDir $name) -Force -ErrorAction SilentlyContinue }
        }
        throw "无法移动旧插件 JAR（可能 JMeter 还在运行或文件被占用）：$($_.Exception.Message) / Could not move old plugin JARs: $($_.Exception.Message)"
    }
}

try {
    $destJar = Join-Path $extDir $BundleJarName
    Copy-Item -LiteralPath $sourceJar -Destination $destJar -Force
    $same = (Get-FileHash -LiteralPath $sourceJar).Hash -eq (Get-FileHash -LiteralPath $destJar).Hash
    if (-not $same) { throw "复制后的文件校验失败，请重新运行安装器。 / Hash check failed after copy. Run the installer again." }
} catch {
    # 安装失败时恢复旧插件，避免环境坏掉
    foreach ($name in $moved) {
        $bak = Join-Path $backupDir $name
        if (Test-Path -LiteralPath $bak) { Move-Item -LiteralPath $bak -Destination (Join-Path $extDir $name) -Force -ErrorAction SilentlyContinue }
    }
    throw "安装失败，旧插件已尝试恢复：$($_.Exception.Message) / Installation failed; previous JARs were restored where possible: $($_.Exception.Message)"
}

if ($moved.Count -gt 0) {
    $backupInfo = Join-Path $backupDir "backup-info.txt"
    $info = @(
        "PerfMon RightSearch 3.0.3 one-click installer automatic backup",
        "Backup time / 备份时间: $(Get-Date -Format 'yyyy-MM-dd HH:mm:ss')",
        "JMeter folder / 原 JMeter 目录: $homePath",
        "Files moved from lib/ext (not deleted) / 以下原 lib/ext 文件已被移到这里（未删除）:",
        ($moved | ForEach-Object { "  $_" })
    )
    Set-Content -LiteralPath $backupInfo -Value $info -Encoding UTF8
}

Write-Host ""
Write-Host "============================================================" -ForegroundColor Green
Write-Host " 安装完成 / Installation complete: $BundleJarName" -ForegroundColor Green
Write-Host "============================================================" -ForegroundColor Green
Write-Host "已安装到 / Installed to: $extDir"
if ($moved.Count -gt 0) {
    Write-Host "旧 JAR 已移动到备份目录（没有删除） / Old JARs moved to backup (not deleted):" -ForegroundColor Yellow
    Write-Host "  $backupDir" -ForegroundColor Yellow
    Write-Host "恢复旧版：先移除 all-in-one JAR，再把备份目录里的 JAR 复制回 lib\ext。 / To restore: remove the all-in-one JAR and copy backup JARs back to lib\ext."
} else {
    Write-Host "没有发现需要备份的旧 PerfMon 插件 JAR。 / No old PerfMon plugin JARs needed to be backed up."
}
Write-Host ""
Write-Host "请关闭原来的 JMeter 窗口，然后重新启动 JMeter。 / Close JMeter and start it again."
Write-Host "all-in-one JAR 已内置依赖，不需要在 lib\ 放其他 PerfMon 依赖。 / The all-in-one JAR bundles its dependencies; no extra PerfMon JARs are needed in lib\."
Write-Host "配套 ServerAgent 压缩包位于 / Bundled ServerAgent ZIP: $agentZip"
Write-Host "解压后运行 startAgent.bat --tcp-port 4444 --udp-port 0；使用说明见上方。 / Extract it and run startAgent.bat --tcp-port 4444 --udp-port 0; see the guide above."
Write-Host ""
