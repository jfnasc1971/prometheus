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

for f in $(find Demonstrativos -name 'SIGCT_Demonstrativo_*.xlsx');do
  rm -f /tmp/1.txt
  ssconvert -O 'sheet=Ajuste separator=; format=preserve' --recalc $f /tmp/1.txt &>/dev/null;
  op="$(cat /tmp/1.txt | grep 'Valor Ajuste')";
  echo "$f $op"|sed -e 's|"||gi'
done;

echo -e "\n\n"
