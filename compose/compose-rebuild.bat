@echo off
rem setlocal: this script SETS ESQ_OBSERVABILITY_ENABLED to carry the arm across the rebuild, and without
rem it that value survived into the caller's shell -- a later docker-compose-up.bat in the same window then
rem brought the whole stack up EMITTING with no viewing stack: the mirror image of the half-arm this file
rem forbids. Every other o11y script in the tree opens with setlocal.
setlocal
cd /d "%~dp0"

rem === compose-rebuild.bat -- rebuild Esquire images and recreate containers ===
rem
rem Usage:
rem   compose-rebuild.bat                  rebuild ALL service images, recreate
rem   compose-rebuild.bat backend          rebuild only the BFF (and baked SPA)
rem   compose-rebuild.bat frontend         rebuild only the ng-serve container
rem                                        (live-reload SPA on port 4200)
rem   compose-rebuild.bat <service>        rebuild a single Spring service
rem                                        (gateway, biztree, enyman, pacman, paacman,
rem                                         keysmith, kcmaster, blinky-postern)
rem
rem Flags (must come AFTER the target):
rem   --no-cache                           pass --no-cache to docker compose build
rem
rem How it builds:
rem   - A native service (gateway, biztree, enyman, keysmith, kcmaster, aukeep) is the services2 image
rem     esquire.<svc>-mock with the domain on top, built here from the omnibus compose.yaml
rem     (pacMan.lib\Dockerfile.domain). The -mock image is not built here: services2 builds it.
rem   - A domain service (pacman, paacman, blinky-postern) is built from its OWN compose.yaml at pacman/<svc>/.
rem   - backend and frontend are built from here, their contexts pointing at explorer2.
rem   - The infra images (postgres, activemq, keycloak) are built from services2.

set TARGET=%1
if "%TARGET%"=="" set TARGET=all

set NOCACHE=
if /i "%2"=="--no-cache" set NOCACHE=--no-cache
if /i "%1"=="--no-cache" ( set "NOCACHE=--no-cache"&set "TARGET=all" )

echo === target=%TARGET% nocache=%NOCACHE% ===

rem === The other compose stack, dropped first ===
rem Both stacks bind the same host ports (4200 / 8081 / 8161 / 5433 / 3009), so the second one to start
rem simply fails to bind. Dropping the other project here is what deploy-compose.cmd already does, so a
rem hand-run brings the same result as a pipeline run. "not running" is the normal case and costs nothing.
docker compose -p esq-compact down --remove-orphans >nul 2>&1

rem THE O11Y ARM, DECIDED ONCE FOR EVERY TARGET. If grafana is up now, observability was armed, and it comes
rem back armed. Without this a rebuild returns the services with ESQ_OBSERVABILITY_ENABLED unset:
rem /actuator/prometheus 404s, their scrape targets go DOWN, and the boards show a gap that reads as
rem 'nothing is happening' rather than as a fault. The viewing stack also lives behind the o11y compose
rem profile, so a plain `up` REMOVES the containers the rebuild found running.
rem
rem AN ARM IS TWO HALVES, and keeping only one is worse than keeping neither: the profile brings the VIEWERS
rem back, while ESQ_OBSERVABILITY_ENABLED is what makes the services EMIT.
set "O11Y="
set "O11Y_FULL="
docker ps -q -f name=esq-grafana    | findstr . >nul && set "O11Y=--profile o11y"
docker ps -q -f name=esq-prometheus | findstr . >nul && set "O11Y_FULL=1"
rem GRAFANA UP IS NOT THE SAME AS FULLY ARMED. It is up in the LOG-only isolation arm too, which runs it
rem with ESQ_OBSERVABILITY_ENABLED=false and REMOVES tempo/prometheus/otel-collector on purpose. Reading
rem grafana alone as 'armed' brought a rebuilt service back with tracing + metrics + histograms on,
rem exporting to a collector the arm had deleted -- one process in the other arm, mid-matrix, while the
rem echo line claimed the opposite. PROMETHEUS is what separates them.
if defined O11Y_FULL (
  echo [docker] observability is armed FULL -- keeping metrics + tracing across the rebuild
  set "ESQ_OBSERVABILITY_ENABLED=true"
  set "ESQ_METRICS_HISTOGRAMS=true"
) else if defined O11Y (
  echo [docker] the LOG-only arm is up -- keeping metrics + tracing OFF, ONLY pro.mir0n at INFO
  set "ESQ_OBSERVABILITY_ENABLED=false"
  set "ESQ_METRICS_HISTOGRAMS=false"
  rem EVERY knob the arm owns, not just levelMir0n. o11y-log-on.bat sets five: with only the first
  rem restated, a rebuilt service came back with develop at the compose default DEBUG (writing to the
  rem bind mount) and amq/jms reaching the console -- extra log volume the other three do not have, so
  rem the cell is contaminated by the rebuild. ONLY pro.mir0n differs between the arms.
  set "LOG_LEVEL_MIR0N=INFO"
  set "LOG_LEVEL_DEVELOP=OFF"
  set "LOG_LEVEL_MSG=OFF"
  set "LOG_LEVEL_AMQ=OFF"
  set "LOG_LEVEL_JMS=OFF"
)

if /i "%TARGET%"=="all"      goto target_all
if /i "%TARGET%"=="backend"  goto target_backend
if /i "%TARGET%"=="frontend" goto target_frontend
rem A native service gets the domain on top of its services2 -mock image; a domain service is built here as it is.
if /i "%TARGET%"=="gateway"  ( set "DIR=gateway"&set "SVC=gateway"&goto target_native )
if /i "%TARGET%"=="biztree"  ( set "DIR=bizTree"&set "SVC=biztree"&goto target_native )
if /i "%TARGET%"=="enyman"   ( set "DIR=enyMan"&set "SVC=enyman"&goto target_native )
if /i "%TARGET%"=="keysmith" ( set "DIR=keySmith"&set "SVC=keysmith"&goto target_native )
if /i "%TARGET%"=="kcmaster" ( set "DIR=kcMaster"&set "SVC=kcmaster"&goto target_native )
if /i "%TARGET%"=="aukeep"   ( set "DIR=auKeep"&set "SVC=aukeep"&goto target_native )
if /i "%TARGET%"=="pacman"   ( set "DIR=pacMan"&goto target_java )
if /i "%TARGET%"=="paacman"  ( set "DIR=paacMan"&goto target_java )
if /i "%TARGET%"=="pacpack"  ( set "DIR=pacPack"&goto target_java )
if /i "%TARGET%"=="blinky-postern" ( set "DIR=blinkyPostern"&goto target_java )

echo ERROR: unknown target "%TARGET%"
echo Valid: all ^| backend ^| frontend ^| gateway ^| biztree ^| enyman ^| pacman ^| paacman ^| pacpack ^| keysmith ^| kcmaster ^| aukeep ^| blinky-postern
exit /b 1

:target_all
echo [mvn] building pacMan.lib and the domain services...
pushd ..
call mvn -q -DskipTests clean package -pl pacMan.lib,pacMan,paacMan,pacPack,blinkyPostern -am
if errorlevel 1 ( popd & echo mvn failed & exit /b 1 )
popd
set "DIR=gateway"  & set "SVC=gateway"  & call :build_native
if errorlevel 1 exit /b 1
set "DIR=bizTree"  & set "SVC=biztree"  & call :build_native
if errorlevel 1 exit /b 1
set "DIR=enyMan"   & set "SVC=enyman"   & call :build_native
if errorlevel 1 exit /b 1
set "DIR=keySmith" & set "SVC=keysmith" & call :build_native
if errorlevel 1 exit /b 1
set "DIR=kcMaster" & set "SVC=kcmaster" & call :build_native
if errorlevel 1 exit /b 1
set "DIR=auKeep"   & set "SVC=aukeep"   & call :build_native
if errorlevel 1 exit /b 1
set "DIR=pacMan"   & call :build_java
if errorlevel 1 exit /b 1
set "DIR=paacMan"  & call :build_java
if errorlevel 1 exit /b 1
set "DIR=pacPack"  & call :build_java
if errorlevel 1 exit /b 1
set "DIR=blinkyPostern" & call :build_java
if errorlevel 1 exit /b 1
echo [docker] rebuilding backend (BFF + baked SPA)...
docker compose build %NOCACHE% backend
if errorlevel 1 ( echo backend build failed & exit /b 1 )
echo [docker] rebuilding frontend (ng-serve)...
docker compose build %NOCACHE% frontend
if errorlevel 1 ( echo frontend build failed & exit /b 1 )
rem The broker image carries our own activemq.xml AND the JMX exporter agent, so it must be rebuilt like any
rem other. It never was: `docker compose up -d` below does NOT rebuild on a Dockerfile change, so before this
rem line a broker change simply never reached the running stack.
rem The infra image is built by services2 (T3); the build here is parked:
rem echo [docker] rebuilding activemq (broker config + JMX exporter agent)...
rem docker compose build %NOCACHE% activemq
rem if errorlevel 1 ( echo activemq build failed & exit /b 1 )
echo [docker] recreating all containers...
docker compose %O11Y% up -d --force-recreate
if errorlevel 1 ( echo bring-up failed & exit /b 1 )
goto end

:target_java
echo [mvn] building %DIR%...
pushd ..
call mvn -q -DskipTests -pl %DIR% -am package
if errorlevel 1 ( popd & echo mvn failed for %DIR% & exit /b 1 )
popd
call :build_java
if errorlevel 1 exit /b 1
docker compose %O11Y% up -d --no-deps --force-recreate %TARGET%
if errorlevel 1 ( echo bring-up failed & exit /b 1 )
goto end

:target_native
echo [mvn] building pacMan.lib...
pushd ..
call mvn -q -DskipTests -pl pacMan.lib -am package
if errorlevel 1 ( popd & echo mvn failed for %DIR% & exit /b 1 )
popd
call :build_native
if errorlevel 1 exit /b 1
docker compose %O11Y% up -d --no-deps --force-recreate %TARGET%
if errorlevel 1 ( echo bring-up failed & exit /b 1 )
goto end

:build_native
rem Subroutine: the domain on top of the services2 image esquire.<svc>-mock (compose.yaml: pacMan.lib\Dockerfile.domain
rem puts the pacMan.lib jar in the folder the service reads at start). Caller sets SVC (the compose service).
docker image inspect esquire.%SVC%-mock >nul 2>&1
if errorlevel 1 ( echo esquire.%SVC%-mock not found: build it in services2 first, with its compose-rebuild or k8s-rebuild & exit /b 1 )
echo [docker] building %SVC% with the domain...
docker compose build %NOCACHE% %SVC%
if errorlevel 1 ( echo docker build failed for %SVC% & exit /b 1 )
exit /b 0

:build_java
rem Subroutine: docker-build a single domain service from its OWN compose.yaml -- the file that service owns.
rem Caller sets DIR (camelCase: pacMan, paacMan, blinkyPostern).
echo [docker] building %DIR% from pacman/%DIR%/...
pushd ..\%DIR%
docker compose build %NOCACHE%
if errorlevel 1 ( popd & echo docker build failed for %DIR% & exit /b 1 )
popd
exit /b 0

:target_backend
echo [docker] rebuilding backend (BFF + baked SPA)...
docker compose build %NOCACHE% backend
if errorlevel 1 ( echo backend build failed & exit /b 1 )
docker compose %O11Y% up -d --no-deps --force-recreate backend
if errorlevel 1 ( echo bring-up failed & exit /b 1 )
goto end

:target_frontend
echo [docker] rebuilding frontend (ng-serve container)...
docker compose build %NOCACHE% frontend
if errorlevel 1 ( echo frontend build failed & exit /b 1 )
docker compose %O11Y% up -d --no-deps --force-recreate frontend
if errorlevel 1 ( echo bring-up failed & exit /b 1 )
goto end

:end
echo.
echo === rebuild done ===
docker compose ps
