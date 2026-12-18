@echo off
setlocal

set MAVEN_PROJECTBASEDIR=%~dp0
set MAVEN_VERSION=3.9.6
set MAVEN_DIST_DIR=%USERPROFILE%\.m2\wrapper\dists
set MAVEN_HOME=%MAVEN_DIST_DIR%\apache-maven-%MAVEN_VERSION%
set MAVEN_BIN=%MAVEN_HOME%\bin\mvn.cmd
set DOWNLOAD_URL=https://repo.maven.apache.org/maven2/org/apache/maven/apache-maven/%MAVEN_VERSION%/apache-maven-%MAVEN_VERSION%-bin.zip

if NOT "%JAVA_HOME%"=="" goto OkJHome
echo Error: JAVA_HOME not found.
goto error

:OkJHome
if exist "%JAVA_HOME%\bin\java.exe" goto checkMaven
echo Error: JAVA_HOME is set to an invalid directory.
goto error

:checkMaven
if exist "%MAVEN_BIN%" goto runMaven

echo Maven not found. Downloading Maven %MAVEN_VERSION%...
if not exist "%MAVEN_DIST_DIR%" mkdir "%MAVEN_DIST_DIR%"

set ZIP_FILE=%MAVEN_DIST_DIR%\apache-maven-%MAVEN_VERSION%.zip

powershell -Command "[Net.ServicePointManager]::SecurityProtocol = [Net.SecurityProtocolType]::Tls12; try { $wc = New-Object Net.WebClient; $wc.DownloadFile('%DOWNLOAD_URL%', '%ZIP_FILE%'); Write-Host 'Download complete. Extracting...'; Add-Type -AssemblyName System.IO.Compression.FileSystem; [System.IO.Compression.ZipFile]::ExtractToDirectory('%ZIP_FILE%', '%MAVEN_DIST_DIR%'); Remove-Item '%ZIP_FILE%'; Write-Host 'Maven installed.' } catch { Write-Host ('Failed: ' + $_.Exception.Message); exit 1 }"

if NOT exist "%MAVEN_BIN%" (
    echo Failed to download or extract Maven.
    goto error
)

:runMaven
"%MAVEN_BIN%" %*
if ERRORLEVEL 1 goto error
goto end

:error
endlocal
exit /B 1

:end
endlocal
exit /B 0
