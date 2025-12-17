@echo off
echo Scientific Calculator with Ethiopian Currency Converter
echo ========================================================
echo.

REM Check if Maven is installed
where mvn >nul 2>nul
if %ERRORLEVEL% NEQ 0 (
    echo ERROR: Maven is not installed or not in PATH
    echo.
    echo Please install Maven first:
    echo 1. Download Maven from https://maven.apache.org/download.cgi
    echo 2. Extract to a folder (e.g., C:\apache-maven-3.9.5)
    echo 3. Add C:\apache-maven-3.9.5\bin to your PATH environment variable
    echo 4. Restart command prompt and try again
    echo.
    pause
    exit /b 1
)

REM Check if Java is installed
where java >nul 2>nul
if %ERRORLEVEL% NEQ 0 (
    echo ERROR: Java is not installed or not in PATH
    echo.
    echo Please install Java 17 or higher first
    echo.
    pause
    exit /b 1
)

echo Building and running the application...
echo.

REM Clean and compile
mvn clean compile
if %ERRORLEVEL% NEQ 0 (
    echo.
    echo ERROR: Build failed
    pause
    exit /b 1
)

REM Run the application
mvn javafx:run

pause