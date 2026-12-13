$ErrorActionPreference = 'Stop'
Set-StrictMode -Version Latest

foreach ($variable in @('ORANGEHRM_DB_USER', 'ORANGEHRM_DB_PASSWORD')) {
    if ([string]::IsNullOrWhiteSpace([Environment]::GetEnvironmentVariable($variable))) {
        throw "Missing environment variable $variable. Set it privately and restart the MCP client."
    }
}

$toolbox = Join-Path $env:LOCALAPPDATA 'mcp-toolbox\v1.20.0\toolbox.exe'
if (-not (Test-Path -LiteralPath $toolbox -PathType Leaf)) {
    throw 'Install MCP Toolbox v1.20.0 outside the repository as described in AI-SETUP.md.'
}

$probe = [Net.Sockets.TcpClient]::new()
try {
    if (-not $probe.ConnectAsync('127.0.0.1', 3307).Wait(2000)) {
        throw 'Tunnel connection timed out.'
    }
} catch {
    throw 'Start the authorized OrangeHRM SSH tunnel to 127.0.0.1:3307 manually, then reconnect this MCP server.'
} finally {
    $probe.Dispose()
}

# Stdio stays dedicated to MCP. Secrets remain in the inherited environment.
& $toolbox --config (Join-Path $PSScriptRoot 'orangehrm-tools.yaml') --stdio --log-level ERROR
exit $LASTEXITCODE
