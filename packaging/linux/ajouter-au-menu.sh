#!/bin/sh
# Ajoute "Les Fragments d'Instants" au menu des applications (sans droits administrateur).
# À relancer si tu déplaces le dossier. Pour l'enlever : ./ajouter-au-menu.sh --retirer
set -e
folder=$(cd "$(dirname "$0")" && pwd)
menu="${XDG_DATA_HOME:-$HOME/.local/share}/applications"
entry="$menu/fragments-instants.desktop"

if [ "$1" = "--retirer" ]; then
  rm -f "$entry"
  echo "L'application n'est plus dans le menu. Tes données sont toujours là."
  exit 0
fi

mkdir -p "$menu"
cat > "$entry" <<EOF
[Desktop Entry]
Type=Application
Name=Les Fragments d'Instants
Comment=Tâches, Pomodoro et humeur, en douceur
Exec="$folder/bin/FragmentsInstants"
Icon=$folder/lib/FragmentsInstants.png
Terminal=false
Categories=Office;
EOF
echo "C'est fait : cherche « Fragments » dans le menu de tes applications."
