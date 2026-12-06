@echo off
setlocal enabledelayedexpansion
cd /d "%~dp0"
if exist target\classes rmdir /s /q target\classes
mkdir target\classes
if exist target\fuentes.txt del target\fuentes.txt
for /r src\main\java %%f in (*.java) do (
  set "p=%%f"
  echo "!p:\=/!">>target\fuentes.txt
)
javac -encoding UTF-8 -cp "lib\*" -d target\classes @target\fuentes.txt
if errorlevel 1 (pause & exit /b 1)
xcopy /e /i /y src\main\resources target\classes >nul
java -Dfile.encoding=UTF-8 -cp "target\classes;lib\*" com.cdtm.erp.view.Login
