# Les paquets à donner

Un paquet par système, avec tout dedans : il n'y a ni Java, ni Node, ni base de données à installer.

| Système | Fichier | Comment l'ouvrir |
| --- | --- | --- |
| Linux | `FragmentsInstants-1.0.0-linux-x64.tar.gz` | décompresser, lancer une fois `./ajouter-au-menu.sh`, puis l'ouvrir depuis le menu |
| Windows | `FragmentsInstants-1.0.0-windows-x64.zip` | décompresser, puis double-cliquer sur `FragmentsInstants.exe` |
| Mac (Apple, M1 et suivants) | `FragmentsInstants-1.0.0-mac-arm64.dmg` | ouvrir, puis glisser l'application dans Applications |
| Mac (Intel) | `FragmentsInstants-1.0.0-mac-x64.dmg` | pareil |

L'application ouvre le navigateur toute seule. Une petite fenêtre reste ouverte : la fermer, ou cliquer
sur « Quitter », arrête l'application.

## Les avertissements

Les paquets ne sont pas signés, car les certificats sont payants.

- **Windows** : « Informations complémentaires », puis « Exécuter quand même ». Si Smart App Control est
  actif, Windows bloque l'application sans exception possible.
- **Mac** : après un premier essai refusé, aller dans Réglages Système > Confidentialité et sécurité,
  puis cliquer sur « Ouvrir quand même ».
- **Linux** : pas d'avertissement.

## Les données

| Système | Dossier |
| --- | --- |
| Linux | `~/.local/share/fragments-instants/` |
| Windows | `%APPDATA%\FragmentsInstants\` |
| Mac | `~/Library/Application Support/FragmentsInstants/` |

La base est `fragments-instants.db`. Elle est hors du dossier de l'application : une mise à jour ne
l'efface pas. Pour la sauvegarder, quitter l'application puis copier ce fichier. Les données de
développement (`backend/data/`) ne sont jamais mises dans un paquet.

## Fabriquer les paquets

GitHub le fait sur de vraies machines Windows, Linux et Mac (`.github/workflows/paquets.yml`), et essaie
chaque application avant de la donner :

- à chaque changement de `packaging/` poussé sur `dev` ; les fichiers sont au bas de la page de
  l'exécution, dans l'onglet Actions ;
- quand on pousse une étiquette `v1.0.0` : une version est préparée en brouillon dans Releases. Elle
  n'est visible par les autres qu'après un clic sur « Publish release ».

Sur son propre ordinateur, pour son propre système :

```
node packaging/build.mjs
node packaging/smoke-test.mjs
```

Pour une nouvelle version, changer `VERSION` dans `build.mjs`.

## Comment ça marche

`build.mjs` construit Angular avec la configuration `desktop` (l'API est alors sur `/api`), met les pages
dans le `.jar` du backend avec le profil Maven `desktop`, puis `jpackage` ajoute Java. La classe
`com.fragmentsinstants.desktop.DesktopLauncher` choisit le dossier des données, démarre le serveur sur
`127.0.0.1:47615` et ouvre le navigateur. En développement, rien de tout cela n'est utilisé.
