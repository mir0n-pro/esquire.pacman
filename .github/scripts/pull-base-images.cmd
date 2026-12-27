@echo off
setlocal
rem ===========================================================================
rem Esquire pacman -- the services2 images, pulled from GHCR before a local deploy.
rem Called by .github/workflows/deploy-local.yml on the SELF-HOSTED WINDOWS runner, before
rem deploy-local.cmd and deploy-compose.cmd.
rem
rem pacman never builds a services2 image: the native services are esquire.<svc>-mock with the
rem domain on top, and postgres, keycloak and activemq are used as they are. services2 publishes
rem them (ghcr-publish.bat there) under its version; this script pulls that version and gives each
rem image the local names pacman's compose files and k8s scripts look for.
rem
rem   ghcr.io/mir0n-pro/esquire.<svc>-mock:<ver>    -> esquire.<svc>-mock
rem   ghcr.io/mir0n-pro/esquire-postgres:<ver>      -> esquire-postgres:17-2.0 and :<its pin>
rem   ghcr.io/mir0n-pro/esquire-activemq:<ver>      -> esquire-activemq:6.1.4  and :<its pin>
rem   ghcr.io/mir0n-pro/esquire-keycloak:<ver>      -> esquire-keycloak:26.4.7 and :<its pin>
rem   ghcr.io/mir0n-pro/esquire-keycloak:<ver>-docker -> esquire-keycloak:26.6.0 (docker compose)
rem
rem <ver> is the Esquire version pacman is built on: esquire.version in pacman's pom. The pin is the
rem tag in pacman's own k8s-compact\values\<infra>.yaml: the compact k8s-rebuild deploys that tag.
rem
rem Layout expected in the runner workspace (set by the workflow's checkouts):
rem   <workspace>\pacman\     (this repository)
rem
rem HERE = <workspace>\pacman\.github\scripts\
rem ===========================================================================
set "HERE=%~dp0"
rem set "S2=%HERE%..\..\..\services2"
set "VALUES=%HERE%..\..\k8s-compact\values"
set "REGISTRY=ghcr.io/mir0n-pro"

if "%GHCR_TOKEN%"=="" (
  echo ERROR: GHCR_TOKEN not set.
  exit /b 1
)

set "ESQVER="
for /f %%v in ('powershell -nop -c "([xml](Get-Content '%HERE%..\..\pom.xml')).project.properties.'esquire.version'"') do set "ESQVER=v%%v"
if "%ESQVER%"=="" ( echo ERROR: could not read esquire.version from %HERE%..\..\pom.xml. & exit /b 1 )
echo === [pull-base-images] Esquire %ESQVER% ===

echo %GHCR_TOKEN% | docker login ghcr.io -u mir0n-pro --password-stdin
if errorlevel 1 ( echo docker login failed & exit /b 1 )

for %%s in (gateway biztree enyman keysmith kcmaster aukeep mesnie gateward) do (
  call :pull esquire.%%s-mock:%ESQVER% esquire.%%s-mock:latest
  if errorlevel 1 exit /b 1
)

rem call :pin "%S2%\postgres\Dockerfile"
call :pin "%VALUES%\postgres.yaml"
if errorlevel 1 exit /b 1
call :pull esquire-postgres:%ESQVER% esquire-postgres:17-2.0 esquire-postgres:%PIN%
if errorlevel 1 exit /b 1
rem call :pin "%S2%\activemq\Dockerfile"
call :pin "%VALUES%\activemq.yaml"
if errorlevel 1 exit /b 1
call :pull esquire-activemq:%ESQVER% esquire-activemq:6.1.4 esquire-activemq:%PIN%
if errorlevel 1 exit /b 1
rem call :pin "%S2%\keycloak\Dockerfile.keycloak"
call :pin "%VALUES%\keycloak.yaml"
if errorlevel 1 exit /b 1
call :pull esquire-keycloak:%ESQVER% esquire-keycloak:26.4.7 esquire-keycloak:%PIN%
if errorlevel 1 exit /b 1
call :pull esquire-keycloak:%ESQVER%-docker esquire-keycloak:26.6.0
if errorlevel 1 exit /b 1

echo === [pull-base-images] done ===
exit /b 0

rem Pull %1 from the registry and tag it with each local name that follows.
:pull
set "SRC=%REGISTRY%/%1"
echo --- %SRC%
docker pull -q %SRC%
if errorlevel 1 ( echo pull failed: %SRC% -- publish it with services2\ghcr-publish.bat & exit /b 1 )
:tag_next
shift
if "%~1"=="" exit /b 0
docker tag %SRC% %1
goto tag_next

rem PIN = the image tag in the values file %1.
:pin
set "PIN="
rem for /f "tokens=2 delims==" %%v in ('findstr /b /c:"ARG PIN=" %1') do set "PIN=%%v"
for /f "tokens=2 delims=: " %%v in ('findstr /r /c:"^  tag:" %1') do set "PIN=%%~v"
if "%PIN%"=="" ( echo ERROR: %1 names no image tag & exit /b 1 )
exit /b 0
