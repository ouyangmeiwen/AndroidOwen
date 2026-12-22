param([switch]$Dump)
$adb = "$env:LOCALAPPDATA\Android\Sdk\platform-tools\adb.exe"
if (!(Test-Path $adb)) { $adb = "adb" }
$dir = Join-Path $PSScriptRoot "build\logs"
New-Item -ItemType Directory -Force $dir | Out-Null
$file = Join-Path $dir ("Owen-" + (Get-Date -Format yyyyMMdd-HHmmss) + ".log")
Write-Host $file
$options = @("-v","threadtime","-b","main")
if ($Dump) { $options += "-d" }
[Console]::OutputEncoding = [System.Text.Encoding]::UTF8
& $adb logcat @options "Owen:V" "*:S" | Tee-Object -FilePath $file
exit $LASTEXITCODE
