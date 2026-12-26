@echo off
cd /d "%~dp0"
if not exist out\smartcity\app\Main.class call "%~dp0build.bat" || exit /b 1
java -cp "out;lib\algs4.jar" smartcity.app.Main %*
