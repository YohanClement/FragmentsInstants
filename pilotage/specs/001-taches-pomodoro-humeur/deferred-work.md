# Travail reporté

Ce fichier liste ce qui a été remarqué en relecture et laissé pour plus tard, volontairement. Il ne
remplace pas `tasks.md`, qui reste la référence de ce qu'il faut construire. Ici, on trouve les
finitions et les points ouverts qui n'empêchent pas de passer à la tâche suivante.

Chaque point a une case à cocher : `- [ ]` pour un point ouvert, `- [x]` pour un point fermé. Ne
supprime pas un point traité : coche-le et ajoute à la fin de la ligne la date et le commit, par
exemple `(fermé le 2026-12-15, a1b2c3d)`. S'il est abandonné, coche-le aussi et écris
`(abandonné le …, raison : …)`. Le fichier garde ainsi le suivi de tout ce qui a été reporté.

D'autres points ouverts, plus anciens et surtout côté conception, sont listés dans
`pilotage/CLAUDE.md`, section « Open points to revisit ».

## T045 : écran des réglages (`frontend/src/app/features/settings/settings-page/`)

### Style

- [x] **`padding: auto` n'a aucun effet.** `auto` n'est pas une valeur valide pour `padding`, donc le
  navigateur ignore la ligne sans le signaler. On le trouve dans `.field-hint` et `.status-message`
  (`src/styles.scss`), ainsi que dans `fieldset` et `legend` (`settings-page.scss`). Mettre une
  vraie valeur, ou `0` pour `legend`, qui retire le retrait hérité, ou supprimer la ligne. (fermé le 2027-01-01)
- [x] **`.status-message` n'utilise pas les jetons de la palette.** `border: solid` prend l'épaisseur
  par défaut et la couleur du texte. Écrire plutôt `1px solid var(--color-border)`. Pour bien le
  distinguer d'un `field-hint`, envisager le fond `var(--color-surface)` (prune) avec un texte
  ivoire, pour un aspect de panneau. (fermé le 2027-01-01)
- [x] **Le message d'état est en haut de la page, alors que le bouton Enregistrer est en bas.** Après un
  clic, il peut apparaître hors de vue. Déplacer `<p role="status">` juste sous le bouton
  Enregistrer. (fermé le 2027-01-01)
- [x] Détails : `padding: 0rem` s'écrit `0`, et il reste un commentaire `//padding: 1.5rem 0;` dans
  `fieldset`. (fermé le 2027-01-01)

### Textes

- [x] Écrire « 0,05 » avec une virgule dans les messages des coefficients (français), même si le code
  utilise `0.05`. (fermé le 2027-01-01, commit de T099)
- [x] Seuil de pause longue : « Il faut au moins 1 pomodoro » est plus parlant que « La valeur doit être
  d'au moins 1 ». (fermé le 2027-01-01)

### Accessibilité (facultatif)

- [x] Relier chaque `<p class="field-hint">` à son champ, pour qu'un lecteur d'écran l'annonce avec le
  champ : donner un `id` au `<p>` et mettre `aria-describedby="cet-id"` sur l'`<input>`. (fermé le 2027-01-01)

### Idées (facultatif)

- [ ] Distinguer visuellement un message de succès d'un message « à revoir », par exemple avec une
  bordure vert forêt pour le succès. Il faudrait que le `.ts` sache de quel genre est le message.

### Test (`settings-page.spec.ts`)

- [x] `provideRouter([])` est inutile, puisque la page n'a pas de `routerLink`. Le retirer, avec son
  import. (fermé le 2027-01-01)
- [x] Renommer le test « charge les préférences au démarrage » en « charge les réglages au démarrage ». (fermé le 2027-01-01)

## T044 : service `SettingsApi` (`frontend/src/app/core/services/settings-api.ts`)

- [ ] Facultatif : le fichier `settings-api.spec.ts` ne contient que le test généré « should be
  created ». Deux tests vérifieraient que `get()` envoie un `GET` et `update()` un `PUT` sur
  `…/settings`. C'est le genre d'erreur que ces tests attrapent : l'URL a pointé un moment vers
  `/tasks`. Prendre `tasks-api.spec.ts` comme modèle.

## T056 : minuteur `PomodoroTimerService` (`frontend/src/app/features/pomodoro/pomodoro-timer.service.ts`)

- [ ] **Changer de tâche pendant une session (option B).** En V1, `selectTask` ne fonctionne qu'en
  `STANDBY` (option A, décision du 2026-12-19). Option B possible : enregistrer la session en cours
  comme `INTERROMPUE` sur l'ancienne tâche, puis en démarrer une sur la nouvelle. Garder le temps
  restant demanderait de faire évoluer le modèle.
- [x] **Enregistrer la session quand l'onglet est fermé** (scénario 3 de US2 : « ou ferme
  l'application »). `beforeunload` ne garantit pas qu'une requête HTTP aboutisse ; piste :
  `navigator.sendBeacon`, ou mémoriser la session en cours dans `localStorage` et l'envoyer au
  prochain lancement. (fermé le 2027-01-01 : événement `pagehide`, qui appelle `reset()`, et requête
  envoyée avec `keepalive` ; vérifié dans Chrome, à la fermeture et au rechargement)
- [x] **Choisir automatiquement la pause longue.** `nextMode` passe toujours d'un Focus à la pause
  courte. Le seuil `pomodorosBeforeLongBreak` et la formule backend `PomodorosBeforeLongBreak`
  existent déjà ; il faudrait connaître le nombre de Pomodoros terminés du jour. (fermé le 2027-01-01, commit de T101)
- [ ] Facultatif : le commentaire `// --- 3. Valeurs déduites` est placé après `modeDurationMs` et
  `nextMode`, qui sont aussi des valeurs déduites, et `tick()` est rangée entre les champs et les
  `computed`. Regrouper : champs, valeurs déduites, constructeur, actions publiques, méthodes privées.

## T089 : courbes humeur et fatigue (`frontend/src/app/features/charts/mood-fatigue-trend-chart/`)

### Accessibilité

- [ ] **Masquer une courbe au clavier.** On masque une courbe en cliquant sur la légende de Chart.js, qui
  est dessinée dans le `<canvas>` : elle n'est accessible ni au clavier, ni aux lecteurs d'écran.
  Piste : trois boutons avec `aria-pressed`, comme les filtres de la page Tâches, et la propriété
  `hidden` de chaque série.

## Paquets (version 1.0.0)

- [ ] **Le fuseau horaire est toujours celui de Paris.** Le backend calcule chaque « jour » avec
  `Europe/Paris`, écrit dans plusieurs services. C'est juste en France, mais chez quelqu'un qui vit
  ailleurs, la journée changerait à la mauvaise heure. Piste : un seul endroit qui donne le fuseau de
  l'ordinateur (`ZoneId.systemDefault()`), utilisé partout.
