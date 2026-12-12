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

- [ ] **`padding: auto` n'a aucun effet.** `auto` n'est pas une valeur valide pour `padding`, donc le
  navigateur ignore la ligne sans le signaler. On le trouve dans `.field-hint` et `.status-message`
  (`src/styles.scss`), ainsi que dans `fieldset` et `legend` (`settings-page.scss`). Mettre une
  vraie valeur, ou `0` pour `legend`, qui retire le retrait hérité, ou supprimer la ligne.
- [ ] **`.status-message` n'utilise pas les jetons de la palette.** `border: solid` prend l'épaisseur
  par défaut et la couleur du texte. Écrire plutôt `1px solid var(--color-border)`. Pour bien le
  distinguer d'un `field-hint`, envisager le fond `var(--color-surface)` (prune) avec un texte
  ivoire, pour un aspect de panneau.
- [ ] **Le message d'état est en haut de la page, alors que le bouton Enregistrer est en bas.** Après un
  clic, il peut apparaître hors de vue. Déplacer `<p role="status">` juste sous le bouton
  Enregistrer.
- [ ] Détails : `padding: 0rem` s'écrit `0`, et il reste un commentaire `//padding: 1.5rem 0;` dans
  `fieldset`.

### Textes

- [ ] Écrire « 0,05 » avec une virgule dans les messages des coefficients (français), même si le code
  utilise `0.05`.
- [ ] Seuil de pause longue : « Il faut au moins 1 pomodoro » est plus parlant que « La valeur doit être
  d'au moins 1 ».

### Accessibilité (facultatif)

- [ ] Relier chaque `<p class="field-hint">` à son champ, pour qu'un lecteur d'écran l'annonce avec le
  champ : donner un `id` au `<p>` et mettre `aria-describedby="cet-id"` sur l'`<input>`.

### Idées (facultatif)

- [ ] Distinguer visuellement un message de succès d'un message « à revoir », par exemple avec une
  bordure vert forêt pour le succès. Il faudrait que le `.ts` sache de quel genre est le message.

### Test (`settings-page.spec.ts`)

- [ ] `provideRouter([])` est inutile, puisque la page n'a pas de `routerLink`. Le retirer, avec son
  import.
- [ ] Renommer le test « charge les préférences au démarrage » en « charge les réglages au démarrage ».

## T044 : service `SettingsApi` (`frontend/src/app/core/services/settings-api.ts`)

- [ ] Facultatif : le fichier `settings-api.spec.ts` ne contient que le test généré « should be
  created ». Deux tests vérifieraient que `get()` envoie un `GET` et `update()` un `PUT` sur
  `…/settings`. C'est le genre d'erreur que ces tests attrapent : l'URL a pointé un moment vers
  `/tasks`. Prendre `tasks-api.spec.ts` comme modèle.
