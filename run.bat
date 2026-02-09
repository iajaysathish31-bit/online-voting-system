@echo off
REM Online Voting System - Windows Run Script

echo ======================================
echo   Online Voting System Launcher
echo ======================================
echo.

REM Configuration
set MYSQL_CONNECTOR=mysql-connector-j-8.4.0.jar
set SRC_DIR=src
set BIN_DIR=bin

REM Check if bin directory exists, create if not
if not exist "%BIN_DIR%" (
    echo Creating bin directory...
    mkdir %BIN_DIR%
)

REM Check if MySQL Connector exists
if not exist "%MYSQL_CONNECTOR%" (
    echo WARNING: MySQL Connector JAR not found!
    echo Please download MySQL Connector/J from:
    echo https://dev.mysql.com/downloads/connector/j/
    echo.
    echo Place the JAR file in the project root directory and update
    echo the MYSQL_CONNECTOR variable in this script.
    echo.
    pause
)

REM Compile Java files
echo Compiling Java files...
javac -d %BIN_DIR% -cp ".;%MYSQL_CONNECTOR%" ^
    %SRC_DIR%/com/votingsystem/*.java ^
    %SRC_DIR%/com/votingsystem/model/*.java ^
    %SRC_DIR%/com/votingsystem/dao/*.java ^
    %SRC_DIR%/com/votingsystem/util/*.java

if %errorlevel% equ 0 (
    echo Compilation successful!
    echo.
    echo Starting Online Voting System...
    echo.
    
    REM Run the application
    java -cp "%BIN_DIR%;%MYSQL_CONNECTOR%" com.votingsystem.VotingSystemApp
) else (
    echo Compilation failed! Please check for errors.
    pause
    exit /b 1
)

pause