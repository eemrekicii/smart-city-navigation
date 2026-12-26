@echo off
cd /d "%~dp0"
call "%~dp0build.bat" || exit /b 1
java -ea -cp "out;lib\algs4.jar" smartcity.AllTests
