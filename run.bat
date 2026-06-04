@echo off
cd /d "%~dp0"
if not exist "target\classes\com\atm\Main.class" (
    echo Building project...
    if exist "mvnw.cmd" (
    call mvnw.cmd -q package -DskipTests 2>nul
    if exist "target\atm-banking-system-1.0.0.jar" (
        echo Starting ATM Banking System...
        java -jar target\atm-banking-system-1.0.0.jar
        exit /b 0
    )
)
if not exist "lib\gson-2.11.0.jar" (
        echo Downloading Gson dependency...
        powershell -Command "Invoke-WebRequest -Uri 'https://repo1.maven.org/maven2/com/google/code/gson/gson/2.11.0/gson-2.11.0.jar' -OutFile 'lib\gson-2.11.0.jar' -UseBasicParsing"
    )
    if not exist "target\classes" mkdir target\classes
    dir /s /b src\main\java\*.java > sources.txt
    javac -d target\classes -cp lib\gson-2.11.0.jar --release 21 @sources.txt
    del sources.txt
)
if exist "target\atm-banking-system-1.0.0.jar" (
    echo Starting ATM Banking System...
    java -jar target\atm-banking-system-1.0.0.jar
) else (
    echo Starting ATM Banking System...
    java -cp "target\classes;lib\gson-2.11.0.jar" com.atm.Main
)
