#!/usr/bin/env bash
# Regenera el mapa del código (graph.html, GRAPH_REPORT.md y graph.json) con Graphify.
# Uso: mapa/regenerar.sh   (desde cualquier carpeta; necesita uv o pipx)
# Todo se analiza en local, sin IA ni claves. Si el código no ha cambiado, no toca nada.
set -euo pipefail

# Versión fija para que el mapa solo cambie cuando cambia el código.
# El paquete oficial es «graphifyy», con dos y; el comando es «graphify».
PAQUETE="graphifyy==0.9.134"

MAPA="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
RAIZ="$(dirname "$MAPA")"

if command -v uv >/dev/null; then
  graphify() { uv tool run --quiet --from "$PAQUETE" graphify "$@"; }
elif command -v pipx >/dev/null; then
  graphify() { pipx run --spec "$PAQUETE" graphify "$@"; }
else
  echo "Falta uv (o pipx). Instálalo con: brew install uv" >&2
  exit 1
fi

# Sin esto, Graphify usaría Claude u otra IA para poner nombre a los grupos.
export GRAPHIFY_BACKEND=none
unset GRAPHIFY_OUT

TMP="$(mktemp -d)"
trap 'rm -rf "$TMP"' EXIT
SALIDA="$TMP/ElSoniadero/graphify-out" # el nombre de la carpeta es el título del informe

cd "$RAIZ"
graphify extract . --code-only --force --exclude /mapa/ --out "$TMP/ElSoniadero"
graphify cluster-only "$TMP/ElSoniadero"

for f in graph.json graph.html GRAPH_REPORT.md; do
  [ -s "$SALIDA/$f" ] || { echo "Graphify no ha generado $f; el mapa se queda como estaba." >&2; exit 1; }
done

# El commit y la fecha cambian siempre; solo cuenta si ha cambiado el grafo.
sin_commit() { sed -E 's/"built_at_commit": ?"[^"]*"//' "$1"; }
if [ -f "$MAPA/graph.html" ] && [ -f "$MAPA/GRAPH_REPORT.md" ] && [ -f "$MAPA/graph.json" ] &&
  [ "$(sin_commit "$MAPA/graph.json")" = "$(sin_commit "$SALIDA/graph.json")" ]; then
  echo "El mapa ya estaba al día: sin cambios."
  exit 0
fi

cp "$SALIDA/graph.json" "$SALIDA/graph.html" "$SALIDA/GRAPH_REPORT.md" "$MAPA/"
echo "Mapa actualizado en mapa/. Abre mapa/graph.html en el navegador."
