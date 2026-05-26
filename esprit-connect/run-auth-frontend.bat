@echo off
cd /d "c:\Users\MSI\Desktop\esprit-connect\esprit-connect\auth\frontend\dist\esprit-connect-web\browser"
echo [AUTH FRONTEND] Demarrage serveur statique sur port 4200...
"C:\Program Files\nodejs\npx.cmd" serve -l 4200 --no-clipboard
