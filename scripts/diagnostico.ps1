$ErrorActionPreference = "Stop"

$raiz = Split-Path -Parent $PSScriptRoot
Set-Location $raiz

if (-not (Test-Path "out/classes")) {
    & (Join-Path $PSScriptRoot "compilar.ps1")
}

& (Join-Path $PSScriptRoot "ejecutar.ps1") -Clase "co.sena.aciel.inventario.DiagnosticoBD"
