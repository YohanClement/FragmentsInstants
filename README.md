# Les Fragments d'Instants

Une application personnelle pour organiser ses journées en douceur : une liste de tâches, un
minuteur Pomodoro, le suivi de l'humeur et de la fatigue, et des statistiques pour y voir clair.

Elle fonctionne entièrement sur ton ordinateur : pas de compte à créer, et tes données restent dans
un fichier local.

## La télécharger

Pour simplement l'utiliser, il n'y a rien d'autre à installer : prends le fichier de ton système
(Linux, Windows ou Mac) sur [la page des versions](https://github.com/YohanClement/FragmentsInstants/releases). Les étapes et les avertissements possibles
sont expliqués dans [packaging/README.md](packaging/README.md).

La suite de cette page s'adresse à qui veut travailler sur le code.

## Les pages

| Page | Ce qu'on y fait |
| --- | --- |
| Accueil | voir sa journée : progression, temps de focus, Pomodoros, tâches du jour |
| Tâches | créer, modifier, filtrer et terminer ses tâches, ou lancer un Focus sur l'une d'elles |
| Pomodoro | alterner concentration et pauses ; le temps d'une session interrompue est gardé |
| Statistiques | temps par étiquette, focus de la semaine, humeur et fatigues, tâches terminées |
| Étiquettes | créer, renommer et supprimer ses étiquettes |
| Humeurs | noter son humeur et ses fatigues physique et mentale, de 1 à 7 |
| Bilan Hebdo | retrouver l'essentiel de la semaine |
| Paramètres | régler les durées, les coefficients de priorité et le son |

## Lancer l'application depuis le code

Il faut Java 21 et Node.js 24. L'installation complète et les problèmes fréquents sont expliqués pas
à pas dans [INSTALLATION.md](INSTALLATION.md).

Lance les deux programmes en même temps, chacun dans son terminal. Sous Mac ou Linux, remplace
`.\mvnw.cmd` par `./mvnw`.

**Terminal 1, le backend :**

```
cd backend
.\mvnw.cmd spring-boot:run
```

**Terminal 2, le frontend** (`npm install` sert la première fois, et après un `git pull`) :

```
cd frontend
npm install
npx ng serve
```

Ouvre ensuite `http://localhost:4200`.

## Tes données

Lancée depuis le code, l'application enregistre tout dans un seul fichier :
`backend/data/fragments-instants.db`. Pour faire une sauvegarde, arrête le backend, puis copie ce
fichier ailleurs. Git ne l'enregistre pas.

La version téléchargée a sa propre base, dans ton dossier personnel (voir
[packaging/README.md](packaging/README.md)) : les deux ne se mélangent pas.

## Lancer les tests

```
cd backend
.\mvnw.cmd clean test
```

```
cd frontend
npx ng test --watch=false
```

## Comment le projet est construit

| Dossier | Contenu |
| --- | --- |
| `frontend/` | l'interface : Angular 22, TypeScript, Chart.js, tests avec Vitest |
| `backend/` | le serveur : Spring Boot 4.1, Java 21, base SQLite, migrations Flyway |
| `packaging/` | la fabrication des paquets Linux, Windows et Mac |
| `pilotage/` | le cahier des charges, les spécifications et le suivi des tâches |

Seules les données brutes sont enregistrées ; les statistiques sont recalculées à chaque lecture.

Quand le backend tourne, la documentation de l'API est sur
`http://localhost:8080/api/swagger-ui.html`. Les spécifications sont dans
[`pilotage/specs/001-taches-pomodoro-humeur/`](pilotage/specs/001-taches-pomodoro-humeur/).
