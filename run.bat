@echo off
cd /d "%~dp0"

set "JDK_BIN=C:\Users\khama\.jdks\openjdk-25.0.1\bin"

if not exist "out\Main.class" (
    echo Compiling TaskBloom...
    if not exist "out" mkdir "out"
    dir /s /b "src\*.java" > "%TEMP%\taskbloom_sources.txt"
    "%JDK_BIN%\javac.exe" -d out @"%TEMP%\taskbloom_sources.txt"
    del "%TEMP%\taskbloom_sources.txt"
    if errorlevel 1 (
        echo Compilation failed!
        pause
        exit /b 1
    )
)

start "" "%JDK_BIN%\javaw.exe" -cp out Main
