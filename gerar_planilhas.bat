@echo off

chcp 65001

if "%PROMETHEUS_DB_PASSWORD%"=="" (
  echo Defina a senha do banco: set PROMETHEUS_DB_PASSWORD=...
  exit /b 1
)

lib\jdk1.8\bin\java.exe -Dfile.encoding=UTF-8 -Dspring.profiles.active=prd -cp prometheus.jar org.prometheus.relatorios.RelatorioEquipe
