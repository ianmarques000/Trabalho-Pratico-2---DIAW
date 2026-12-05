@echo off
rem Maven Wrapper simplificado para Windows: baixa o Maven na primeira execucao e o executa.
setlocal
set "BASE_DIR=%~dp0"
for /f "usebackq tokens=1,* delims==" %%a in ("%BASE_DIR%.mvn\wrapper\maven-wrapper.properties") do (
  if "%%a"=="distributionUrl" set "URL=%%b"
)
for %%f in ("%URL%") do set "ZIPNAME=%%~nxf"
set "NAME=%ZIPNAME:-bin.zip=%"
if defined MAVEN_USER_HOME (set "ROOT=%MAVEN_USER_HOME%") else (set "ROOT=%USERPROFILE%\.m2")
set "DIST_DIR=%ROOT%\wrapper\dists\%NAME%"
set "MVN=%DIST_DIR%\%NAME%\bin\mvn.cmd"

if not exist "%MVN%" (
  echo Baixando %NAME% ...
  mkdir "%DIST_DIR%" 2>nul
  powershell -NoProfile -ExecutionPolicy Bypass -Command "$ProgressPreference='SilentlyContinue'; [Net.ServicePointManager]::SecurityProtocol=[Net.SecurityProtocolType]::Tls12; Invoke-WebRequest -UseBasicParsing '%URL%' -OutFile '%DIST_DIR%\download.zip'; Expand-Archive -Force '%DIST_DIR%\download.zip' '%DIST_DIR%'; Remove-Item '%DIST_DIR%\download.zip'"
  if errorlevel 1 exit /b 1
)

call "%MVN%" %*
exit /b %ERRORLEVEL%
