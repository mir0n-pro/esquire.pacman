@echo off
rem Run pacman's test suite with JaCoCo coverage from a clean slate. Each module's report goes to
rem pacman\test\JaCoCo\<artifactId> (deliberately OUTSIDE module target\), so `clean` purges every target\
rem WITHOUT touching the collected coverage. The collected reports are emptied here first instead: the report step
rem writes a page for every class it finds and never deletes the page of a class that is gone. framed.html stays.
rem
rem Two passes. The first installs the framework modules pacman builds on (services2, the sibling folder) with
rem no tests and no coverage, so the second can test pacman's own modules alone: a reactor run with -am would
rem test the framework too and write its reports into services2\test\JaCoCo.
rem Open test\JaCoCo\framed.html to browse the results.
rem Prerequisite: Docker running (the *IntegrationTest classes use Testcontainers).
cd /d "%~dp0"

set "MODULES=pacMan.lib,pacMan,paacMan,pacPack,blinkyPostern,blinky,hauberk"

for /d %%D in ("test\JaCoCo\esquire-*") do rd /s /q "%%D"

call mvn -q clean install -DskipTests -Djacoco.skip=true -pl %MODULES% -am
if errorlevel 1 ( echo the framework build failed & exit /b 1 )

call mvn clean test -pl %MODULES% "-Dmaven.test.failure.ignore=true"

echo JaCoCo results are under test\JaCoCo\  --  open test\JaCoCo\framed.html
