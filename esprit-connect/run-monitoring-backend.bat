@echo off
set JAVA_HOME=C:\Program Files\Microsoft\jdk-21.0.11.10-hotspot
set PATH=%JAVA_HOME%\bin;C:\maven\apache-maven-3.9.15\bin;%PATH%
cd /d "%~dp0esprit-connect-monitoring\backend"
echo [MONITORING BACKEND] Spring Boot on port 8083...
mvn.cmd spring-boot:run
pause
