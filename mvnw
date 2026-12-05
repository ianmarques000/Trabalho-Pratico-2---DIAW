#!/bin/sh
# Maven Wrapper simplificado: baixa o Maven na primeira execução (em ~/.m2/wrapper) e o executa.
set -e
BASE_DIR=$(cd "$(dirname "$0")" && pwd)
URL=$(sed -n 's/^distributionUrl=//p' "$BASE_DIR/.mvn/wrapper/maven-wrapper.properties" | tr -d '\r')
NAME=$(basename "$URL" -bin.zip)
DIST_DIR="${MAVEN_USER_HOME:-$HOME/.m2}/wrapper/dists/$NAME"
MVN="$DIST_DIR/$NAME/bin/mvn"

if [ ! -x "$MVN" ]; then
  echo "Baixando $NAME ..." >&2
  mkdir -p "$DIST_DIR"
  TGZ_URL="${URL%-bin.zip}-bin.tar.gz"
  TMP="$DIST_DIR/download.tar.gz"
  if command -v curl >/dev/null 2>&1; then
    curl -fsSL "$TGZ_URL" -o "$TMP"
  elif command -v wget >/dev/null 2>&1; then
    wget -q "$TGZ_URL" -O "$TMP"
  else
    echo "Erro: instale curl ou wget." >&2; exit 1
  fi
  tar -xzf "$TMP" -C "$DIST_DIR"
  rm -f "$TMP"
fi

exec "$MVN" "$@"
