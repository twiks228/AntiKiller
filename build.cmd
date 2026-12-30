@echo off
setlocal
cd /d "%~dp0"
call mvnw.cmd -B -ntp clean package
set "result=%errorlevel%"
if "%result%"=="0" (echo Ready: target\AntiKiller-0.8.0.jar) else (echo Build failed. Check JDK 21 and network access.)
if /i not "%~1"=="--no-pause" pause
exit /b %result%

