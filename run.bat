@echo off
setlocal
set "SCHOLARSHOME_DB_USER="
set "SCHOLARSHOME_DB_PASSWORD="
for /f "usebackq delims=" %%U in (`powershell.exe -NoProfile -Command "[Environment]::GetEnvironmentVariable('SCHOLARSHOME_DB_USER','User')"` ) do set "SCHOLARSHOME_DB_USER=%%U"
for /f "usebackq delims=" %%P in (`powershell.exe -NoProfile -Command "[Environment]::GetEnvironmentVariable('SCHOLARSHOME_DB_PASSWORD','User')"` ) do set "SCHOLARSHOME_DB_PASSWORD=%%P"
if not defined SCHOLARSHOME_DB_USER (
    echo SCHOLARSHOME_DB_USER is not set in the Windows user environment.
    exit /b 1
)
if not defined SCHOLARSHOME_DB_PASSWORD (
    echo SCHOLARSHOME_DB_PASSWORD is not set in the Windows user environment.
    exit /b 1
)
echo Using database account %SCHOLARSHOME_DB_USER% at 127.0.0.1:3307.
call compile.bat
if errorlevel 1 exit /b 1
java -cp "bin;lib\*" controller.application.ScholarshipApplicationController
