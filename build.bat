@echo off
setlocal EnableDelayedExpansion
chcp 65001 >nul
cd /d "%~dp0"
where javac >nul 2>nul
if errorlevel 1 (
    set "JDK_BIN="
    if defined JAVA_HOME if exist "%JAVA_HOME%\bin\javac.exe" set "JDK_BIN=%JAVA_HOME%\bin"
    if not defined JDK_BIN if exist "C:\Program Files\Java\latest\jdk-27\bin\javac.exe" set "JDK_BIN=C:\Program Files\Java\latest\jdk-27\bin"
    if not defined JDK_BIN if exist "C:\Program Files\Java\jdk-27.0.1.1\bin\javac.exe" set "JDK_BIN=C:\Program Files\Java\jdk-27.0.1.1\bin"
    if not defined JDK_BIN (
        echo JDK tidak ditemukan. Install JDK atau set variabel JAVA_HOME.
        exit /b 1
    )
    set "PATH=!JDK_BIN!;%PATH%"
)
if not exist out mkdir out
powershell -NoProfile -Command "$files = Get-ChildItem -Recurse -Filter *.java 'src/main/java' | ForEach-Object { '\"' + $_.FullName.Replace('\','/') + '\"' }; $files | Set-Content -Encoding ascii sources.txt"
javac -encoding UTF-8 -d out @sources.txt
if errorlevel 1 (
    echo COMPILE GAGAL. Periksa pesan error di atas.
    del sources.txt
    exit /b 1
)
xcopy /E /I /Y "src\main\resources\*" "out\" >nul
del sources.txt
echo BUILD SELESAI. Jalankan dengan: run.bat
