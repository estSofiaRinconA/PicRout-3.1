param([Parameter(Mandatory=$true)][string]$RenderUrl)
$ErrorActionPreference='Stop'
$url=$RenderUrl.TrimEnd('/')
if ($url -notmatch '^https://[a-zA-Z0-9-]+\.onrender\.com$') { throw 'Introduce solo la URL HTTPS base de Render.' }
$p=Join-Path (Split-Path -Parent $PSScriptRoot) 'frontend\local.properties'
$lines=@();if(Test-Path $p){$lines=@(Get-Content $p | Where-Object {$_ -notmatch '^PICROUT_API_URL\s*='})}
$lines += "PICROUT_API_URL=$url/api/v1/"
[IO.File]::WriteAllLines($p,[string[]]$lines,[Text.UTF8Encoding]::new($false))
Write-Host "API configurada: $url/api/v1/"
