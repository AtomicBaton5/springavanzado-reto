@echo off
set ROOT=%~dp0..
if not exist "%ROOT%\logs" mkdir "%ROOT%\logs"
echo Iniciando servicio facturacion...
start /B java -jar "%ROOT%\target\facturacion-0.0.1-SNAPSHOT.jar" > "%ROOT%\logs\facturacion.log" 2>&1
echo Servicio iniciado. Log: %ROOT%\logs\facturacion.log