@echo off
setlocal
set "APP_DB_URL="
set "APP_DB_USER="
set "APP_DB_PASSWORD="
for /f "usebackq delims=" %%U in (`powershell.exe -NoProfile -Command "[Environment]::GetEnvironmentVariable('APP_DB_URL','User')"` ) do set "APP_DB_URL=%%U"
for /f "usebackq delims=" %%U in (`powershell.exe -NoProfile -Command "[Environment]::GetEnvironmentVariable('APP_DB_USER','User')"` ) do set "APP_DB_USER=%%U"
for /f "usebackq delims=" %%P in (`powershell.exe -NoProfile -Command "[Environment]::GetEnvironmentVariable('APP_DB_PASSWORD','User')"` ) do set "APP_DB_PASSWORD=%%P"
call compile.bat
if errorlevel 1 exit /b 1
java -cp "bin;lib\*" Main
