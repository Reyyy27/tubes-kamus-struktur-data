@echo off
setlocal EnableDelayedExpansion
chcp 65001 >nul
cd /d "%~dp0"
where java >nul 2>nul
if errorlevel 1 (
    set "JRE_BIN="
    if defined JAVA_HOME if exist "%JAVA_HOME%\bin\java.exe" set "JRE_BIN=%JAVA_HOME%\bin"
    if not defined JRE_BIN if exist "C:\Program Files\Java\latest\jdk-27\bin\java.exe" set "JRE_BIN=C:\Program Files\Java\latest\jdk-27\bin"
    if not defined JRE_BIN if exist "C:\Program Files\Java\jdk-27.0.1.1\bin\java.exe" set "JRE_BIN=C:\Program Files\Java\jdk-27.0.1.1\bin"
    if not defined JRE_BIN (
        echo JRE/JDK tidak ditemukan. Install JDK atau set variabel JAVA_HOME.
        exit /b 1
    )
    set "PATH=!JRE_BIN!;%PATH%"
)
java -cp out com.kamusgimmick.Main
