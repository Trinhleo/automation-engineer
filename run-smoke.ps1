# Orchestrates building the app, starting it, waiting for readiness, running Postman/Newman smoke tests, and tearing down.
# Requires: Maven, JDK, Node.js + newman (npm i -g newman)
# Usage: .\run-smoke.ps1 [-BaseUrl "http://localhost:8080"]

param(
  [string]$BaseUrl = "http://localhost:8080"
)

$ErrorActionPreference = 'Stop'

function Write-Info($msg) { Write-Host $msg -ForegroundColor Cyan }
function Write-Success($msg) { Write-Host $msg -ForegroundColor Green }
function Write-Warn($msg) { Write-Host $msg -ForegroundColor Yellow }
function Write-Fail($msg) { Write-Host $msg -ForegroundColor Red }

# 1) Pre-flight checks
if (-not (Get-Command mvn -ErrorAction SilentlyContinue)) { Write-Fail "Maven (mvn) is not installed or not in PATH."; exit 1 }
if (-not (Get-Command java -ErrorAction SilentlyContinue)) { Write-Fail "Java is not installed or not in PATH."; exit 1 }
if (-not (Get-Command newman -ErrorAction SilentlyContinue)) { Write-Fail "Newman is not installed. Install with: npm i -g newman"; exit 1 }

$collection = "postman/AutomationEngineer.postman_collection.json"
$environment = "postman/automation-engineer.postman_environment.json"

if (-not (Test-Path $collection)) { Write-Fail "Collection not found at $collection"; exit 1 }
if (-not (Test-Path $environment)) { Write-Fail "Environment not found at $environment"; exit 1 }

# 2) Build the application jar (skipping tests)
Write-Info "Building application (skip tests)..."
mvn -q -DskipTests package

# 3) Start the application on 8080 (or whatever BaseUrl specifies)
# Extract port from BaseUrl if possible
$uri = [System.Uri]::new($BaseUrl)
$port = if ($uri.IsDefaultPort) { if ($uri.Scheme -eq 'https') { 443 } else { 80 } } else { $uri.Port }
if ($port -eq 80 -and $uri.Scheme -eq 'http') { $port = 8080 } # default to 8080 when unspecified

$jar = "target/automation-engineer-0.0.1-SNAPSHOT.jar"
if (-not (Test-Path $jar)) { Write-Fail "Built jar not found at $jar"; exit 1 }

Write-Info "Starting application on port $port ..."
$startInfo = New-Object System.Diagnostics.ProcessStartInfo
$startInfo.FileName = "java"
$startInfo.Arguments = "-jar `"$jar`" --server.port=$port"
$startInfo.RedirectStandardOutput = $true
$startInfo.RedirectStandardError = $true
$startInfo.UseShellExecute = $false
$startInfo.CreateNoWindow = $true
$appProc = New-Object System.Diagnostics.Process
$appProc.StartInfo = $startInfo
$null = $appProc.Start()

# 4) Wait for readiness (ping /hello)
Write-Info "Waiting for application readiness at $BaseUrl/hello ..."
$ready = $false
for ($i=0; $i -lt 60; $i++) {
  Start-Sleep -Seconds 1
  try {
    $resp = Invoke-WebRequest -Method GET "$BaseUrl/hello" -TimeoutSec 2 -UseBasicParsing
    if ($resp.StatusCode -eq 200) { $ready = $true; break }
  } catch { }
}
if (-not $ready) {
  Write-Fail "Application did not become ready in time. Stopping..."
  try { if ($appProc -and -not $appProc.HasExited) { $appProc.Kill() } } catch {}
  exit 1
}

# 5) Prepare runtime environment file overriding baseUrl
$newmanEnv = Get-Content $environment | ConvertFrom-Json
foreach ($v in $newmanEnv.values) { if ($v.key -eq 'baseUrl') { $v.value = $BaseUrl } }
$tmpEnvPath = [System.IO.Path]::GetTempFileName()
$newmanEnv | ConvertTo-Json -Depth 10 | Out-File -Encoding utf8 $tmpEnvPath

# 6) Run smoke tests via Newman
Write-Info "Running smoke tests against $BaseUrl ..."
newman run $collection -e $tmpEnvPath --reporters cli
$exitCode = $LASTEXITCODE

# 7) Cleanup
Remove-Item $tmpEnvPath -ErrorAction SilentlyContinue
if ($appProc -and -not $appProc.HasExited) {
  Write-Info "Stopping application (PID $($appProc.Id)) ..."
  try { $appProc.Kill() } catch {}
}

if ($exitCode -ne 0) {
  Write-Fail "Smoke tests failed with exit code $exitCode"
  exit $exitCode
}

Write-Success "Smoke tests passed"