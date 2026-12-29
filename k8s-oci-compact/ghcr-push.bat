@echo off
setlocal

rem === ghcr-push.bat -- multi-arch build + push to ghcr.io/mir0n-pro (SUPER-COMPACT) ===
rem
rem Usage:
rem   ghcr-push.bat                  push ALL 10 images
rem   ghcr-push.bat backend          push only the BFF (multi-stage; explorer SPA baked in)
rem   ghcr-push.bat <service>        push a single Spring service
rem                                  (mesnie | gateward | pacman | paacman | pacpack | blinky-postern)
rem   ghcr-push.bat <infra>          push a single infra image
rem                                  (postgres | keycloak | activemq)
rem
rem NINE images, not twelve: Mesnie is the one image for enyMan, keySmith and the
rem identity work, and gateWard is the one image for the gate and the tree cache.
rem
rem Why target-aware: full run takes minutes even with buildx cache; for a
rem one-component change (e.g. an SPA edit) only the BFF needs re-push. Same
rem target-list shape as k8s-rebuild.bat / compose-rebuild.bat for muscle memory.

set REGISTRY=ghcr.io/mir0n-pro
rem Release tag -- reads the image_tag env var (the same var oke-up.bat consumes), so one
rem `set image_tag=vX.Y.Z-YYMM.DDHH` drives both the push here and the deploy there.
if "%image_tag%"=="" (
  echo ERROR: image_tag env var not set. Example:  set image_tag=v1.2.13-2608.1921
  exit /b 1
)
set TAG=%image_tag%
set PLATFORMS=linux/amd64,linux/arm64

set TARGET=%1
if "%TARGET%"=="" set TARGET=all

if "%GHCR_TOKEN%"=="" (
  echo ERROR: GHCR_TOKEN env var not set. Set it to a GitHub PAT with write:packages.
  exit /b 1
)

echo === target=%TARGET% tag=%TAG% platforms=%PLATFORMS% ===

echo Logging in to ghcr.io...
echo %GHCR_TOKEN% | docker login ghcr.io -u mir0n-pro --password-stdin || goto :fail

rem === buildx setup (use existing default builder; supports linux/amd64+arm64) ===
docker buildx use desktop-linux 2>nul || docker buildx use default

rem Project layout (workspace; not the git repo):
rem   C:\MyProjects\esquire\
rem     db.seed2\         (used as build input by postgres)
rem     services2\        (the native services and the infra images)
rem       mesnie\         (a native module: its image is esquire.<svc>-mock, from ghcr-publish.bat there)
rem       gateWard\
rem       postgres\       (Dockerfile; context = ..\..\ to access db.seed2)
rem       keycloak\       (Dockerfile.keycloak; context = .)
rem       activemq\       (Dockerfile; context = .)
rem     pacman\           (this repository)
rem       pacMan.lib\     (Dockerfile.domain: the domain on top of a native image)
rem       pacMan\         (Dockerfile + target\*.jar)
rem       paacMan\
rem       pacPack\
rem       blinkyPostern\
rem       k8s-oci-compact\ (this script)
rem     explorer2\backend\ (Dockerfile -- multi-stage; SPA baked in)

set SERVICES=%~dp0..
set ESQROOT=%SERVICES%\..

rem The base of a native service: the services2 -mock image at the Esquire version this domain is built
rem on, esquire.version in pacman's pom (services2 publishes that version).
set "ESQVER="
for /f %%v in ('powershell -nop -c "([xml](Get-Content '%SERVICES%\pom.xml')).project.properties.'esquire.version'"') do set "ESQVER=v%%v"
if "%ESQVER%"=="" ( echo ERROR: could not read esquire.version from %SERVICES%\pom.xml. & exit /b 1 )

if /i "%TARGET%"=="all"        goto target_all
if /i "%TARGET%"=="backend"    goto target_backend
if /i "%TARGET%"=="postgres"   goto target_postgres
if /i "%TARGET%"=="keycloak"   goto target_keycloak
if /i "%TARGET%"=="activemq"   goto target_activemq
if /i "%TARGET%"=="mesnie"     ( set "SVC_LOWER=mesnie"   & set "SVC_DIR=mesnie"   & goto target_spring )
if /i "%TARGET%"=="gateward"   ( set "SVC_LOWER=gateward" & set "SVC_DIR=gateWard" & goto target_spring )
if /i "%TARGET%"=="pacman"     ( set "SVC_LOWER=pacman"   & set "SVC_DIR=pacMan"   & goto target_spring )
if /i "%TARGET%"=="paacman"    ( set "SVC_LOWER=paacman"  & set "SVC_DIR=paacMan"  & goto target_spring )
if /i "%TARGET%"=="pacpack"    ( set "SVC_LOWER=pacpack"  & set "SVC_DIR=pacPack"  & goto target_spring )
if /i "%TARGET%"=="blinky-postern" ( set "SVC_LOWER=blinky-postern" & set "SVC_DIR=blinkyPostern" & goto target_spring )

echo ERROR: unknown target "%TARGET%"
echo Valid: all ^| backend ^| mesnie ^| gateward ^| pacman ^| paacman ^| pacpack ^| blinky-postern ^| postgres ^| keycloak ^| activemq
exit /b 1

:target_all
rem Every push runs in a CALLed subroutine, and `exit /b 1` inside one returns to the line after the call --
rem it does not end this script. So each call is followed by its own errorlevel check: without them a failed
rem build carried on to the next, and the closing `echo Done.` reset errorlevel to 0, so a run that pushed
rem nothing exited SUCCESSFULLY. GHCR was then missing that image at the release tag while the operator had
rem been told all of them landed, and the failure surfaced on the cluster as ImagePullBackOff instead.
rem === Spring services (context = service dir; Dockerfile copies target\*.jar) ===
call :pushSpring mesnie    mesnie
if errorlevel 1 exit /b 1
call :pushSpring pacman    pacMan
if errorlevel 1 exit /b 1
call :pushSpring paacman   paacMan
if errorlevel 1 exit /b 1
call :pushSpring pacpack   pacPack
if errorlevel 1 exit /b 1
call :pushSpring gateward  gateWard
if errorlevel 1 exit /b 1
call :pushSpring blinky-postern blinkyPostern
if errorlevel 1 exit /b 1

call :pushBackend
if errorlevel 1 exit /b 1
rem The infra images are published by services2 (ghcr-publish.bat there, T3); the push here is parked:
rem call :pushPostgres
rem if errorlevel 1 exit /b 1
rem call :pushKeycloak
rem if errorlevel 1 exit /b 1
rem call :pushActivemq
rem if errorlevel 1 exit /b 1

echo.
echo Done. All 6 images pushed to %REGISTRY% as %TAG% for platforms: %PLATFORMS%
echo (5 Spring services + backend [BFF + SPA]; the infra images come from services2)
echo Verify: docker manifest inspect %REGISTRY%/esquire.gateward:%TAG%
goto :eof

:target_spring
echo --- Building %SVC_LOWER% (multi-arch)...
call :buildSpring || goto :fail
goto :done

:target_backend
call :pushBackend
if errorlevel 1 exit /b 1
goto :done

:target_postgres
rem The infra images are published by services2 (ghcr-publish.bat there, T3); the push here is parked:
rem call :pushPostgres
rem if errorlevel 1 exit /b 1
rem goto :done
echo postgres is published by services2: ghcr-publish.bat there
exit /b 0

:target_keycloak
rem The infra images are published by services2 (ghcr-publish.bat there, T3); the push here is parked:
rem call :pushKeycloak
rem if errorlevel 1 exit /b 1
rem goto :done
echo keycloak is published by services2: ghcr-publish.bat there
exit /b 0

:target_activemq
rem The infra images are published by services2 (ghcr-publish.bat there, T3); the push here is parked:
rem call :pushActivemq
rem if errorlevel 1 exit /b 1
rem goto :done
echo activemq is published by services2: ghcr-publish.bat there
exit /b 0

:done
echo.
echo Done. %TARGET% pushed to %REGISTRY% as %TAG% for platforms: %PLATFORMS%
goto :eof

rem === Subroutines (called by both target_all and individual targets) ===

:pushSpring
set SVC_LOWER=%~1
set SVC_DIR=%~2
echo --- Building %SVC_LOWER% (multi-arch)...
call :buildSpring || goto :fail
exit /b 0

:pushBackend
rem Backend / BFF (multi-stage; explorer/backend/Dockerfile builds frontend
rem internally and bakes it into /app/public, then runs Node BFF on :3000).
rem Build context = explorer2/ so Dockerfile reaches both backend/ and frontend/.
echo --- Building backend (BFF + baked SPA, multi-arch)...
docker buildx build --platform %PLATFORMS% ^
  -t %REGISTRY%/esquire.backend:%TAG% ^
  --push ^
  -f "%ESQROOT%\explorer2\backend\Dockerfile" ^
  "%ESQROOT%\explorer2" || goto :fail
exit /b 0

:pushPostgres
rem Context = esquire root; Dockerfile copies db.seed2 and services2/postgres/initdb.
echo --- Building postgres (multi-arch)...
docker buildx build --platform %PLATFORMS% ^
  -t %REGISTRY%/esquire-postgres:%TAG% ^
  --push ^
  -f "%ESQROOT%\services2\postgres\Dockerfile" ^
  "%ESQROOT%" || goto :fail
exit /b 0

:pushKeycloak
rem Context = services/keycloak; Dockerfile.keycloak.
echo --- Building keycloak (multi-arch)...
docker buildx build --platform %PLATFORMS% ^
  -t %REGISTRY%/esquire-keycloak:%TAG% ^
  --push ^
  -f "%ESQROOT%\services2\keycloak\Dockerfile.keycloak" ^
  "%ESQROOT%\services2\keycloak" || goto :fail
exit /b 0

:pushActivemq
rem Context = services/activemq.
echo --- Building activemq (multi-arch)...
docker buildx build --platform %PLATFORMS% ^
  -t %REGISTRY%/esquire-activemq:%TAG% ^
  --push ^
  -f "%ESQROOT%\services2\activemq\Dockerfile" ^
  "%ESQROOT%\services2\activemq" || goto :fail
exit /b 0

:buildSpring
rem A native service: the domain goes on top of the services2 image esquire.<svc>-mock:%ESQVER%
rem (pacMan.lib\Dockerfile.domain); a domain service is built from pacman as it is.
set "NATIVE="
for %%n in (mesnie gateward) do if /i "%SVC_LOWER%"=="%%n" set "NATIVE=1"
if not defined NATIVE (
  docker buildx build --platform %PLATFORMS% -t %REGISTRY%/esquire.%SVC_LOWER%:%TAG% --push -f "%SERVICES%\%SVC_DIR%\Dockerfile" "%SERVICES%\%SVC_DIR%" || exit /b 1
  exit /b 0
)
docker buildx build --platform %PLATFORMS% -t %REGISTRY%/esquire.%SVC_LOWER%:%TAG% --push --build-arg BASE_IMAGE=%REGISTRY%/esquire.%SVC_LOWER%-mock:%ESQVER% -f "%SERVICES%\pacMan.lib\Dockerfile.domain" "%SERVICES%\pacMan.lib" || exit /b 1
exit /b 0

:fail
echo BUILD FAILED.
exit /b 1
