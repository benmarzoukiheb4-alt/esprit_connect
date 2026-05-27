@echo off
cd /d "%~dp0auth\frontend\dist\esprit-connect-web\browser"
echo [AUTH FRONTEND] Static dist on port 4200...
"C:\Program Files\nodejs\npx.cmd" serve -l 4200 --no-clipboard
pause
