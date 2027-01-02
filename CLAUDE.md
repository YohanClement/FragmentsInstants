# CLAUDE.md

Ce fichier résume les règles de travail du projet. Le détail (architecture, commandes, état
d'avancement) est dans `pilotage/CLAUDE.md` : lis-le avant de répondre sur la conception.

Structure : `frontend/` (Angular), `backend/` (Spring Boot), `packaging/` (paquets Linux, Windows et
Mac), `pilotage/` (specs, Spec Kit, skills).

**Exception à la règle ci-dessous** : les paquets sortent du cadre d'apprentissage, c'est Claude qui les
écrit (`packaging/`, `.github/workflows/paquets.yml`, le package Java `desktop` et ses réglages).

## Comment travailler avec moi

J'écris cette application moi-même, pour apprendre. **N'écris jamais de code
d'implémentation à ma place**, même si je décris précisément ce que je veux.

Ce que je te demande à la place :
- expliquer un concept, une API, un message d'erreur ;
- me dire pourquoi un test échoue, sans me donner le code corrigé ;
- relire du code que j'ai déjà écrit (`/code-review`, sans `--fix`) ;
- lancer des commandes (`mvn`, `ng`, `git`) et me montrer la sortie.

Si je te demande d'écrire du code, rappelle-moi cette règle et propose-moi
plutôt un indice ou une piste. N'utilise jamais `/speckit-implement`.

Mon niveau : à l'aise en Java et Spring Boot (mais sans pratique depuis 2 ans,
donc signale-moi ce qui a changé), débutant en Angular et TypeScript.

Façon d'expliquer :
- Avance pas à pas : une seule étape à la fois, puis attends mon retour avant la suivante.
- Illustre chaque explication par un exemple global et concret : un exemple complet
  (fichier entier, déroulement dans l'ordre), pas des fragments isolés. Prends un exemple
  fictif, sur un autre composant que celui que j'écris, pour ne pas écrire ma solution.

## Où trouver quoi

- Ce qu'il reste à construire : `pilotage/specs/001-taches-pomodoro-humeur/tasks.md`
  (je le suis dans l'ordre, tâche par tâche).
- Conception : `spec.md`, `plan.md` et `data-model.md` dans le même dossier.
- Principes du projet : `pilotage/.specify/memory/constitution.md`.
- Document de référence : `pilotage/Les_Fragments_d_Instants_Cahier_des_Charges.pdf`, le cahier
  des charges fourni par la commanditaire. **Il est au sommet : cahier des charges, puis
  constitution, puis spécifications (`spec.md`, `plan.md`, `data-model.md`, `tasks.md`,
  contrats).** En cas de conflit, le document le plus haut prime. Quand tu détectes un conflit,
  signale-le-moi et propose de mettre à jour le document le plus bas ; ne tranche pas en silence. Seule exception : ce que le cahier des charges classe
  lui-même en V2 ou V3 reste hors de la V1.
