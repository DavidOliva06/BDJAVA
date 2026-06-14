@echo off
cd /d "%~dp0"

echo Compilando...
if not exist out mkdir out

javac -cp "lib\postgresql-42.7.11.jar" -d out -sourcepath src src\eatngo\Main.java 2>errores.txt

if %ERRORLEVEL% NEQ 0 (
    echo ERROR DE COMPILACION:
    type errores.txt
    pause
    exit /b 1
)

echo Lanzando EAT N GO...
java -cp "out;lib\postgresql-42.7.11.jar" eatngo.Main
