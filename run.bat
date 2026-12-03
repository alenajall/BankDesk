@echo off
REM Compiles and starts BankDesk on Windows.
if not exist out mkdir out
dir /s /b src\*.java > sources.txt
javac --release 17 -encoding UTF-8 -cp "lib/*" -d out @sources.txt
if errorlevel 1 (
    del sources.txt
    echo Compilation failed.
    pause
    exit /b 1
)
del sources.txt
REM --enable-native-access lets FlatLaf use native window features without printing warnings.
java --enable-native-access=ALL-UNNAMED -cp "out;lib/*" bankdesk.Main
