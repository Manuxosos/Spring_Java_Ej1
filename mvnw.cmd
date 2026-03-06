@ECHO OFF
REM ==========================================================================
REM  MAVEN WRAPPER PARA WINDOWS
REM  Usa Maven descargado en ~/.m2/wrapper o lo descarga si no existe
REM ==========================================================================
REM
REM  USO (abre CMD o Git Bash en la carpeta del proyecto y ejecuta):
REM
REM    mvnw spring-boot:run          → Arrancar la aplicación Spring Boot
REM    mvnw compile                  → Solo compilar
REM    mvnw clean package            → Compilar y empaquetar en JAR
REM    mvnw test                     → Ejecutar los tests
REM    mvnw dependency:tree          → Ver árbol de dependencias
REM    mvnw spring-boot:run -q       → Arrancar (salida reducida)
REM
REM  La primera vez descarga Maven (~10MB). Las siguientes veces es instantáneo.
REM ==========================================================================

SETLOCAL

SET MAVEN_VERSION=3.9.6
SET MAVEN_BASE=%USERPROFILE%\.m2\wrapper\dists\apache-maven-%MAVEN_VERSION%-bin
SET MAVEN_URL=https://archive.apache.org/dist/maven/maven-3/%MAVEN_VERSION%/binaries/apache-maven-%MAVEN_VERSION%-bin.zip

REM ── Buscar Maven en el directorio wrapper ──────────────────────────────────
SET MVN_CMD=
FOR /D %%D IN ("%MAVEN_BASE%\*") DO (
    IF EXIST "%%D\apache-maven-%MAVEN_VERSION%\bin\mvn.cmd" (
        SET "MVN_CMD=%%D\apache-maven-%MAVEN_VERSION%\bin\mvn.cmd"
    )
)

REM ── Si no se encontró, descargarlo ────────────────────────────────────────
IF "%MVN_CMD%"=="" (
    ECHO [INFO] Maven %MAVEN_VERSION% no encontrado. Descargando...
    SET "MAVEN_ZIP=%TEMP%\apache-maven-%MAVEN_VERSION%-bin.zip"
    SET "MAVEN_DEST=%MAVEN_BASE%\downloaded"

    IF NOT EXIST "%MAVEN_BASE%" MKDIR "%MAVEN_BASE%"
    IF NOT EXIST "%MAVEN_DEST%" MKDIR "%MAVEN_DEST%"

    powershell -NoProfile -ExecutionPolicy Bypass -Command ^
        "[Net.ServicePointManager]::SecurityProtocol = [Net.SecurityProtocolType]::Tls12;" ^
        "$ProgressPreference = 'SilentlyContinue';" ^
        "Write-Host '[INFO] Descargando Maven desde: %MAVEN_URL%';" ^
        "Invoke-WebRequest -Uri '%MAVEN_URL%' -OutFile '%MAVEN_ZIP%' -UseBasicParsing;" ^
        "Write-Host '[INFO] Extrayendo...';" ^
        "Expand-Archive -Path '%MAVEN_ZIP%' -DestinationPath '%MAVEN_DEST%' -Force;" ^
        "Remove-Item '%MAVEN_ZIP%' -Force;" ^
        "Write-Host '[INFO] Maven instalado correctamente.'"

    SET "MVN_CMD=%MAVEN_DEST%\apache-maven-%MAVEN_VERSION%\bin\mvn.cmd"
)

IF NOT EXIST "%MVN_CMD%" (
    ECHO.
    ECHO [ERROR] No se pudo encontrar ni descargar Maven.
    ECHO.
    ECHO Alternativas manuales:
    ECHO   - WinGet:      winget install Apache.Maven
    ECHO   - Chocolatey:  choco install maven
    ECHO   - Scoop:       scoop install maven
    ECHO   - Manual:      https://maven.apache.org/download.cgi
    ECHO.
    PAUSE
    EXIT /B 1
)

REM ── Ejecutar Maven ─────────────────────────────────────────────────────────
CALL "%MVN_CMD%" %*
EXIT /B %ERRORLEVEL%
