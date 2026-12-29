@echo off
rem Build everything pacman deploys, from a clean slate: the jars, then the images.
rem The framework is services2, the sibling folder: the native images are its esquire.<svc>-mock images, built
rem there; here the domain goes on top of them (pacMan.lib\Dockerfile.domain). The tests run, with no coverage
rem (build-with-JaCoCo.bat is the coverage run).
cd /d "%~dp0"

echo ---- jars: the domain ----
call mvn clean install -Djacoco.skip=true -pl pacMan.lib,pacMan,paacMan,pacPack,blinkyPostern,blinky,hauberk -am
if errorlevel 1 ( echo mvn failed & exit /b 1 )

echo ---- native images: the domain on top of the services2 -mock images ----
call :native gateway
call :native biztree
call :native enyman
call :native keysmith
call :native kcmaster
call :native aukeep
call :native mesnie
call :native gateward

echo ---- domain services ----
docker build -t esquire.pacman pacMan
docker build -t esquire.paacman paacMan
docker build -t esquire.pacpack pacPack
docker build -t esquire.blinky-postern blinkyPostern

echo ---- frontend ----
pushd ..\explorer2\frontend
call docker-build-test-deploy.bat
popd
pushd ..\explorer2\backend
call docker-compose-build.bat
popd

rem The infra images are built by services2 (T3); the build here is parked:
rem echo ---- components ----
rem pushd ..\services2\keycloak
rem call docker-build.bat
rem popd
rem pushd ..\services2\postgres
rem call docker-build.bat
rem popd
rem pushd ..\services2\activemq
rem call docker-build.bat
rem popd

pause
exit /b 0

:native
rem %1 = the image (esquire.<image>)
docker image inspect esquire.%1-mock >nul 2>&1
if errorlevel 1 ( echo esquire.%1-mock not found: build it in services2 first & exit /b 0 )
docker build -f pacMan.lib\Dockerfile.domain --build-arg BASE_IMAGE=esquire.%1-mock -t esquire.%1 pacMan.lib
exit /b 0
