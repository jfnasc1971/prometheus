#!/bin/bash
# Lista o "Valor Ajuste" (aba Ajuste) de cada planilha gerada pelo Prometheus.
# Uso: bin/verificar_planilha.sh [pasta]   (padrão: pasta atual)
# Requer ssconvert (pacote gnumeric) para recalcular as fórmulas.
IFS=$'\n'

BASE_DIR="${1:-$(pwd)}"
TMP="$(mktemp --suffix=.txt)"
trap 'rm -f "$TMP"' EXIT

for f in $(find -L "$BASE_DIR" -name 'SIGCT_*.xlsx' | sort); do
  rm -f "$TMP"
  ssconvert -O 'sheet=Ajuste separator=; format=preserve' --recalc "$f" "$TMP" &>/dev/null
  if [ -f "$TMP" ]; then
    op="$(grep 'Valor Ajuste' "$TMP")"
    echo "$f $op" | sed -e 's|"||gi'
  fi
done
