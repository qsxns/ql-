@REM ----------------------------------------------------------------------------
@REM Maven Wrapper startup script for Windows
@REM ----------------------------------------------------------------------------

@if "%DEBUG%"=="" @echo off
@REM Find the project base directory
set "MAVEN_PROJECTBASEDIR=%~dp0"

@REM Find maven-wrapper.jar
set "WRAPPER_JAR=%MAVEN_PROJECTBASEDIR%.mvn\wrapper\maven-wrapper.jar"

@REM If maven-wrapper.jar exists, run with it; otherwise download it
if exist "%WRAPPER_JAR%" (
    goto run
) else (
    echo Downloading Maven Wrapper...
    powershell -Command "& {[Net.ServicePointManager]::SecurityProtocol = [Net.SecurityProtocolType]::Tls12; Invoke-WebRequest -Uri 'https://repo.maven.apache.org/maven2/org/apache/maven/wrapper/maven-wrapper/3.3.2/maven-wrapper-3.3.2.jar' -OutFile '%WRAPPER_JAR%'}"
    if not exist "%WRAPPER_JAR%" (
        echo Failed to download maven-wrapper.jar
        exit /b 1
    )
)

:run
@REM Find MAVEN_HOME
set "MAVEN_HOME=%USERPROFILE%\.m2\wrapper\dists\apache-maven-3.9.9-bin"
if not exist "%MAVEN_HOME%\bin\mvn.cmd" (
    echo Downloading Apache Maven 3.9.9...
    if not exist "%USERPROFILE%\.m2\wrapper\dists" mkdir "%USERPROFILE%\.m2\wrapper\dists"
    powershell -Command "& {[Net.ServicePointManager]::SecurityProtocol = [Net.SecurityProtocolType]::Tls12; Invoke-WebRequest -Uri 'https://repo.maven.apache.org/maven2/org/apache/maven/apache-maven/3.9.9/apache-maven-3.9.9-bin.zip' -OutFile '%TEMP%\maven.zip'; Expand-Archive -Path '%TEMP%\maven.zip' -DestinationPath '%USERPROFILE%\.m2\wrapper\dists' -Force}"
)

set "MAVEN_CMD=%MAVEN_HOME%\bin\mvn.cmd"
if not exist "%MAVEN_CMD%" (
    echo Maven installation failed. Trying fallback...
    for /f "delims=" %%i in ('where mvn.cmd 2^>nul') do set "MAVEN_CMD=%%i"
)
if not exist "%MAVEN_CMD%" (
    echo ERROR: Maven not found. Please install Maven manually.
    echo Download from: https://maven.apache.org/download.cgi
    exit /b 1
)

set "MAVEN_OPTS=-Xmx512m"
"%MAVEN_CMD%" %* "-Dmaven.multiModuleProjectDirectory=%MAVEN_PROJECTBASEDIR%"
