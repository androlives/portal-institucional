@echo off
rem Atalho para popular o catalogo no cmd (chama o PowerShell).
powershell -NoProfile -ExecutionPolicy Bypass -File "%~dp0popular-catalogo.ps1" %*
exit /b %ERRORLEVEL%
