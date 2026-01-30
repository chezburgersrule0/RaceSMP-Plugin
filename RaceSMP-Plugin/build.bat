@echo off
echo ========================================
echo RaceSMP Plugin Builder
echo ========================================
echo.

REM Check if Java is installed
java -version >nul 2>&1
if %errorlevel% neq 0 (
    echo [ERROR] Java is not installed or not in PATH!
    echo Please download Java 17 from: https://adoptium.net/
    pause
    exit /b 1
)

echo [1/4] Cleaning old builds...
if exist target rmdir /s /q target
mkdir target
mkdir target\classes

echo [2/4] Compiling Java files...
echo This may take a minute...

REM Set classpath for Spigot/Paper API
set CLASSPATH=spigot-api-1.21.4.jar

REM Find and compile all Java files
dir /s /B src\main\java\*.java > sources.txt
javac -d target\classes -cp "%CLASSPATH%" @sources.txt

if %errorlevel% neq 0 (
    echo [ERROR] Compilation failed!
    echo You need the Spigot API jar file.
    echo See ALTERNATIVE_BUILD_GUIDE.txt for instructions.
    pause
    exit /b 1
)

echo [3/4] Copying resources...
xcopy /s /y src\main\resources\*.* target\classes\ >nul 2>&1

echo [4/4] Creating JAR file...
cd target\classes
jar cvf ../RaceSMP-1.0.0.jar * >nul 2>&1
cd ..\..

if exist target\RaceSMP-1.0.0.jar (
    echo.
    echo ========================================
    echo SUCCESS! Plugin created!
    echo ========================================
    echo.
    echo Your plugin is here: target\RaceSMP-1.0.0.jar
    echo.
    echo Upload this file to your server's plugins folder!
    echo.
) else (
    echo [ERROR] Failed to create JAR file
    pause
    exit /b 1
)

pause
