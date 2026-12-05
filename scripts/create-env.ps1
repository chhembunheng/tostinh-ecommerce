[CmdletBinding()]
param()
$ErrorActionPreference = 'Stop'
$repoRoot = Split-Path -Parent $PSScriptRoot
$target = Join-Path $repoRoot '.env'
if (Test-Path -LiteralPath $target) {
    Write-Host '.env already exists; it was preserved.'
    exit 0
}
$lines = Get-Content -LiteralPath (Join-Path $repoRoot '.env.example')
$rng = [System.Security.Cryptography.RandomNumberGenerator]::Create()
try {
    $result = foreach ($line in $lines) {
        if ($line -match '^([A-Z_]+_PASSWORD)=') {
            $key = $Matches[1]
            $bytes = New-Object byte[] 24
            $rng.GetBytes($bytes)
            $password = [Convert]::ToBase64String($bytes).TrimEnd('=').Replace('+', '-').Replace('/', '_')
            "$key=$password"
        } else { $line }
    }
    [System.IO.File]::WriteAllLines($target, $result, (New-Object System.Text.UTF8Encoding $false))
} finally { $rng.Dispose() }
Write-Host 'Created local .env with separate random database passwords.'
