@echo off
setlocal EnableDelayedExpansion
if not exist bin mkdir bin
set SOURCES=
for /r src %%F in (*.java) do set SOURCES=!SOURCES! "%%F"
javac -d bin -cp "lib\*;bin" !SOURCES!
if errorlevel 1 (
    echo Compilation failed. Check the errors above.
    exit /b 1
)
echo Compilation successful.
exit /b 0
