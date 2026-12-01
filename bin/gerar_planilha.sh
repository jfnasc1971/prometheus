#!/bin/bash
IFS=$'\n'
JAVA_CMD="/projetos/lib/jvm/jdk1.8.0_421/bin/java"
CLASSPATH="/projetos/lib/prometheus.jar"

if [ -z "$PROMETHEUS_DB_PASSWORD" ]; then
  echo "Defina a senha do banco: export PROMETHEUS_DB_PASSWORD=..."
  exit 1
fi

$JAVA_CMD -Dfile.encoding=UTF-8 -Dspring.profiles.active=local -classpath "$CLASSPATH" org.prometheus.relatorios.RelatorioEquipe $1

echo -e "\n\n"
echo "----------------------------------------------------"
echo "VALORES DE AJUSTE"
echo "----------------------------------------------------"

"$(dirname "$0")/verificar_planilha.sh" Demonstrativos

echo -e "\n\n"
