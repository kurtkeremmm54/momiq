@echo off
rem Momiq'i baslatir. MySQL sifresini gizli olarak sorar; sifre hicbir yere kaydedilmez.
cd /d "%~dp0"
powershell -NoProfile -Command "$s = Read-Host 'MySQL root sifreniz (yazarken gorunmez)' -AsSecureString; $env:MOMIQ_VT_SIFRE = [System.Net.NetworkCredential]::new('', $s).Password; & .\mvnw.cmd -q spring-boot:run"
pause
