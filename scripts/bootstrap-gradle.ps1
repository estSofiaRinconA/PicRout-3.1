$ErrorActionPreference = 'Stop'
$root = Split-Path -Parent $PSScriptRoot
$front = Join-Path $root 'frontend'
if (-not (Test-Path (Join-Path $front 'settings.gradle.kts'))) { throw 'Ruta frontend incorrecta' }
if ((Test-Path "$front\gradlew.bat") -and (Test-Path "$front\gradle\wrapper\gradle-wrapper.jar")) { Write-Host 'Wrapper existente; no se reemplaza.'; exit 0 }
if (-not $env:JAVA_HOME) {
  $jbr = Join-Path $env:ProgramFiles 'Android\Android Studio\jbr'
  if (Test-Path "$jbr\bin\java.exe") { $env:JAVA_HOME=$jbr } else { throw 'Define JAVA_HOME con el JDK 17 o 21 de Android Studio.' }
}
$v='8.9'; $url="https://services.gradle.org/distributions/gradle-$v-bin.zip"
$tmp=Join-Path $env:TEMP "picrout-gradle-$v"
New-Item -ItemType Directory -Force $tmp | Out-Null
$zip=Join-Path $tmp 'gradle.zip'
if (-not (Test-Path $zip)) { Invoke-WebRequest -Uri $url -OutFile $zip }
$expected=(Invoke-RestMethod "$url.sha256").Trim().ToLower()
if ((Get-FileHash $zip -Algorithm SHA256).Hash.ToLower() -ne $expected) { throw 'SHA256 de Gradle incorrecto. No ejecutar.' }
if (-not (Test-Path "$tmp\gradle-$v\bin\gradle.bat")) { Expand-Archive $zip $tmp -Force }
$bootstrap=Join-Path $tmp 'bootstrap'; New-Item -ItemType Directory -Force $bootstrap | Out-Null
Set-Content -Encoding ascii "$bootstrap\settings.gradle" "rootProject.name = 'wrapper-bootstrap'"
Push-Location $bootstrap
try { & "$tmp\gradle-$v\bin\gradle.bat" wrapper --gradle-version $v --distribution-type bin --gradle-distribution-sha256-sum $expected; if($LASTEXITCODE -ne 0){throw 'No se pudo generar wrapper'} } finally { Pop-Location }
Copy-Item "$bootstrap\gradlew" "$front\gradlew" -Force
Copy-Item "$bootstrap\gradlew.bat" "$front\gradlew.bat" -Force
Copy-Item "$bootstrap\gradle\wrapper\*" "$front\gradle\wrapper" -Force
Write-Host 'Gradle Wrapper generado. Registrar en Git.'
