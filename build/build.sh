#!/bin/bash
# Build do Prometheus (Ant + Maven) e, opcionalmente, commit, push e tag da versão.
#
# Uso:
#   ./build/build.sh                 # só gera o jar (copiado para /projetos/lib), sem testes
#   ./build/build.sh --tests         # gera o jar rodando todos os testes; falha se algum teste falhar
#   ./build/build.sh commit "mensagem"   # gera, faz commit dos arquivos já rastreados, push e tag
#   ./build/build.sh commit "mensagem" --tests
#
# Pode ser chamado de qualquer pasta: o script trabalha a partir da raiz do repositório.
#
# --tests inclui o RelatorioEquipeGoldenTest (comparação com planilhas de referência), que
# usa o banco: exporte PROMETHEUS_DB_PASSWORD. Sem equipes listadas em golden/equipes.csv,
# esse teste é pulado.
#
# Arquivos novos (não rastreados) NÃO são incluídos automaticamente: use git add antes.

# Trabalha sempre a partir da raiz do repositório
cd "$(dirname "$0")/.." || exit 1

ANT_ARGS=()
ARGS=()
for a in "$@"; do
  if [ "$a" == "--tests" ]; then
    ANT_ARGS=(-Dskip.tests=false -Dgolden=true)
  else
    ARGS+=("$a")
  fi
done
set -- "${ARGS[@]}"

if [ "$1" == commit ] && [ -z "$2" ]; then
  echo "Uso: ./build/build.sh commit \"mensagem do commit\""
  exit 1
fi

clear

export JAVA_HOME=/projetos/lib/jvm/jdk1.8
export JAVA_TOOL_OPTIONS="-Dfile.encoding=UTF-8"

BUILD_FILE="prometheus-core/src/main/resources/build.properties"

ant -f build/build.xml "${ANT_ARGS[@]}" || { echo "Falha no build."; exit 1; }

if [ "$1" == commit ]; then

  echo "Commit...."

  NOVOS="$(git ls-files --others --exclude-standard)"
  if [ -n "$NOVOS" ]; then
    echo "Atenção: arquivos novos NÃO incluídos no commit (use git add se forem necessários):"
    echo "$NOVOS"
  fi

  if [ -n "$(git status --porcelain --untracked-files=no)" ]; then
    git commit -a -m "$2" || exit 1
  fi

  git push || exit 1

  LABEL="$(grep -e '^version' $BUILD_FILE | awk -F '=' '{print $2}').$(grep -e '^build.number' $BUILD_FILE | awk -F '=' '{print $2}')"
  echo $LABEL

  # Se a tag já existe, remove (local e remota) antes de recriar
  if git rev-parse -q --verify "refs/tags/v$LABEL" >/dev/null; then
    git tag -d "v$LABEL"
  fi
  if git ls-remote --tags origin | grep -q "refs/tags/v$LABEL$"; then
    git push origin ":refs/tags/v$LABEL"
  fi

  git tag -a "v$LABEL" -m "Versão $LABEL"
  git push origin "v$LABEL"

fi

cp prometheus-core/target/prometheus.jar /projetos/lib/
