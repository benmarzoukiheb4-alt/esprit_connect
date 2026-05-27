@echo off
set JAVA_HOME=C:\Program Files\Microsoft\jdk-21.0.11.10-hotspot
set PATH=%JAVA_HOME%\bin;C:\maven\apache-maven-3.9.15\bin;%PATH%
cd /d "%~dp0social\backend"
echo [SOCIAL BACKEND] Spring Boot on port 8082...
mvn.cmd spring-boot:run
pause
