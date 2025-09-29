# Requires: Node.js + newman (npm i -g newman)
# Usage: Start the Spring Boot app (mvn spring-boot:run), then run: .\smoke.ps1

param(
  [string]$BaseUrl = "http://localhost:8080"
)

$collection = "postman/AutomationEngineer.postman_collection.json"
$environment = "postman/automation-engineer.postman_environment.json"

if (-not (Get-Command newman -ErrorAction SilentlyContinue)) {
  Write-Error "Newman is not installed. Install with: npm i -g newman"
  exit 1
}

Write-Host "Running smoke tests against $BaseUrl ..." -ForegroundColor Cyan

# Override baseUrl env value at runtime
$newmanEnv = Get-Content $environment | ConvertFrom-Json
foreach ($v in $newmanEnv.values) { if ($v.key -eq 'baseUrl') { $v.value = $BaseUrl } }
$tmpEnvPath = [System.IO.Path]::GetTempFileName()
$newmanEnv | ConvertTo-Json -Depth 10 | Out-File -Encoding utf8 $tmpEnvPath

newman run $collection -e $tmpEnvPath --reporters cli

$exitCode = $LASTEXITCODE
Remove-Item $tmpEnvPath -ErrorAction SilentlyContinue

if ($exitCode -ne 0) {
  Write-Error "Smoke tests failed with exit code $exitCode"
  exit $exitCode
}

Write-Host "Smoke tests passed" -ForegroundColor Green
