@echo off
rem Build everything pacman deploys, from a clean slate: the jars, then the images.
rem The framework is services2, the sibling folder: pacman's reactor builds its jars too, and its native images
rem are built from there, then the domain goes on top (pacMan.lib\Dockerfile.domain). The tests run, with no
rem coverage (build-with-JaCoCo.bat is the coverage run).
cd /d "%~dp0"

echo ---- jars: the framework and the domain ----
call mvn clean install -Djacoco.skip=true
if errorlevel 1 ( echo mvn failed & exit /b 1 )

echo ---- native images, with the domain on top ----
call :native gateway  gateway
call :native biztree  bizTree
call :native enyman   enyMan
call :native keysmith keySmith
call :native kcmaster kcMaster
call :native aukeep   auKeep
call :native mesnie   mesnie
call :native gateward gateWard

echo ---- domain services ----
docker build -t esquire.pacman pacMan
docker build -t esquire.paacman paacMan
docker build -t esquire.blinky-postern blinkyPostern

echo ---- frontend ----
pushd ..\explorer2\frontend
call docker-build-test-deploy.bat
popd
pushd ..\explorer2\backend
call docker-compose-build.bat
popd

echo ---- components ----
pushd ..\services2\keycloak
call docker-build.bat
popd
pushd ..\services2\postgres
call docker-build.bat
popd
pushd ..\services2\activemq
call docker-build.bat
popd

pause
exit /b 0

:native
rem %1 = the image (esquire.<image>), %2 = the services2 module
docker build -t esquire.%1:native ..\services2\%2
docker build -f pacMan.lib\Dockerfile.domain --build-arg BASE_IMAGE=esquire.%1:native -t esquire.%1 pacMan.lib
exit /b 0
