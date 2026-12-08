# One-command setup for Windows PowerShell.
#   .\scripts\setup.ps1                 # local only
#   .\scripts\setup.ps1 -BrowserStack   # also run smoke tests on BrowserStack
param([switch]$BrowserStack)
$ErrorActionPreference = 'Stop'
Set-Location (Join-Path $PSScriptRoot '..')

function Step($m) { Write-Host "`n==> $m" -ForegroundColor White }
function Ok($m)   { Write-Host $m -ForegroundColor Green }
function Fail($m) { Write-Host $m -ForegroundColor Red; exit 1 }

Step '1/4 Checking Java 17+'
if (-not (Get-Command java -ErrorAction SilentlyContinue)) { Fail 'Java not found. Install JDK 17+ from https://adoptium.net' }
$jv = [int]((& java -version 2>&1 | Select-Object -First 1) -replace '.*"(\d+).*', '$1')
if ($jv -lt 17) { Fail "Java $jv found, need 17+" }
Ok "Java $jv"

Step '2/4 Checking Maven'
if (-not (Get-Command mvn -ErrorAction SilentlyContinue)) { Fail 'Maven not found. Install it from https://maven.apache.org/install.html' }
Ok ((& mvn -v | Select-Object -First 1))

Step '3/4 Downloading dependencies and compiling'
& mvn -B -q -ntp test-compile
if ($LASTEXITCODE -ne 0) { Fail 'Build failed' }
Ok 'Build OK'

Step '4/4 Running smoke tests on local headless Chrome'
& mvn -B -ntp test -Dsuite=smoke | Select-String 'RESULT|BUILD'

if ($BrowserStack) {
    Step 'BrowserStack smoke run'
    if (-not $env:BROWSERSTACK_USERNAME) { $env:BROWSERSTACK_USERNAME = Read-Host 'BrowserStack username' }
    if (-not $env:BROWSERSTACK_ACCESS_KEY) {
        $sec = Read-Host 'BrowserStack access key' -AsSecureString
        $env:BROWSERSTACK_ACCESS_KEY = [Runtime.InteropServices.Marshal]::PtrToStringAuto([Runtime.InteropServices.Marshal]::SecureStringToBSTR($sec))
    }
    & mvn -B -ntp test -Dsuite=smoke '-Drun.on=browserstack' | Select-String 'RESULT|BUILD'
    Ok 'See the sessions at https://automate.browserstack.com/dashboard'
}
Ok 'Done. Run the app yourself with: mvn compile exec:java  ->  http://localhost:8085'
