$ErrorActionPreference = 'Stop'
Set-Location $PSScriptRoot
$jdk = "$PSScriptRoot\.tools\jdk-17.0.21.1+2\bin"
$bt = "$PSScriptRoot\.tools\android-15"
$android = "$PSScriptRoot\.tools\android-35\android.jar"
function Invoke-BuildStep($exe) {
    & $exe @args
    if ($LASTEXITCODE -ne 0) { throw "$exe failed" }
}
New-Item -ItemType Directory -Force build | Out-Null
$work = "build\$([guid]::NewGuid())"
New-Item -ItemType Directory "$work\classes" -Force | Out-Null
$manifest = Get-Content app/src/main/AndroidManifest.xml -Raw -Encoding UTF8
$manifest.Replace('<manifest ', '<manifest package="cn.owen.tasks" ') | Set-Content "$work\manifest.xml" -Encoding UTF8
Invoke-BuildStep "$bt\aapt2.exe" compile --dir app/src/main/res -o "$work\res.zip"
Invoke-BuildStep "$bt\aapt2.exe" link --java "$work\generated" -I $android --manifest "$work\manifest.xml" --min-sdk-version 23 --target-sdk-version 35 --version-code 1 --version-name 1.0 -o "$work\base.apk" "$work\res.zip"
[string[]]$sources = Get-ChildItem -Path app/src/main/java,"$work\generated" -Recurse -Filter *.java | Select-Object -ExpandProperty FullName
Invoke-BuildStep "$jdk\javac.exe" -g -encoding UTF-8 -source 8 -target 8 -bootclasspath "$android;$bt\core-lambda-stubs.jar" -d "$work\classes" @sources
Invoke-BuildStep "$jdk\jar.exe" cf "$work\code.jar" -C "$work\classes" .
Invoke-BuildStep "$jdk\java.exe" -cp "$bt\lib\d8.jar" com.android.tools.r8.D8 --min-api 23 --lib $android --output $work "$work\code.jar"
Invoke-BuildStep "$jdk\jar.exe" uf "$work\base.apk" -C $work classes.dex
Invoke-BuildStep "$bt\zipalign.exe" -f 4 "$work\base.apk" "$work\aligned.apk"
if (!(Test-Path debug.jks)) {
    Invoke-BuildStep "$jdk\keytool.exe" -genkeypair -keystore debug.jks -storepass android -keypass android -alias debug -keyalg RSA -validity 10000 -dname CN=AndroidDebug
}
Invoke-BuildStep "$jdk\java.exe" -jar "$bt\lib\apksigner.jar" sign --ks debug.jks --ks-pass pass:android --out build/OwenTasks.apk "$work\aligned.apk"
Invoke-BuildStep "$jdk\java.exe" -jar "$bt\lib\apksigner.jar" verify --verbose build/OwenTasks.apk

