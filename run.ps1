$root = Split-Path -Parent $MyInvocation.MyCommand.Path
Set-Location $root

if (-not (Test-Path "out")) { New-Item -ItemType Directory -Path "out" | Out-Null }

Write-Host "Compilando..." -ForegroundColor Cyan
javac -cp "lib\postgresql-42.7.11.jar" -d out -sourcepath src src\eatngo\Main.java

if ($LASTEXITCODE -ne 0) {
    Write-Host "ERROR DE COMPILACION. Revisa los mensajes anteriores." -ForegroundColor Red
    Read-Host "Presiona Enter para salir"
    exit 1
}

Write-Host "Lanzando EAT N GO..." -ForegroundColor Green
java -cp "out;lib\postgresql-42.7.11.jar" eatngo.Main
