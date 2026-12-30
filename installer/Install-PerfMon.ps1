param(
    [Parameter(Position = 0)]
    [string]$JmeterHome = "",
    [Parameter(Position = 1)]
    [string]$Language = "bi",
    [Parameter(Position = 2)]
    [string]$Action = "Menu",
    [Parameter(Position = 3)]
    [string]$PackageVersion = "",
    [switch]$ElevatedChild,
    [switch]$NoElevate
)

$ErrorActionPreference = "Stop"
$BundleJarName = "jmeter-plugins-perfmon-3.0.1-all-in-one.jar"
$AgentZipName = "ServerAgent-Windows-Only-3.0.0.zip"
if ([string]::IsNullOrWhiteSpace($PackageVersion)) {
    $versionFile = Join-Path $PSScriptRoot "VERSION.txt"
    if (Test-Path -LiteralPath $versionFile -PathType Leaf) {
        $PackageVersion = (Get-Content -LiteralPath $versionFile -Encoding UTF8 -TotalCount 1).Trim()
    }
    if ([string]::IsNullOrWhiteSpace($PackageVersion)) { $PackageVersion = "3.0.2" }
}
$hasBundledRuntime = Test-Path -LiteralPath (Join-Path $PSScriptRoot "RUNTIME-NOTICE.txt")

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

function Initialize-ConsoleFont {
    try {
        if (-not ("PerfMonConsoleFont" -as [type])) {
            Add-Type -TypeDefinition @"
using System;
using System.Runtime.InteropServices;
public static class PerfMonConsoleFont {
    [StructLayout(LayoutKind.Sequential, CharSet = CharSet.Unicode)]
    public struct CONSOLE_FONT_INFO_EX {
        public uint cbSize;
        public uint nFont;
        public short dwFontSizeX;
        public short dwFontSizeY;
        public uint FontFamily;
        public uint FontWeight;
        [MarshalAs(UnmanagedType.ByValTStr, SizeConst = 32)]
        public string FaceName;
    }
    [DllImport("kernel32.dll", SetLastError = true)]
    private static extern IntPtr GetStdHandle(int nStdHandle);
    [DllImport("kernel32.dll", SetLastError = true, CharSet = CharSet.Unicode)]
    private static extern bool GetCurrentConsoleFontEx(IntPtr hConsoleOutput, bool bMaximumWindow, ref CONSOLE_FONT_INFO_EX lpConsoleCurrentFontEx);
    [DllImport("kernel32.dll", SetLastError = true, CharSet = CharSet.Unicode)]
    private static extern bool SetCurrentConsoleFontEx(IntPtr hConsoleOutput, bool bMaximumWindow, ref CONSOLE_FONT_INFO_EX lpConsoleCurrentFontEx);
    public static bool SetFont(string faceName) {
        IntPtr h = GetStdHandle(-11);
        if (h == IntPtr.Zero || h == new IntPtr(-1)) return false;
        CONSOLE_FONT_INFO_EX info = new CONSOLE_FONT_INFO_EX();
        info.cbSize = (uint)Marshal.SizeOf(typeof(CONSOLE_FONT_INFO_EX));
        if (!GetCurrentConsoleFontEx(h, false, ref info)) return false;
        info.nFont = 0;
        info.FontFamily = 0;
        info.FontWeight = 0;
        info.FaceName = faceName;
        return SetCurrentConsoleFontEx(h, false, ref info);
    }
}
"@ -ErrorAction Stop
        }
        foreach ($face in @("NSimSun", "新宋体", "SimSun", "Microsoft YaHei", "Microsoft YaHei UI")) {
            if ([PerfMonConsoleFont]::SetFont($face)) { return }
        }
    } catch {
        # Font switching is best-effort; continue with the console's default font.
    }
}

function Finish {
    param([int]$Code = 0)
    if ($ElevatedChild) {
        Write-Host ""
        [void](Read-Host (Get-UiPrompt "按回车键关闭管理员安装器窗口" "Press Enter to close the administrator installer window"))
    }
    exit $Code
}

function Test-IsAdministrator {
    $identity = [Security.Principal.WindowsIdentity]::GetCurrent()
    $principal = New-Object Security.Principal.WindowsPrincipal($identity)
    return $principal.IsInRole([Security.Principal.WindowsBuiltInRole]::Administrator)
}

function Test-DirectoryWritable {
    param([string]$Dir)
    try {
        $probe = Join-Path $Dir (".perfmon-write-test-" + [guid]::NewGuid().ToString("N") + ".tmp")
        [IO.File]::WriteAllText($probe, "PerfMon installer write test")
        Remove-Item -LiteralPath $probe -Force -ErrorAction Stop
        return $true
    } catch {
        return $false
    }
}

function Ensure-JmeterWriteAccess {
    param([string]$HomePath, [string]$ActionName)
    $extDir = Join-Path $HomePath "lib\ext"
    if ((Test-DirectoryWritable $extDir) -and (Test-DirectoryWritable $HomePath)) { return }

    Write-Ui "" ""
    Write-Ui "没有权限修改 JMeter 目录：$HomePath" "No permission to modify the JMeter folder: $HomePath" -Color Yellow
    Write-Ui "安装/更新与恢复都需要修改 lib\ext 和 backup。放在 C 盘的用户可写目录（如 C:\apache-jmeter-5.6.3 或用户目录）通常不需要管理员权限；Program Files 等受保护目录需要管理员权限。" "Install/update and restore both need write access to lib\ext and backup. A user-writable folder on C: (for example C:\apache-jmeter-5.6.3 or a user folder) normally needs no administrator rights; protected locations such as Program Files do need administrator rights."
    if (Test-IsAdministrator) {
        Write-Ui "即使具有管理员权限仍然无法写入该目录。请检查目录权限、安全软件或文件是否被占用。" "The folder is still not writable even with administrator rights. Check folder permissions, security software or locked files." -Color Red
        Finish 1
    }
    if ($ElevatedChild -or $NoElevate) {
        Write-Ui "修改这个 JMeter 目录需要管理员权限。" "Administrator permission is required to modify this JMeter folder." -Color Yellow
        Finish 1
    }

    Write-Ui "" ""
    Write-Ui "需要管理员权限。是否现在弹出 Windows UAC 提示，并以管理员身份在新窗口中继续？[Y/N]" "Administrator permission is required. Show the Windows UAC prompt and continue as administrator in a new window now? [Y/N]" -Color Cyan
    $answer = Read-Host (Get-UiPrompt "输入 Y 继续，或输入 N 取消" "Enter Y to continue, or N to cancel")
    if ($null -eq $answer) { $answer = "" }
    $answer = $answer.Trim().ToLowerInvariant()
    if ($answer -ne "y" -and $answer -ne "yes") {
        Write-Ui "已取消。可以右键对应的 .bat 选择“以管理员身份运行”；或者把 JMeter 移到当前用户可写的目录（例如 C:\apache-jmeter-5.6.3）后重试。" "Cancelled. Right-click the .bat and choose 'Run as administrator', or move JMeter to a folder writable by the current user (for example C:\apache-jmeter-5.6.3) and try again."
        Finish 1
    }

    $argLine = @(
        '-NoProfile', '-ExecutionPolicy', 'Bypass', '-File', ('"' + $PSCommandPath + '"'),
        '-JmeterHome', ('"' + $HomePath + '"'), '-Language', $Language,
        '-Action', $ActionName, '-PackageVersion', ('"' + $PackageVersion + '"'), '-ElevatedChild'
    ) -join ' '
    try {
        Start-Process -FilePath 'powershell.exe' -Verb RunAs -ArgumentList $argLine -ErrorAction Stop | Out-Null
    } catch {
        Write-Ui "未获得管理员权限（UAC 已取消或被拒绝）。请右键对应的 .bat 选择“以管理员身份运行”，或把 JMeter 移到用户可写目录后重试。" "Administrator permission was not granted (UAC was cancelled or denied). Right-click the .bat and choose 'Run as administrator', or move JMeter to a user-writable folder and try again." -Color Yellow
        Finish 1
    }
    Write-Ui "已请求管理员权限，并将在新窗口中继续。请按新窗口的提示操作。" "Administrator permission was requested; continuing in a new window. Follow the prompts in that window."
    exit 0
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

function Select-JmeterHome {
    $homePath = Resolve-JmeterHome $JmeterHome
    if (-not $homePath) {
        $found = @(Find-JmeterCandidates)
        if ($found.Count -eq 1) {
            $homePath = $found[0]
            Write-Ui "自动找到 JMeter：$homePath" "Found JMeter automatically: $homePath" -Color Green
        } elseif ($found.Count -gt 1) {
            Write-Ui "找到多个 JMeter 目录，请选择：" "Multiple JMeter folders found; choose one:" -Color Yellow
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
    return $homePath
}

function Assert-JmeterNotRunning {
    param([string]$HomePath)
    $running = @(Get-CimInstance Win32_Process -Filter "Name='java.exe'" -ErrorAction SilentlyContinue |
        Where-Object { $_.CommandLine -and $_.CommandLine.ToLowerInvariant().Contains($HomePath.ToLowerInvariant()) -and $_.CommandLine -match 'ApacheJMeter|jmeter' })
    if ($running.Count -gt 0) {
        throw "JMeter is running. Close all JMeter windows and run the installer again. / 检测到这个 JMeter 正在运行，请先关闭所有 JMeter 窗口后再运行安装器。"
    }
}

function Invoke-Restore {
    $homePath = Select-JmeterHome
    $extDir = Join-Path $homePath "lib\ext"
    Write-Ui "" ""
    Write-Ui "目标 JMeter：$homePath" "Target JMeter: $homePath" -Color Green
    if (-not (Test-Path -LiteralPath $extDir)) {
        throw "Cannot find $extDir. / 找不到 $extDir，这不是有效的 JMeter 目录。"
    }
    Assert-JmeterNotRunning $homePath
    Ensure-JmeterWriteAccess $homePath "restore"

    $backupRoot = Join-Path $homePath "backup\PerfMon-RightSearch"
    $previousDir = Join-Path $backupRoot "Previous"
    $previousJars = @()
    if (Test-Path -LiteralPath $previousDir -PathType Container) {
        $previousJars = @(Get-ChildItem -LiteralPath $previousDir -File -Filter '*.jar' -ErrorAction SilentlyContinue | Sort-Object Name)
    }

    # Backward compatibility: earlier installer builds used timestamped backup folders.
    # Automatically promote the oldest such backup to the fixed Previous folder.
    if ($previousJars.Count -eq 0 -and (Test-Path -LiteralPath $backupRoot)) {
        $legacyBackups = @(Get-ChildItem -LiteralPath $backupRoot -Directory -ErrorAction SilentlyContinue |
            Where-Object {
                ($_.Name -match '^\d{8}-\d{6}') -and
                (@(Get-ChildItem -LiteralPath $_.FullName -File -Filter '*.jar' -ErrorAction SilentlyContinue).Count -gt 0)
            } | Sort-Object Name)
        if ($legacyBackups.Count -gt 0) {
            $legacyJars = @(Get-ChildItem -LiteralPath $legacyBackups[0].FullName -File -Filter '*.jar' | Sort-Object Name)
            if ($legacyJars.Count -gt 0) {
                New-Item -ItemType Directory -Path $previousDir -Force | Out-Null
                foreach ($j in $legacyJars) {
                    Copy-Item -LiteralPath $j.FullName -Destination (Join-Path $previousDir $j.Name) -Force
                }
                $previousJars = @(Get-ChildItem -LiteralPath $previousDir -File -Filter '*.jar' | Sort-Object Name)
                Write-Ui "已把旧安装器留下的最早备份整理到固定恢复文件夹：$previousDir" "The oldest backup from the earlier installer was organized into the fixed restore folder: $previousDir"
            }
        }
    }

    if ($previousJars.Count -eq 0) {
        Write-Ui "" ""
        Write-Ui "没有找到可恢复的旧插件备份。安装前可能没有旧 PerfMon 插件。" "No previous-plugin backup was found. There may have been no old PerfMon plugin before installation."
        Write-Ui "固定备份位置：$previousDir" "Fixed backup location: $previousDir"
        return
    }

    $backupNames = @($previousJars | ForEach-Object { $_.Name })
    $currentJars = @(Get-ChildItem -LiteralPath $extDir -File -ErrorAction SilentlyContinue |
        Where-Object { ($_.Name -match '(?i)perfmon.*\.jar$') -or ($backupNames -contains $_.Name) })

    $alreadyRestored = $true
    foreach ($bj in $previousJars) {
        $current = Join-Path $extDir $bj.Name
        if (-not (Test-Path -LiteralPath $current -PathType Leaf)) { $alreadyRestored = $false; break }
        if ((Get-FileHash -LiteralPath $current).Hash -ne (Get-FileHash -LiteralPath $bj.FullName).Hash) { $alreadyRestored = $false; break }
    }
    if ($alreadyRestored) {
        $extraCurrent = @($currentJars | Where-Object { $backupNames -notcontains $_.Name })
        if ($extraCurrent.Count -gt 0) { $alreadyRestored = $false }
    }
    if ($alreadyRestored) {
        Write-Ui "" ""
        Write-Ui "旧版插件已经恢复到 lib\ext，不需要重复恢复，文件没有改变。" "The previous plugin is already restored in lib\ext; no changes were needed."
        return
    }

    Write-Ui "" ""
    Write-Ui "将从固定的旧版备份恢复以下文件到 lib\ext：" "The following files will be restored from the fixed previous-plugin backup to lib\ext:" -Color Cyan
    foreach ($name in $backupNames) { Write-Host ("  - " + $name) -ForegroundColor Cyan }
    $currentJarNames = @($currentJars | ForEach-Object { $_.Name })
    if ($currentJarNames.Count -gt 0) {
        Write-Ui "当前 lib\ext 中的以下插件文件会先移到安全目录（不会删除）：" "Current plugin files in lib\ext will first be moved to a safety folder (not deleted):" -Color Yellow
        foreach ($name in $currentJarNames) { Write-Host ("  - " + $name) -ForegroundColor Yellow }
    }

    $stamp = Get-Date -Format "yyyyMMdd-HHmmss-fff"
    $removedRoot = Join-Path $homePath "backup\PerfMon-RightSearch-Removed"
    $removedDir = Join-Path $removedRoot $stamp
    $suffix = 2
    while (Test-Path -LiteralPath $removedDir) { $removedDir = Join-Path $removedRoot ("$stamp-$suffix"); $suffix++ }
    $moved = New-Object System.Collections.Generic.List[string]
    $copied = New-Object System.Collections.Generic.List[string]
    try {
        if ($currentJars.Count -gt 0) {
            New-Item -ItemType Directory -Path $removedDir -Force | Out-Null
            foreach ($j in $currentJars) {
                Move-Item -LiteralPath $j.FullName -Destination (Join-Path $removedDir $j.Name) -Force
                $moved.Add($j.Name)
            }
        }
        foreach ($bj in $previousJars) {
            $target = Join-Path $extDir $bj.Name
            Copy-Item -LiteralPath $bj.FullName -Destination $target -Force
            $copied.Add($bj.Name)
            if ((Get-FileHash -LiteralPath $target).Hash -ne (Get-FileHash -LiteralPath $bj.FullName).Hash) {
                throw "Hash check failed while restoring $($bj.Name)."
            }
        }
    } catch {
        foreach ($name in $copied) {
            $target = Join-Path $extDir $name
            if (Test-Path -LiteralPath $target) { Remove-Item -LiteralPath $target -Force -ErrorAction SilentlyContinue }
        }
        foreach ($name in $moved) {
            $source = Join-Path $removedDir $name
            if (Test-Path -LiteralPath $source) { Move-Item -LiteralPath $source -Destination (Join-Path $extDir $name) -Force -ErrorAction SilentlyContinue }
        }
        throw "Restore failed: $($_.Exception.Message) / 恢复失败：$($_.Exception.Message)"
    }

    if ($moved.Count -gt 0) {
        $info = @(
            "PerfMon RightSearch restore operation",
            "Restore time / 恢复时间: $(Get-Date -Format 'yyyy-MM-dd HH:mm:ss')",
            "JMeter folder / JMeter 目录: $homePath",
            "Restored from / 使用固定备份: $previousDir",
            "Current plugin files moved here (not deleted) / 当前插件已移到这里（未删除）:",
            ($moved | ForEach-Object { "  $_" })
        )
        Set-Content -LiteralPath (Join-Path $removedDir "restore-info.txt") -Value $info -Encoding UTF8
    }

    Write-Ui "" ""
    Write-Ui "============================================================" "============================================================" -Color Green
    Write-Ui " 恢复完成：旧插件已放回 lib\ext" " Restore complete: the previous plugin is back in lib\ext" -Color Green
    Write-Ui "============================================================" "============================================================" -Color Green
    Write-Ui "恢复来源：$previousDir" "Restored from: $previousDir"
    if ($moved.Count -gt 0) {
        Write-Ui "安装器之前放进去的插件已移到安全目录（没有删除）：" "The plugin previously installed by this installer was moved to a safety folder (not deleted):" -Color Yellow
        Write-Host "  $removedDir" -ForegroundColor Yellow
    }
    Write-Ui "请重新启动 JMeter。" "Start JMeter again."
    Write-Ui "" ""
}


function Show-AgentGuide {
    param([string]$AgentZip)
    Write-Ui "" ""
    Write-Ui "ServerAgent 使用说明" "How to use ServerAgent" -Color Cyan
    if (Test-Path -LiteralPath $AgentZip -PathType Leaf) {
        Write-Ui "本安装包已内置配套 Agent：$AgentZipName" "The matching Agent is bundled in this installer package: $AgentZipName"
        if ($hasBundledRuntime) {
            Write-Ui "ServerAgent 已内置最小 Java 运行时，不需要本机安装 JDK/JRE。" "ServerAgent includes a minimal Java runtime; no local JDK/JRE installation is required."
        } else {
            Write-Ui "这个第二版 ServerAgent 不内置 Java 运行时，运行它的机器需要安装 Java 8+。" "This second-edition ServerAgent does not include a Java runtime; the machine where it runs needs Java 8+."
        }
        Write-Ui "Agent ZIP 位置：$AgentZip" "Agent ZIP path: $AgentZip"
    } else {
        Write-Ui "安装包中未找到 $AgentZipName，请从 GitHub Release 单独下载。" "$AgentZipName was not found in this package; download it from the GitHub Release."
    }
    $runtimeZh = "启动脚本会自动使用内置 Java 运行时。"
    $runtimeEn = "The launcher uses the bundled Java runtime automatically."
    if (-not $hasBundledRuntime) {
        $runtimeZh = "需要本机已安装 Java 8+ 并能运行 java 命令。"
        $runtimeEn = "Java 8+ must be installed on that machine and available as the java command."
    }
    Write-Ui "1. 本机监控：把 $AgentZipName 解压到简单路径下的独立文件夹（例如 D:\ServerAgent-3.0.0，建议不含中文、空格或特殊符号；不要放进 JMeter 目录），运行 startAgent.bat --tcp-port 4444 --udp-port 0，并保持窗口打开。$runtimeZh" "1. Local monitoring: extract $AgentZipName to a separate folder under a simple path (for example D:\ServerAgent-3.0.0; avoid Chinese characters, spaces or unusual symbols; do not put it inside JMeter), run startAgent.bat --tcp-port 4444 --udp-port 0 and keep that window open. $runtimeEn"
    Write-Ui "2. 监控其他 Windows 服务器：把解压后的整个文件夹复制到那台机器再运行；确保该机器防火墙允许 TCP 4444 入站。" "2. Remote monitoring: copy the extracted folder to that Windows server and run it there; allow inbound TCP 4444 in that server's firewall."
    Write-Ui "3. 然后启动 JMeter，在 PerfMon 监听器里填写：主机 localhost（本机）或服务器 IP（远程），端口 4444。" "3. Then start JMeter and set Host to localhost (local Agent) or the server IP (remote), Port 4444."
    Write-Ui "4. 若 Agent 没有启动，插件会显示中英文提示，不会抛出一屏 Java 异常。" "4. If the Agent is not running, the plugin shows a bilingual notice instead of a Java error stack trace."
    Write-Ui ""
}

if ($locale -ne "en") { Initialize-ConsoleFont }

Write-Ui "" ""
Write-Ui "============================================================" "============================================================" -Color Cyan
Write-Ui " PerfMon RightSearch $PackageVersion - 一键安装器" " PerfMon RightSearch $PackageVersion - One-Click Installer" -Color Cyan
Write-Ui "============================================================" "============================================================" -Color Cyan
Write-Ui "支持安装/更新插件，以及从备份恢复安装前的旧插件。" "This installer can install/update the plugin or restore the previous plugin from backup."
Write-Ui "重要：请先关闭 JMeter。安装/恢复完成后再重新启动 JMeter。" "IMPORTANT: Close JMeter first. Start JMeter again only after installation/restore has finished." -Color Yellow

$operation = $Action.Trim().ToLowerInvariant()
if ($operation -eq "menu") {
    $invalidChoices = 0
    while ($true) {
        Write-Ui "" ""
        Write-Ui "请选择操作：" "Choose an action:" -Color Cyan
        Write-Ui "  [1] 安装或更新 PerfMon 插件（自动备份旧插件）" "  [1] Install or update the PerfMon plugin (automatically backs up old plugins)"
        Write-Ui "  [2] 恢复安装前的旧插件（从备份恢复）" "  [2] Restore the previous PerfMon plugin from backup"
        Write-Ui "  [0] 退出" "  [0] Exit"
        $choice = Read-Host (Get-UiPrompt "输入 1、2 或 0" "Enter 1, 2 or 0")
        if ($null -eq $choice) { $choice = "" }
        $choice = $choice.Trim()
        if ($choice -eq "1") { $operation = "install"; break }
        if ($choice -eq "2") { $operation = "restore"; break }
        if ($choice -eq "0") { $operation = "exit"; break }
        Write-Ui "输入无效，请输入 1、2 或 0。" "Invalid input; enter 1, 2 or 0." -Color Yellow
        $invalidChoices++
        if ($invalidChoices -ge 5) {
            throw "No valid menu choice was received. / 没有收到有效的菜单选项（应为 1、2 或 0）。"
        }
    }
}

if ($operation -eq "exit") { Finish 0 }
if ($operation -eq "restore") {
    Invoke-Restore
    Finish 0
}
if ($operation -ne "install") {
    throw "Unknown action: $Action / 未知操作：$Action"
}

$sourceJar = Join-Path $PSScriptRoot $BundleJarName
$agentZip = Join-Path $PSScriptRoot $AgentZipName
if (-not (Test-Path -LiteralPath $sourceJar -PathType Leaf)) {
    throw "Missing $BundleJarName. / 安装包缺少 $BundleJarName，请重新解压完整的安装 ZIP。"
}
if ((Get-Item -LiteralPath $sourceJar).Length -lt 300000) {
    throw "The bundled $BundleJarName is incomplete. / 安装包中的 $BundleJarName 不完整，请重新下载或重新解压。"
}
$sourceHash = (Get-FileHash -LiteralPath $sourceJar).Hash

Show-AgentGuide $agentZip

$homePath = Select-JmeterHome
$extDir = Join-Path $homePath "lib\ext"
Write-Ui "" ""
Write-Ui "目标 JMeter：$homePath" "Target JMeter: $homePath" -Color Green
if (-not (Test-Path -LiteralPath $extDir)) {
    throw "Cannot find $extDir. / 找不到 $extDir，这不是有效的 JMeter 目录。"
}
Assert-JmeterNotRunning $homePath
Ensure-JmeterWriteAccess $homePath "install"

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
        "PerfMon RightSearch $PackageVersion installer automatic backup",
        "Backup time / 备份时间: $(Get-Date -Format 'yyyy-MM-dd HH:mm:ss')",
        "JMeter folder / 原 JMeter 目录: $homePath",
        "Files moved from lib/ext (not deleted) / 以下原 lib/ext 文件已被移到这里（未删除）:",
        ($moved | ForEach-Object { "  $_" })
    )
    Set-Content -LiteralPath $backupInfo -Value $info -Encoding UTF8
}

# Keep a fixed, single restore point containing the plugin JARs moved during this install.
# The timestamped folder above remains as history; the menu's restore action reads only Previous.
$previousDir = Join-Path $homePath "backup\PerfMon-RightSearch\Previous"
$hasMovedPerfmon = @($moved | Where-Object { $_ -match '(?i)perfmon.*\.jar$' }).Count -gt 0
if ($moved.Count -gt 0 -and $hasMovedPerfmon) {
    if (Test-Path -LiteralPath $previousDir) { Remove-Item -LiteralPath $previousDir -Recurse -Force }
    New-Item -ItemType Directory -Path $previousDir -Force | Out-Null
    foreach ($name in $moved) {
        Copy-Item -LiteralPath (Join-Path $backupDir $name) -Destination (Join-Path $previousDir $name) -Force
    }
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
    Write-Ui "恢复旧版：重新运行本安装器并选择 [2] 恢复旧插件。" "To restore: run this installer again and choose [2] Restore previous plugin."
    Write-Ui "" ""
    Finish 0
}

Write-Ui "" ""
Write-Ui "============================================================" "============================================================" -Color Green
Write-Ui " 安装完成：只需要 $BundleJarName 这一个插件文件" " Installation complete: only $BundleJarName is needed" -Color Green
Write-Ui "============================================================" "============================================================" -Color Green
Write-Ui "已安装到：$extDir" "Installed to: $extDir"
if ($moved.Count -gt 0) {
    Write-Ui "旧 JAR 已移动到备份目录（没有删除）：" "Old JARs moved to backup (not deleted):" -Color Yellow
    Write-Host "  $backupDir" -ForegroundColor Yellow
    Write-Ui "恢复旧版：重新运行本安装器并选择 [2] 恢复旧插件；也可以手动把备份 JAR 复制回 lib\ext。" "To restore: run this installer again and choose [2] Restore previous plugin; you can also copy the backup JARs back to lib\ext manually."
} else {
    Write-Ui "没有发现需要备份的旧 PerfMon 插件 JAR。" "No old PerfMon plugin JARs needed to be backed up."
}
Write-Ui "" ""
Write-Ui "请关闭原来的 JMeter 窗口，然后重新启动 JMeter。" "Close JMeter and start it again."
Write-Ui "all-in-one JAR 已内置依赖，不需要在 lib\ 放其他 PerfMon 依赖。" "The all-in-one JAR bundles its dependencies; no extra PerfMon JARs are needed in lib\."
Write-Ui "配套 ServerAgent 压缩包位于：$agentZip" "Bundled ServerAgent ZIP: $agentZip"
Write-Ui "解压后运行 startAgent.bat --tcp-port 4444 --udp-port 0；使用说明见上方。" "Extract it and run startAgent.bat --tcp-port 4444 --udp-port 0; see the guide above."
Write-Ui "" ""
Finish 0
