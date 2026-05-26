@echo off
set JAVA_HOME=C:\Program Files\JetBrains\IntelliJ IDEA 2025.2.2\jbr
set PATH=%JAVA_HOME%\bin;C:\Program Files\JetBrains\IntelliJ IDEA 2025.2.2\plugins\maven\lib\maven3\bin;%PATH%
cd /d "c:\Users\MSI\Desktop\esprit-connect\esprit-connect\auth\backend"
echo [AUTH BACKEND] Demarrage Spring Boot sur port 8081...
mvn.cmd spring-boot:run
