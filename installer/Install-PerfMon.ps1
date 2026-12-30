param(
    [Parameter(Position = 0)]
    [string]$JmeterHome = "",
    [Parameter(Position = 1)]
    [string]$Language = "bi"
)

$ErrorActionPreference = "Stop"
$BundleJarName = "jmeter-plugins-perfmon-3.0.1-all-in-one.jar"
$AgentZipName = "ServerAgent-Windows-Only-3.0.0.zip"

switch ($Language.ToLowerInvariant()) {
    "en" { $locale = "en" }
    "english" { $locale = "en" }
    "zh" { $locale = "zh" }
    "zh-cn" { $locale = "zh" }
    "chinese" { $locale = "zh" }
    default { $locale = "bi" }
}

function Write-Ui {
    param([string]$Zh, [string]$En, [string]$Color = "")
    $zhFirst = $true
    if ($locale -eq "en") { $zhFirst = $false }
    if ($zhFirst) {
        if ($Color) { Write-Host $Zh -ForegroundColor $Color } else { Write-Host $Zh }
    }
    if ($locale -ne "zh") {
        if ($Color) { Write-Host $En -ForegroundColor $Color } else { Write-Host $En }
    }
}

function Get-UiPrompt {
    param([string]$Zh, [string]$En)
    if ($locale -eq "en") { return $En }
    return $Zh
}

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

Write-Ui "" ""
Write-Ui "============================================================" "============================================================" -Color Cyan
Write-Ui " PerfMon RightSearch 3.0.2 - 一键安装器" " PerfMon RightSearch 3.0.2 - One-Click Installer" -Color Cyan
Write-Ui "============================================================" "============================================================" -Color Cyan
Write-Ui "安装器会自动识别并备份旧的 PerfMon 插件 JAR，不需要手动寻找或删除；旧文件可恢复。" "The installer finds and backs up old PerfMon plugin JARs for you. You do not need to find or delete them manually; backups are reversible."
Write-Ui ""

$sourceJar = Join-Path $PSScriptRoot $BundleJarName
$agentZip = Join-Path $PSScriptRoot $AgentZipName
if (-not (Test-Path -LiteralPath $sourceJar -PathType Leaf)) {
    throw "Missing $BundleJarName. / 安装包缺少 $BundleJarName，请重新解压完整的安装 ZIP。"
}
if ((Get-Item -LiteralPath $sourceJar).Length -lt 300000) {
    throw "The bundled $BundleJarName is incomplete. / 安装包中的 $BundleJarName 不完整，请重新下载或重新解压。"
}
$sourceHash = (Get-FileHash -LiteralPath $sourceJar).Hash

Write-Ui "" ""
Write-Ui "ServerAgent 使用说明" "How to use ServerAgent" -Color Cyan
if (Test-Path -LiteralPath $agentZip -PathType Leaf) {
    Write-Ui "本安装包已内置配套 Agent：$AgentZipName" "The matching Agent is bundled in this installer package: $AgentZipName"
    Write-Ui "ServerAgent 已内置最小 Java 运行时，不需要本机安装 JDK/JRE。" "ServerAgent includes a minimal Java runtime; no local JDK/JRE installation is required."
    Write-Ui "Agent ZIP 位置：$agentZip" "Agent ZIP path: $agentZip"
} else {
    Write-Ui "安装包中未找到 $AgentZipName，请从 GitHub Release 单独下载。" "$AgentZipName was not found in this package; download it from the GitHub Release."
}
Write-Ui "1. 本机监控：把 $AgentZipName 解压到简单路径下的独立文件夹（例如 D:\ServerAgent-3.0.0，建议不含中文、空格或特殊符号；不要放进 JMeter 目录），运行 startAgent.bat --tcp-port 4444 --udp-port 0，并保持窗口打开。启动脚本会自动使用内置 Java 运行时。" "1. Local monitoring: extract $AgentZipName to a separate folder under a simple path (for example D:\ServerAgent-3.0.0; avoid Chinese characters, spaces or unusual symbols; do not put it inside JMeter), run startAgent.bat --tcp-port 4444 --udp-port 0 and keep that window open. The launcher uses the bundled Java runtime automatically."
Write-Ui "2. 监控其他 Windows 服务器：把解压后的整个文件夹复制到那台机器再运行；确保该机器防火墙允许 TCP 4444 入站。" "2. Remote monitoring: copy the extracted folder to that Windows server and run it there; allow inbound TCP 4444 in that server's firewall."
Write-Ui "3. 然后启动 JMeter，在 PerfMon 监听器里填写：主机 localhost（本机）或服务器 IP（远程），端口 4444。" "3. Then start JMeter and set Host to localhost (local Agent) or the server IP (remote), Port 4444."
Write-Ui "4. 若 Agent 没有启动，插件会显示中英文提示，不会抛出一屏 Java 异常。" "4. If the Agent is not running, the plugin shows a bilingual notice instead of a Java error stack trace."
Write-Ui ""

$homePath = Resolve-JmeterHome $JmeterHome
if (-not $homePath) {
    $found = @(Find-JmeterCandidates)
    if ($found.Count -eq 1) {
        $homePath = $found[0]
        Write-Ui "自动找到 JMeter：$homePath" "Found JMeter automatically: $homePath" -Color Green
    } elseif ($found.Count -gt 1) {
        Write-Ui "找到多个 JMeter 目录，请选择要安装的编号：" "Multiple JMeter folders found; choose one:" -Color Yellow
        for ($i = 0; $i -lt $found.Count; $i++) { Write-Host ("  [{0}] {1}" -f ($i + 1), $found[$i]) }
        $choice = Read-Host (Get-UiPrompt "输入编号或粘贴 JMeter 安装目录" "Enter a number or paste the JMeter folder path")
        $num = 0
        if ([int]::TryParse($choice, [ref]$num) -and $num -ge 1 -and $num -le $found.Count) {
            $homePath = $found[$num - 1]
        } else {
            $homePath = Resolve-JmeterHome $choice
        }
    }
}

while (-not $homePath) {
    Write-Ui "" ""
    Write-Ui "没有自动找到 JMeter。请粘贴完整路径，或把 JMeter 文件夹拖到本安装器的 .bat 上。" "JMeter was not found automatically. Paste its full path, or drag the JMeter folder onto this installer's .bat."
    Write-Ui "示例：D:\apache-jmeter-5.6.3 或 C:\apache-jmeter-5.6.3" "Example: D:\apache-jmeter-5.6.3 or C:\apache-jmeter-5.6.3"
    $typed = Read-Host (Get-UiPrompt "JMeter 安装目录" "JMeter folder")
    $homePath = Resolve-JmeterHome $typed
    if (-not $homePath -and $typed) {
        Write-Ui "这个路径不是有效的 JMeter 目录（应包含 bin\jmeter.bat 和 lib\ext）。请重试。" "Not a valid JMeter folder (expected bin\jmeter.bat and lib\ext). Try again." -Color Yellow
    }
}

Write-Ui "" ""
Write-Ui "目标 JMeter：$homePath" "Target JMeter: $homePath" -Color Green
$extDir = Join-Path $homePath "lib\ext"
if (-not (Test-Path -LiteralPath $extDir)) {
    throw "Cannot find $extDir. / 找不到 $extDir，这不是有效的 JMeter 目录。"
}

# Avoid moving or overwriting JARs while JMeter is running (Windows locks them).
$running = @(Get-CimInstance Win32_Process -Filter "Name='java.exe'" -ErrorAction SilentlyContinue |
    Where-Object { $_.CommandLine -and $_.CommandLine.ToLowerInvariant().Contains($homePath.ToLowerInvariant()) -and $_.CommandLine -match 'ApacheJMeter|jmeter' })
if ($running.Count -gt 0) {
    throw "JMeter is running. Close all JMeter windows and run the installer again. / 检测到这个 JMeter 正在运行，请先关闭所有 JMeter 窗口后再运行安装器。"
}

$oldJars = New-Object System.Collections.Generic.List[System.IO.FileInfo]
$destJar = Join-Path $extDir $BundleJarName
$upToDate = $false
if (Test-Path -LiteralPath $destJar -PathType Leaf) {
    $upToDate = ((Get-FileHash -LiteralPath $destJar).Hash -eq $sourceHash)
}
$perfmonJars = Get-ChildItem -LiteralPath $extDir -File -ErrorAction SilentlyContinue |
    Where-Object { $_.Name -match '(?i)perfmon.*\.jar$' }
foreach ($j in $perfmonJars) {
    # Re-running the installer must not back up the current all-in-one JAR and overwrite it with the same file.
    if ($upToDate -and ($j.FullName -ieq $destJar)) { continue }
    $oldJars.Add($j)
}

# If lib/ext contains a duplicate shared library that also exists in lib, back it up too.
$cmnExt = Get-ChildItem -LiteralPath $extDir -File -ErrorAction SilentlyContinue |
    Where-Object { $_.Name -match '(?i)^jmeter-plugins-cmn-jmeter-.*\.jar$' }
foreach ($j in $cmnExt) {
    if (Test-Path -LiteralPath (Join-Path $homePath ("lib\" + $j.Name))) {
        if (-not ($oldJars | Where-Object { $_.FullName -ieq $j.FullName })) { $oldJars.Add($j) }
    }
}

$moved = New-Object System.Collections.Generic.List[string]

if ($oldJars.Count -gt 0) {
    $stamp = Get-Date -Format "yyyyMMdd-HHmmss-fff"
    $backupRoot = Join-Path $homePath "backup\PerfMon-RightSearch"
    $backupDir = Join-Path $backupRoot $stamp
    $suffix = 2
    while (Test-Path -LiteralPath $backupDir) {
        $backupDir = Join-Path $backupRoot ("$stamp-$suffix")
        $suffix++
    }
    New-Item -ItemType Directory -Path $backupDir -Force | Out-Null
    Write-Ui "" ""
    Write-Ui "发现旧 PerfMon 相关 JAR，将移动到备份目录（不删除）：" "Old PerfMon JARs will be moved to backup (not deleted):" -Color Yellow
    try {
        foreach ($j in $oldJars) {
            Move-Item -LiteralPath $j.FullName -Destination (Join-Path $backupDir $j.Name) -Force
            $moved.Add($j.Name)
            Write-Host ("  - " + $j.Name) -ForegroundColor Yellow
        }
    } catch {
        foreach ($name in $moved) {
            $bak = Join-Path $backupDir $name
            if (Test-Path -LiteralPath $bak) { Move-Item -LiteralPath $bak -Destination (Join-Path $extDir $name) -Force -ErrorAction SilentlyContinue }
        }
        throw "Could not move old plugin JARs (JMeter may be running or a file is locked): $($_.Exception.Message) / 无法移动旧插件 JAR：$($_.Exception.Message)"
    }
}

try {
    if (-not $upToDate) {
        Copy-Item -LiteralPath $sourceJar -Destination $destJar -Force
        $same = (Get-FileHash -LiteralPath $sourceJar).Hash -eq (Get-FileHash -LiteralPath $destJar).Hash
        if (-not $same) { throw "Hash check failed after copy. / 复制后的文件校验失败。" }
    }
} catch {
    foreach ($name in $moved) {
        $bak = Join-Path $backupDir $name
        if (Test-Path -LiteralPath $bak) { Move-Item -LiteralPath $bak -Destination (Join-Path $extDir $name) -Force -ErrorAction SilentlyContinue }
    }
    throw "Installation failed; previous JARs were restored where possible: $($_.Exception.Message) / 安装失败，旧插件已尝试恢复。"
}

if ($moved.Count -gt 0) {
    $backupInfo = Join-Path $backupDir "backup-info.txt"
    $info = @(
        "PerfMon RightSearch 3.0.2 one-click installer automatic backup",
        "Backup time / 备份时间: $(Get-Date -Format 'yyyy-MM-dd HH:mm:ss')",
        "JMeter folder / 原 JMeter 目录: $homePath",
        "Files moved from lib/ext (not deleted) / 以下原 lib/ext 文件已被移到这里（未删除）:",
        ($moved | ForEach-Object { "  $_" })
    )
    Set-Content -LiteralPath $backupInfo -Value $info -Encoding UTF8
}

if ($upToDate) {
    Write-Ui "" ""
    Write-Ui "已经安装了相同的 $BundleJarName，不需要重复安装，也没有重复覆盖文件。" "The same $BundleJarName is already installed; no reinstall or overwrite was needed."
    if ($moved.Count -gt 0) {
        Write-Ui "残留的旧 PerfMon 插件 JAR 已移到备份目录（没有删除）：" "Leftover old PerfMon plugin JARs were moved to backup (not deleted):" -Color Yellow
        Write-Host "  $backupDir" -ForegroundColor Yellow
        Write-Ui "请关闭并重新启动 JMeter，让 JMeter 重新加载 lib\ext。" "Close and restart JMeter so it reloads lib\ext."
    } else {
        Write-Ui "没有移动或修改任何文件。" "No files were moved or modified."
    }
    Write-Ui "" ""
    exit 0
}

Write-Ui "" ""
Write-Ui "============================================================" "============================================================" -Color Green
Write-Ui " 安装完成：只需要 $BundleJarName 这一个插件文件" " Installation complete: only $BundleJarName is needed" -Color Green
Write-Ui "============================================================" "============================================================" -Color Green
Write-Ui "已安装到：$extDir" "Installed to: $extDir"
if ($moved.Count -gt 0) {
    Write-Ui "旧 JAR 已移动到备份目录（没有删除）：" "Old JARs moved to backup (not deleted):" -Color Yellow
    Write-Host "  $backupDir" -ForegroundColor Yellow
    Write-Ui "恢复旧版：先移除 all-in-one JAR，再把备份目录里的 JAR 复制回 lib\ext。" "To restore: remove the all-in-one JAR and copy the backup JARs back to lib\ext."
} else {
    Write-Ui "没有发现需要备份的旧 PerfMon 插件 JAR。" "No old PerfMon plugin JARs needed to be backed up."
}
Write-Ui "" ""
Write-Ui "请关闭原来的 JMeter 窗口，然后重新启动 JMeter。" "Close JMeter and start it again."
Write-Ui "all-in-one JAR 已内置依赖，不需要在 lib\ 放其他 PerfMon 依赖。" "The all-in-one JAR bundles its dependencies; no extra PerfMon JARs are needed in lib\."
Write-Ui "配套 ServerAgent 压缩包位于：$agentZip" "Bundled ServerAgent ZIP: $agentZip"
Write-Ui "解压后运行 startAgent.bat --tcp-port 4444 --udp-port 0；使用说明见上方。" "Extract it and run startAgent.bat --tcp-port 4444 --udp-port 0; see the guide above."
Write-Ui "" ""
