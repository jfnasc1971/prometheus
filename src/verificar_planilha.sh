#!/bin/bash
IFS=$'\n'

BASE_DIR="$(pwd)"

for f in $(find . -name 'SIGCT_MemoriaCalculo_*.xlsx'|sort);do
  ssconvert -O 'sheet=Ajuste separator=; format=preserve' --recalc $f /tmp/1.txt &>/dev/null;
  if [ -f /tmp/1.txt ];then
    op="$(cat /tmp/1.txt | grep 'Valor Ajuste')";
    echo "$f $op"|sed -e 's|"||gi'
  fi
done
