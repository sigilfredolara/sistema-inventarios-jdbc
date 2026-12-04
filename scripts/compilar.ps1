$ErrorActionPreference = "Stop"

$raiz = Split-Path -Parent $PSScriptRoot
Set-Location $raiz

if ($env:JAVA_HOME) {
    $javac = Join-Path $env:JAVA_HOME "bin\javac.exe"
} else {
    $comando = Get-Command javac -ErrorAction SilentlyContinue
    if (-not $comando) {
        throw "No se encontro javac. Configure JAVA_HOME o agregue el JDK al PATH."
    }
    $javac = $comando.Source
}

$archivos = Get-ChildItem -Path "src" -Recurse -Filter "*.java" | ForEach-Object { $_.FullName }
New-Item -ItemType Directory -Path "out/classes" -Force | Out-Null

Write-Host "Compilando $($archivos.Count) archivos Java..."
& $javac -encoding UTF-8 -Xlint:all -cp "lib/*" -d "out/classes" $archivos
if ($LASTEXITCODE -ne 0) {
    throw "La compilacion fallo."
}
Write-Host "Compilacion exitosa. Clases en out/classes."
