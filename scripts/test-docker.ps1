[CmdletBinding()]
param([string]$ProjectName = 'tostinh-tests')
$ErrorActionPreference = 'Stop'
if ($ProjectName -notmatch '^tostinh-tests(?:-[a-z0-9-]+)?$') {
    throw 'Use tostinh-tests or a tostinh-tests-* project name to isolate test resources.'
}
$repoRoot = Split-Path -Parent $PSScriptRoot
Push-Location $repoRoot
try {
    if (-not (Test-Path -LiteralPath '.env')) { & ./scripts/create-env.ps1 }
    $compose = @('compose', '--project-name', $ProjectName, '-f', 'compose.yaml', '-f', 'compose.test.yaml')
    & docker @compose config --quiet
    if ($LASTEXITCODE -ne 0) { throw 'Invalid Compose configuration.' }
    & docker @compose up -d --wait postgres
    if ($LASTEXITCODE -ne 0) { throw 'Test PostgreSQL did not become healthy.' }
    & docker @compose exec -T postgres bash /opt/verify-databases.sh
    if ($LASTEXITCODE -ne 0) { throw 'Database ownership/isolation verification failed.' }
    foreach ($service in @('auth','product','order','customer','pricing','cart','inventory','fulfillment','payment','engagement')) {
        & docker @compose build "$service-service"
        if ($LASTEXITCODE -ne 0) { throw "Build failed: $service" }
        & docker @compose run --rm --no-deps "$service-service"
        if ($LASTEXITCODE -ne 0) { throw "Tests failed: $service" }
    }
} finally {
    # Stop this explicitly isolated test project; preserve its volumes and test evidence.
    & docker @compose stop
    Pop-Location
}
