@echo off
chcp 65001 >nul
echo ========================================
echo Spring Boot User Management Startup
echo ========================================
echo.

cd /d "%~dp0"

if "%JAVA_HOME%"=="" (
    echo Error: JAVA_HOME not set
    pause
    exit /b 1
)

echo Java Home: %JAVA_HOME%
java -version
echo.

echo Starting Spring Boot application...
echo.
call mvnw.cmd spring-boot:run

pause
