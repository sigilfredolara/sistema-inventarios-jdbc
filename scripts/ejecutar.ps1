param(
    [string]$Clase = "co.sena.aciel.inventario.Aplicacion"
)

$ErrorActionPreference = "Stop"

$raiz = Split-Path -Parent $PSScriptRoot
Set-Location $raiz

if ($env:JAVA_HOME) {
    $java = Join-Path $env:JAVA_HOME "bin\java.exe"
} else {
    $comando = Get-Command java -ErrorAction SilentlyContinue
    if (-not $comando) {
        throw "No se encontro java. Configure JAVA_HOME o agregue el JDK al PATH."
    }
    $java = $comando.Source
}

& $java -Dstdout.encoding=UTF-8 -Dstderr.encoding=UTF-8 -cp "out/classes;lib/*" $Clase
