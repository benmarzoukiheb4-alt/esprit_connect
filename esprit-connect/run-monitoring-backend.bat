@echo off
set JAVA_HOME=C:\Program Files\JetBrains\IntelliJ IDEA 2025.2.2\jbr
set PATH=%JAVA_HOME%\bin;C:\Program Files\JetBrains\IntelliJ IDEA 2025.2.2\plugins\maven\lib\maven3\bin;%PATH%
cd /d "c:\Users\MSI\Desktop\esprit-connect\esprit-connect\esprit-connect-monitoring\backend"
echo [MONITORING BACKEND] Demarrage Spring Boot sur port 8083...
mvn.cmd spring-boot:run
