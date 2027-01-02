# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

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

## Project status

This repo is a [GitHub Spec Kit](https://github.com/github/spec-kit) project. **V1 is complete and
published as version 1.0.0 (2027-01-02).** The application is written **manually by the user, task by task** — not by the agent. The
**authoritative design docs live under `pilotage/specs/001-taches-pomodoro-humeur/`**, not in this file —
read them before answering questions about the design.

**Precedence rule (user decision, 2026-11-20)**: the client's brief
`pilotage/Les_Fragments_d_Instants_Cahier_des_Charges.pdf` (in French) is at the top. Order, written
in the constitution's Governance section since 1.1.0: 1) the brief, 2) the constitution, 3) the Spec
Kit artifacts (spec, plan, data-model, contracts, tasks). On a conflict, the higher document wins:
point the conflict out to the user and propose updating the lower one, never resolve it silently.
Exception: what the brief itself classifies as V2/V3 stays out of V1 (constitution VII).

Spec Kit artifacts:

- `spec.md` — feature spec: user stories (US1-US8, all Priority P1), functional requirements
  (FR-001..FR-046), success criteria, clarifications, edge cases.
- `plan.md` — architecture decisions, tech stack with verified versions, timezone (`Europe/Paris`),
  constitution gate check.
- `data-model.md` — entities, the 9 pure domain formulas (numbered table), id strategy decision.
- `contracts/api-overview.md` — REST endpoint contract (human-readable; springdoc generates the
  live OpenAPI spec at `/api/v3/api-docs` once the backend runs).
- `research.md` — dependency version research and rationale.
- `quickstart.md` — manual validation scenarios, one per user story.
- `tasks.md` — the dependency-ordered, numbered (T001-T108, all done) execution plan. **This is the source
  of truth for "what to build next."** The user works through it manually, in order; don't
  reorder phases without checking the Dependencies section first.

**Where we stopped (2026-11-20)**: all JPA entities (T008–T012) and all repositories
(T013–T017) are done, each repository with a `@DataJpaTest` test; the full backend suite passes.
`TaskRepository` keeps a few extra query methods commented out (not required by T013, untested);
revive them only when a service needs one. `SettingsEntity` has no all-args constructor on purpose
(single row seeded by `V3`, never created by the app). T018 is done: `application.yml` sets
`open-in-view: false`, `flyway.locations`, springdoc paths, and a custom property
`fragments-instants.cors.origine-frontend` (Spring has no standard MVC CORS property) that T020
`CorsConfig` must read instead of hardcoding the origin; `backend/data/.gitkeep` keeps the folder.
T019 is done: `application/BusinessRuleException` (unchecked, message only) and
`infrastructure/web/GlobalExceptionHandler` mapping it to 422 with the `BusinessRuleErrorResponse`
record; it uses `HttpStatus.UNPROCESSABLE_CONTENT` (`UNPROCESSABLE_ENTITY` is deprecated in Spring 7)
and does not extend `ResponseEntityExceptionHandler`, so 400 validation errors keep Spring's default
body. Not exercised by a test yet: check it with the first controller that throws it (tags, T061+).
T020 is done: `infrastructure/web/CorsConfig` (`WebMvcConfigurer`) maps `/api/**` to the origin
read from `fragments-instants.cors.origine-frontend`, with `allowedMethods("GET","PUT","POST","DELETE")`
(Spring's default is only GET/HEAD/POST; the contract needs PUT and DELETE). No automated test:
`@DataJpaTest` does not load the web layer. Checked manually on the running app with `curl.exe -X OPTIONS`
preflights: origin `localhost:4200` → 200 with the Allow-Origin/Allow-Methods headers, another origin → 403.
T021 is done: `frontend/src/app/core/models/` holds `tag`, `task`, `pomodoro-session`, `mood-entry`,
`settings`, `dashboard`, `stats` and `api-error` (the 8th file, for the `REGLE_METIER_VIOLEE` body)
`.model.ts`. Conventions used: enums as string-literal unions; separate response and `…Request`
interfaces (requests omit server-owned fields such as `id`, `status`, `actualDurationSeconds`);
`| null` only where the backend really sends null (never on counts/lists, per the constitution).
JSON field names follow the contract where it names them, otherwise they are the user's choice and
must be aligned with the backend DTOs when those are written. Checked with
`npx tsc --noEmit -p tsconfig.app.json` (no output = OK). `npm install` had never been run in
`frontend/`; it now has (npm blocks the install scripts of esbuild/lmdb/@parcel/watcher/
msgpackr-extract by default: if `ng serve`/`ng build` fails on one of them, see
`npm install-scripts approve`; don't run `npm audit fix` blindly).
T022 is done: `app.routes.ts` declares 7 lazy routes (`loadComponent`) with tab `title`s; the
dashboard lives at `/dashboard`, not `/` (user decision, deviation recorded in tasks.md): `/` and
unknown URLs reach `/tasks` through the last route `{ path: '**', redirectTo: 'tasks' }` (there is
no explicit `''` redirect). The 7 page components were generated empty (`ng generate component`)
at the paths later tasks expect: `features/dashboard/dashboard-page`, `features/tasks/task-list`,
`features/pomodoro/pomodoro-page`, `features/tags/tags-page`, `features/mood/mood-entry-page`,
`features/charts/charts-page` (route `/stats`), `features/settings/settings-page`.
`shared/components/app-shell` (selector renamed `app-shell`) holds `<nav>` with `routerLink`s and
`<main><router-outlet/></main>`; `App` only renders `<app-shell/>`. Testing lesson: `TestBed` does
not read `app.config.ts`, so any spec rendering a `routerLink` needs `providers: [provideRouter([])]`
(not in `imports`), else `NG0201 No provider for ActivatedRoute`. `app.spec.ts`'s demo `h1` test was
replaced by "should render the shell". `npx ng test --watch=false`: 10 tests pass; `npx ng build` OK
(note: `tsc` alone does not check templates, `ng build` does). Open: `RouterLinkActive` not used
yet; menu label/title "Etiquettes" lacks its accent.
T023 is done: `frontend/src/styles.scss` defines, on `:root`, the palette named after the brief
(`--color-heliotrope`, `--color-dore-ancien`, `--color-prune`, `--color-vert-foret`, `--color-ivoire`,
plus `--color-nuit: #1A053B` for the main background, a very dark violet chosen by the user) and role
tokens that components must use instead of palette colors: `--color-bg` (nuit), `--color-surface`
(prune, panels), `--color-text` (ivoire), `--color-link` (heliotrope), `--color-border` and
`--color-focus` (doré ancien); `color-scheme: dark`; `body`, `a` and `:focus-visible` rules.
Contrast on `#1A053B`: ivoire 15.3, héliotrope 7.1, doré ancien 6.0 (all pass AA for normal text);
héliotrope on vert forêt is only 4.2, so never put normal-size links/text in héliotrope on a
vert-forêt surface. Pitfall met: a `var()` pointing to a renamed/missing variable fails silently
(the declaration is dropped, e.g. no focus ring at all).
T024 is done: `FragmentsInstantsApplicationTests` (`@SpringBootTest`) now points at
`target/smoke-test.db` and deletes it in a static `@BeforeAll` (`Files.deleteIfExists(Path.of(...))`,
path relative to `backend/`, no leading `/`), so Flyway applies all 4 migrations from scratch on every
run (log: "Successfully applied 4 migrations"; "Schema is up to date" would mean the delete failed).
It checks: context loads, 8 tags with `Autre` protected, 1 settings row with the V3 defaults
(`BigDecimal` compared with `isEqualByComparingTo`, never `isEqualTo`). Before T024 the generated
`contextLoads()` ran Flyway against the real `data/fragments-instants.db`; no test uses it anymore.
Full backend suite: 24 tests pass. **Phase 2 (Foundational) is complete.**
**Phase 3 (US1, tasks, T025–T040) and Phase 4 (US8, settings, T041–T045) are complete** (2026-12-12),
both merged into `master` with a `--no-ff` merge commit per user story ("US1 : …", "US8 : …");
daily work stays on `dev`. Details of what each task built: see `git log` (one commit per task).
Frontend conventions set during these phases:
- Services in `core/services/` (`TasksApi`, `SettingsApi`): `@Service()`, `inject(HttpClient)`,
  URL from `environment.apiBaseUrl`, explicit `Observable<…>` return types.
- Forms use Signal Forms (`@angular/forms/signals`): `signal<Model>(initial)` + `form(signal, rules)`
  + `[formField]` + `FormField` in `imports`. Rules (`required`, `min` with `{ message }`) live in
  the `.ts`; never `min`/`required` attributes in the HTML (error NG8022). Put `novalidate` on
  `<form>`: Angular copies `min` onto the native input, and without `novalidate` the browser's own
  validation blocks the `submit` event, so the component's method and kind messages never run.
  `min` is inclusive, and must match the input's `step` (the browser counts steps from `min`).
- Errors shown under a field only when `touched() && invalid()`, in `<p class="field-hint">`
  (global style, token `--color-hint` = doré ancien, no red); form-level messages in an always-present
  `<p role="status">` (class `status-message`, emptied with `:empty`).
- Component tests replace the whole API service with a fake (`{ provide: XApi, useValue: fake }`,
  `vi.fn().mockReturnValue(of(...))`, see `task-list.spec.ts`); a component that calls the real
  `HttpClient` in a test makes a real request (`ECONNREFUSED` "Unhandled Errors" in Vitest).
- Pitfall met: the editor's auto-import added `import { error } from 'console'` when typing the
  `error:` key of `subscribe({ next, error })`; `ng build` passed, `ng test` failed (TS2591).
- `SETTINGS_DEFAULT` (`settings.model.ts`) feeds the settings form and its "Revenir aux valeurs par
  défaut" button (user addition, noted in tasks.md T045); it must stay equal to `V3`.
- Prettier was run on the whole front (commit "Prettier sur le front"): 2-space indent everywhere.
Polish deliberately left for later is tracked in `specs/001-taches-pomodoro-humeur/deferred-work.md`
(checkboxes; closed items are checked with date and commit, never deleted).
**Phase 5 (US2) in progress (2026-12-15)**: T046–T052 done. The three formulas take domain types,
never JPA entities: `SessionSummary(CompletionStatus status, Mode mode, int actualDurationSeconds)`
is the input record shared by `FocusTimeTotal.sum(list)` (FOCUS with `>= 60` s, any status) and
`PomodoroDailyCount.count(list)` (FOCUS + TERMINEE); `PomodorosBeforeLongBreak.remaining(count,
threshold)` returns `RemainingPomodoro(int remaining, NextBreakType nextBreakType)`, with
`NextBreakType { COURTE, LONGUE }` (not `Mode`, which also holds FOCUS). The future service maps
entities to `SessionSummary`. 18 domain tests pass. T049 `PomodoroSessionControllerTest` (4 cases:
duration 600 computed server-side, a client-sent `actualDurationSeconds: 42` ignored, with/without
`taskId`, missing `completionStatus` → 400 and nothing stored) is green since T054.
Testing lessons: Maven compiles all tests even with `-Dtest`, so one missing class blocks every
run; VS Code's Eclipse compiler can leave stale classes in `target/` ("Unresolved compilation
problem" at run time): use `./mvnw.cmd clean test …` when the output looks odd.
T053–T054 done (2026-12-15, commits `eb9bf3c`, `b527c2e`):
- FR-012 closed: `PomodoroSessionEntity`'s constructor takes no duration and computes
  `actualDurationSeconds = Math.toIntExact(Duration.between(startedAt, endedAt).toSeconds())`
  (not `toMinutesPart()`/`toSecondsPart()`, which return only the clock remainder); no setters on
  `id`, `startedAt`, `endedAt`, `createdAt`; no-arg constructor `protected`.
- `application/PomodoroSessionService`: `createPomodoro(mode, start, end, status, taskId)` rejects
  `end` before `start` with `BusinessRuleException` (422; equal = 0 s accepted), loads the task only
  if `taskId != null` (unknown → `orElseThrow()` → 404); `getPomodorosOfDay(LocalDate)` turns the day
  into `[start, end[` in `Europe/Paris` with `date.plusDays(1).atStartOfDay(zone)` (never
  `+86400 s`: DST days last 23/25 h).
- Range queries never use `Between` (SQL `BETWEEN` includes the end bound, so a midnight session
  would count for two days): `findByStartedAtGreaterThanEqualAndStartedAtLessThan` and
  `findByCompletedAtGreaterThanEqualAndCompletedAtLessThan` (also fixed in `TaskService`).
  Spring Data pitfalls met: repeat the property after `And` (else "No property 'lessThan'"), and
  the keyword is `GreaterThanEqual`, not `…Equals` (parsed as `Equals` → "No property 'greaterThan'
  found for type 'Instant'"). User decision: no midnight-boundary repository tests.
- `infrastructure/web/PomodoroSessionController` (`POST` → 201, `GET ?date=` with `@RequestParam
  @DateTimeFormat(iso = ISO.DATE)`; `@PathVariable` there gave a 500) and `dto/PomodoroSessionDto`
  (request: `@NotNull` on mode/startedAt/endedAt/completionStatus, `taskId` optional, no duration;
  response: the 8 fields of the front `PomodoroSession`, `taskId` null-safe). `TaskDtos` was renamed
  `TaskDto`. Jackson 3 (Boot 4) **ignores** unknown JSON fields (T049 case 2 is green).
- US1 bug fixed: `TaskService.deleteTask` sets `task = null` on the task's sessions (via
  `findByTask`) before deleting it. Without this, in a `@Transactional` test the next query's flush
  fails with `TransientPropertyValueException`: the DB's `ON DELETE SET NULL` is invisible to
  Hibernate's in-memory objects.
Full backend suite: 74 tests pass.
- `ZoneId.of("Europe/Paris")` is still written inline in `TaskService` (twice) and in
  `PomodoroSessionService`; a single shared constant would be better.
T055 done (2026-12-18, commit `907688f`): `PomodoroApi` with `create` plus a user addition
`list(date)` (`?date=YYYY-MM-DD`, built from the local date, never `toISOString()`).
T056 done (2026-12-19), built with the user in small numbered "morceaux" (works well, see memory).
`pomodoro-timer.service.ts` (generated with `ng generate service … --type=service`: Angular 20+
drops the `.service` suffix otherwise). States `'STANDBY' | 'RUNNING' | 'PAUSED'` (states, not
actions). Raw signals: `_mode`, `accumulatedMs`, `runStartedAt` (current running period),
`sessionStartedAt` (never changes on resume), `now` (only advanced by the tick), `_taskId`,
`settings` (starts at `SETTINGS_DEFAULT`). Overridable `protected clock()` for T058. Computed:
`modeDurationMs` (from `settings`), `nextMode`, `elapsedMs`, `remainingMs` (`Math.max(0, …)`),
`display` (`Math.ceil` on seconds, `Math.floor` on minutes). Private `tick()` every 250 ms: sets
`now`, then calls `finishSession()` when `remainingMs() === 0` (chosen over `effect()`, which runs
later and is harder to test). Public actions each read the clock once: `selectTask` (STANDBY only,
option A), `start`, `pause`, `resume`, `reset` (saves `INTERROMPUE` with the running time computed
from `runStartedAt`, **before** clearing), `skip` (= `reset()`, mode ← `nextMode()`, auto-`start()`
only if the new mode is a break), `loadUserSettings()` (constructor + T057 on each display; the
`STANDBY` guard sits in `next`, at response time). Private: `finishSession` (saves `TERMINEE` with
the mode's full duration = theoretical end, even after sleep), `clearSession`, `saveSession`
(`taskId` sent only for FOCUS). Decision A (2026-12-18, spec Clarifications, FR-012, data-model,
contract): the front sends an **effective** `endedAt = startedAt + running time`, so pauses never
count as focus time; backend unchanged. Ending a Focus early stays `INTERROMPUE` (FR-033 kept,
user decision). All decisions are listed in tasks.md T056; open items (task switch option B, save
on tab close, automatic long break) in `deferred-work.md`. The generated `pomodoro-timer.service.spec.ts`
creates the real service, so it sends a real `GET /api/settings`: T058 must fake `PomodoroApi` and
`SettingsApi`. 15 test files / 24 tests pass.
T058 done (2026-12-19): `pomodoro-timer.service.spec.ts`, 6 tests. Setup: `vi.useFakeTimers()` +
`vi.setSystemTime(...)` **before** `TestBed.inject` (the constructor starts the interval and reads
the clock), fakes for `PomodoroApi` (`create`) and `SettingsApi` (`get` → `of(SETTINGS_DEFAULT)`),
`vi.useRealTimers()` in `afterEach`. `vi.advanceTimersByTime` = normal time (ticks fire);
`vi.setSystemTime` = system sleep (clock jumps, no tick), then `advanceTimersByTime(250)` for the
first tick after wake. Sent requests are read with `create.mock.calls[0][0]`, typed as
`PomodoroSessionRequest` (it is `any` otherwise, so a wrong field name gives `undefined` instead of a
compile error); `toISOString()` always writes milliseconds (`.000Z`). The duplicate-save check stays
green even without `finishSession`'s guard (after `clearSession`, `remainingMs` is the full duration
again): the guard is a second safety. Full front suite: 15 files / 29 tests pass.
T057 done (2026-12-19): `pomodoro-page` injects the timer (`protected`, read by the template) and
calls `timer.loadUserSettings()` in its constructor (the page is recreated on each visit, the root
service survives, so the timer keeps running on other pages); loads `tasksApi.list('all')` into a
private raw signal and a `computed` `toDoTasks` (excludes `TERMINEE`, keeps `EN_PAUSE`, user
choice); `pomodoroModeLabels: Record<PomodoroSessionMode, string>` for gentle mode labels; buttons
in a `@switch` on `timer.state()` (STANDBY: Démarrer; RUNNING: pause + Remise à zéro; PAUSED:
Reprendre + Remise à zéro) with "Passer à la suite" outside it; task `<select>` (label + select in a
flex `.pomodoro-task` wrapper) disabled unless `STANDBY`, `[selected]` read from `timer.taskId()`,
`onTaskChange` converts the string value (`'` → `null`, else `Number`). `.scss`: column card,
countdown `5rem` with `font-variant-numeric: tabular-nums` and `line-height: 1`, default `<h1>`/`<p>`
margins removed. Pitfalls met: two inverted conditions (`selectTask` guard, `[disabled]`), `label
for` not matching the `id`, labels copied from examples ("Lancer la tâche", "Tâche suivante": `skip`
changes the mode, never the task). `pomodoro-page.spec.ts` fakes the timer with its **public** facade
only (4 real `signal`s: `state`, `mode`, `taskId`, `display`; 7 `vi.fn()` methods; no type annotation,
which would require every member) and `TasksApi`. Full front suite: 15 files / 29 tests pass.
**US2 is complete.**
**Phase 6 (US4, tags, T059–T065) is complete** (2026-12-22). US2 and US4 were merged into `master`
(`befe90b`, `3467ddb`) and pushed; `dev` and `master` have the same content. The user validated US4;
whether quickstart.md scenario 2 (Pomodoro) was run by hand is not recorded. Backend suite: 80 tests
pass; front suite: 16 files / 31 tests pass.
- `application/TagService`: create, rename, delete, list. `Autre` is protected; duplicate names are
  compared in Java (`findAll` + `equalsIgnoreCase`, accents included), excluding the renamed tag;
  delete detaches the tag from its tasks (`findByTagsContaining`) and gives `Autre` to tasks left
  with none. `TagController` + `dto/TagDto`; `DELETE /tags/{id}` returns 200 (added to the contract).
- Front: `TagsApi`; `tags-page` (list, create with Signal Forms, inline rename, delete with
  `confirm`, form in a sticky column). User decision: `Autre`'s buttons are hidden, with no
  "protected" label (recorded in tasks.md T064). `task-form`: tag checkboxes (`tagIds` in the form
  model, prefilled on edit), title depends on create/edit.
- Testing lesson: after a request in a `@Transactional` test, `entityManager.flush()` + `clear()`
  before re-reading, else the cached objects hide what was (not) written.
- Left over (`task-form.spec.ts` fakes `TagsApi` since 2026-12-26, no real request left): `task-form.ts` has a `tagsId` field duplicating `taskId` (it holds the task id); typos "Echéance"
  (task form), "Nom de la tag" and missing final periods (tags page); tag names are not `strip()`ped;
  `TaskDto` still has its own `TagResponse`, identical to `TagDto`'s.
**Phase 7 (US5, mood and fatigue, T066–T072) is complete** (2026-12-26), merged into `master`. Backend
suite: 87 tests pass; front suite: 17 files / 34 tests pass, with no unhandled error.
- `domain/`: `MoodSummary` (the 3 `int` scores, no date) → `WeeklyMoodFatigueAverage.of(list)` returns
  `Optional<GlobalAverageMood>` (3 `double`s; empty week = `Optional.empty()`, never 0). The mapping
  to `null` per scale is left to the dashboard DTO (T077).
- `application/MoodEntryService`: `saveToday` (create or update, score outside 1–7 → 422), `getToday`
  (`Optional`), `getBetween`. User decision: the three rejection messages stay identical for now
  (they do not name the score concerned).
- `MoodEntryRepository.findByDateBetweenOrderByDateAsc` returns a sorted `List` (it was an `Optional`,
  which would fail with two entries in the range). `Between` is right here: whole days, both ends included.
- `MoodEntryController` + `dto/MoodEntryDto`: `GET`/`PUT /mood-entries/today` (`GET` = 200 with an empty
  body when today has no entry) and `GET /mood-entries?from=&to=`, which has no web test yet (add one
  with the charts, Phase 9). `@NotNull` needs `Integer`: it does nothing on an `int`.
- Front: `MoodApi` (`getToday` → `MoodEntry | null`, `putToday`, `get(from, to)`); `TodayMoodResponse` removed.
- `mood-entry-page`: three `type="range"` sliders with Signal Forms (`min` 1, `max` 7). User decision:
  they start at 4 when today has no entry, with no "not chosen" state; nothing is saved without a click
  on "Enregistrer". Loaded scores are copied one by one, so `id`/`date`/`updatedAt` are never sent back.
  The value follows the thumb: `[style.--ratio]="(score - 1) / 6"` read by `left: calc(…)` in the `.scss`.
  Each slider's `aria-describedby` points at its `.scale-bounds` block, which holds the FR-018 texts.
- The spec uses three different scores, so that two swapped fields are detected.
- Left over: the `=== 0 ? '–' :` tests in `mood-entry-page.html` are dead code (0 can no longer occur).
**Phase 8 (US3, dashboard, T073–T080) is complete** (2026-12-30), merged into `master`. Backend suite:
94 tests pass; front suite: 18 files / 37 tests pass.
- `DailyProgress.percentage(finished weight, planned weight)`: `BigDecimal`, 2 decimals half up, `× 100`
  **before** dividing (rounding last). Left over: `DailyProgressTest` still rounds 1/6, which also passes
  when `100 ÷ planned` is rounded first; 100/150 → 66.67 would catch that mistake.
- `application/DashboardService.getToday()` returns the record `DashboardSummary` (domain types and
  entities, not JSON). User decision: `todaysTasks` includes the tasks completed today
  (`TaskService.getPlannedTodayTasks()`), unlike the `today` filter. Focus time: seconds summed, then `/ 60`.
  Mood week: Monday to Sunday (`TemporalAdjusters.previousOrSame`).
- Pitfalls met: a `@Service` with `@Transactional` needs a visible constructor (CGLIB subclass); two Maven
  runs at once on the same `target/` give false failures ("No qualifying bean").
- The user asked for very small steps ("petit bout par petit bout"), with a table "example → your code".
- `DashboardController` + `dto/DashboardDto`: a controller that converts tasks to `TaskResponse` needs
  Spring's `@Transactional` on the class (like `TaskController`), because `TaskEntity.tags` is `LAZY` and
  `open-in-view` is `false`. Without it: 500 (`LazyInitializationException`) in the real app, while the
  `@Transactional` tests stay green. Check such endpoints on the running app.
- Always compile with `clean`: VS Code compiles into the same `target/`, so `mvnw compile` alone can
  report success on code that does not compile.
- Front: `DashboardApi.getToday()`; `dashboard-page` shows the running timer (`PomodoroTimerService`, hidden
  in `STANDBY`), cards (`.cards`/`.card`), next break, and two lists side by side, `toDoTasks` and
  `completedTasks` (`computed`; user decision). Averages use `DecimalPipe` (`'1.0-1'`). The spec fakes
  `DashboardApi` and the timer.
- Left over: example names remain in the front (`.loan-lists`, two test names of `dashboard-page.spec.ts`),
  and the sentence before the long break reads "1 pomodoros" and suggests there is no rest until then.
**Phase 9 (US6, charts, T081–T091) is complete** (2026-12-31), merged into `master`.
- `TagPercentageBreakdown.apply(Map<Long, BigDecimal>)`: tag id → seconds in, tag id → percentage out
  (2 decimals half up). It computes the total itself; total 0 keeps every tag, at 0.
- `application/StatsService`: `getWeeklyFocus()`, `getMoodEntries(from, to)`, `getCompletedTasksByDay(from, to)`
  and `getTagBreakdown(from, to)`, which starts from all the tags at 0 and shares each session between the
  current tags of its task (`Autre` without a task). The "FOCUS and >= 60 s" rule is not rewritten: each
  session goes through `FocusTimeTotal.sum(List.of(summary))`. The period total adds up whole seconds, not
  the shares (rounding could lose a minute).
- `StatsController` returns the `application/` records directly (`DailyFocus`, `DailyCompletedTasks`,
  `TagBreakdown`/`TagShare`: contract names, no entity); only the trend has a DTO
  (`StatsDto.MoodFatigueTrendResponse`). `period` is a `String` turned into dates by a `switch`; any other
  value gives 400 (no test for it).
- Contract completed after the brief (user decision): the donut also returns `totalMinutes` and a duration per
  tag (section 7); `completed-tasks-by-day` returns every day of the range, 0 included (section 11), unlike
  the mood trend, where a day without an entry is absent.
- Front: `StatsApi` (4 methods) and the `TagBreakdown` model. `http.get<T>` trusts the type it is given: a wrong
  model compiles and only shows up as an empty chart.
- Working with the user: examples need a table "example → your code"; names copied from the example are the
  most frequent slip, so check them at each step.
- Left over: the test name `deliveredParcelsAreCountedByDay` (`StatsControllerTest`) comes from an example.
- Front charts (`features/charts/`): `tag-donut`, `weekly-focus-chart`, `mood-fatigue-trend-chart`,
  `completed-tasks-chart`, assembled by `charts-page`. ng2-charts is set up in `app.config.ts`
  (`provideCharts`, with light default colors for the dark background). `core/utils/week-days.ts`
  (`weekDays(today)`) gives the 7 local dates of the week, Monday first. A day without a mood entry is
  `null` in the chart (a hole), never 0; a day without focus or completed task is 0.
- Series colors were checked for contrast and color blindness on `#1A053B`; the donut has 8 colors, then grey.
- Chart tests read `component['chartData']()`: jsdom has no canvas ("Not implemented:
  HTMLCanvasElement's getContext()" lines are harmless). Tests that depend on the week freeze the date with
  `vi.useFakeTimers({ toFake: ['Date'] })`.
- The initial bundle is slightly over the 500 kB budget since `provideCharts` (a warning, not an error).
**Phase 10 (US7, persistence, T092–T093) and Phase 11 (polish, T094–T099) are complete** (2027-01-01),
merged into `master` and pushed. Backend suite: 104 tests pass; front suite: 23 files / 51 tests pass.
- `PersistenceAcrossRestartTest` starts the application twice with `SpringApplicationBuilder`. Pass the test
  database URL in `run("--spring.datasource.url=…")`, never in `.properties(…)`: those are only defaults, so
  `application.yml` would win and the test would write to the real database.
- springdoc is enabled; everything is behind the `/api` context path (`/api/swagger-ui.html`). Swagger shows
  404 everywhere and never 400/422: the contract stays the reference for errors.
- User-facing texts use "tu" everywhere, and messages say what to do next.
- T097: the 8 scenarios were run through the API on a temporary database, and the user checked the screens.
**Phase 12 (gaps with the brief, T100–T108) is complete (2027-01-01)**, merged into `master`. Backend suite:
116 tests pass; front suite: 69 tests pass. The requirements added on the way are FR-041 to FR-046 in `spec.md`.
- T101, T104: `PomodoroTimerService` injects `DashboardApi`; `loadToday()` (constructor, after each saved session,
  and on each visit of the Pomodoro page) feeds `nextBreakType` and the public `today` signal.
- T102: `core/services/chime.ts` (Web Audio API, three notes), played only if `soundNotificationsEnabled`.
- T103: `startFocusOn(taskId)` does nothing unless `STANDBY`; `task-item` only emits `startPomodoro`, and `task-list`
  calls the timer, then navigates to `/pomodoro`.
- T105: `DashboardService.getWeeklyActivity(monday, sunday)` returns `WeeklyActivity`; completed tasks come from
  `StatsService.getCompletedTasksByDay`, and the seconds of the week are summed before one single `/ 60`.
- T106: side navigation in `app-shell` (top of the page under 48rem). `RouterLinkActive` must be in `imports`: without
  it the attribute is ignored with no error. Same silence for an unknown CSS variable.
- Lesson: a file changed between the tests and the commit of T105, so a red test was committed (fixed in T106). Run the
  tests right before committing, and check that nothing changed meanwhile.
- Working with the user: when they are lost, give one file at a time, with line numbers and "ICI" markers.
- T107: `PlannedTask.isPlannedOn(day, createdOn, dueDate, completedOn)` (pure, dates only) is the single rule for
  "planned on that day"; `TaskService.getPlannedTasks(day)` applies it, and `getPlannedTodayTasks()` uses it too.
  `WeeklyProgressAverage.of(List<DailyWeight>)` is the mean of the daily progress (user decision); days with a planned
  weight of 0 are skipped. `DashboardService` loops from Monday to **today**, never Sunday: an overdue task would count
  as 0% on days to come. For a past day, "finished" means completed on that day, not status `TERMINEE`.
- The page `features/summary/weekly-summary-page` (route `/weekly-summary`) has no endpoint of its own: it combines
  `/dashboard/today` (`weeklyActivity`, `weeklyAverageProgress`, averages) and `/stats/tag-breakdown?period=week`.
- `.cards`/`.card` live in `styles.scss`, shared by the dashboard and the weekly summary.
- T108: `frontend/public/branche-fleurie.svg` and `rameau.svg` were drawn by Claude at the user's request; the user wrote
  the integration. `h1::after`/`h2::after` show the sprig; `h2` is `width: fit-content` so that the sprig stays centered
  under the text. Background glows on `body`: keep the heliotrope one at 0.14 opacity or less (AA contrast).
**After phase 12 (2027-01-01)**: small fixes, cleanup and comparison with the brief are done. Backend suite: 115 tests
pass; front suite: 73 tests pass.
- Closing or reloading the page saves the running session: `PomodoroTimerService` listens to `pagehide` and calls
  `reset()`, and `PomodoroApi.create` sends the request with `keepalive: true`. Checked in Chrome. Not covered: a browser
  crash, a power cut, or a stopped backend.
- `app.config.ts` loads the French locale (`registerLocaleData(localeFr)`) and provides `LOCALE_ID: 'fr'`. Both are
  needed: with `LOCALE_ID` alone, every page using `number` or `date` breaks (NG0701), while `ng build` and `ng test` stay
  green, because `TestBed` does not read `app.config.ts`. After a change in that file, open the pages in a browser.
- Displayed decimals use `| number: '1.0-1'`.
- The spike classes are gone and `V4__drop_spike_item.sql` drops their table. Keep `V0__spike.sql`: it is already applied in
  the real database, so Flyway would refuse to start without it. `DatabaseConstraintsTest` (formerly `SpikeRepositoryTest`)
  checks the constraints of the schema; the repository tests use `target/repository-test.db`.
- The root `README.md` presents the project in French; `INSTALLATION.md` no longer advises deleting the database.
- The screens were compared with the brief: nothing mandatory for V1 is missing.
- Optional ideas done: durations (`shared/pipes/duration-pipe.ts`: `80 | duration` → `1 h 20`, `null` → empty text; every
  displayed duration uses it, without writing "min" after it), the motto on the dashboard (class `slogan`), the description
  in the task list, and the task buttons in a grid of 3 fixed columns of `11.5rem` (under the text below `64rem`).
- A label longer than "Mettre en pause la tâche" would need wider columns in `task-item.scss`.
- Packages for Windows, Linux and Mac (2027-01-01): out of the learning scope, **written by Claude at the user's request**
  (the "never write code" rule still holds for the application itself). See `packaging/README.md`. They use the Spring
  profile `desktop`, the Maven profile `desktop` and the Angular configuration `desktop`; development is unchanged.
  The user's PC blocks unsigned programs (Smart App Control): test the `.exe` on GitHub Actions, and locally only the
  `.jar` (`node packaging/smoke-test.mjs <path of the .jar>`). A new page or endpoint needs nothing in `packaging/`.
- Version 1.0.0 is published on GitHub Releases. New version: change `VERSION` in `packaging/build.mjs`, merge into `master`,
  push a `vX.Y.Z` tag (GitHub builds and tests the packages, then creates a **draft** release); the user publishes it.
- Testers on Windows and Mac are being contacted (`packaging/MESSAGES-TESTEURS.md`). Not covered by the automatic tests
  there: the opening of the browser, and the small window on Mac.
- Microsoft Store (2027-01-02, user decision, because Smart App Control blocks the unsigned `.exe`): the MSIX is built and
  tested by GitHub (`packaging/windows/store/`, artifact `Microsoft-Store`). The identity from Partner Center is
  in `identite.json`; submitted by the user on 2027-01-02, waiting for Microsoft's review. Store data is private to the package and erased on uninstall.
- A push on `dev` builds Windows and Linux only; a `v*` tag or "Run workflow" builds the four systems (GitHub often lacks
  Macs: "The job was not acquired" is not a fault of the code, re-run the failed job).
- Known limit: every "day" is computed in `Europe/Paris`, also in the packages (see `deferred-work.md`).
**Resume here**: V1 is complete. Sort the testers' feedback: packages (Claude fixes) or application (guide the user). Ask the user what bothered them or was missing while using the app, and start from there.
Otherwise, only the six optional open items of `deferred-work.md` are left.

Open points to revisit (not blockers):
- Validation ranges (`@Min`/`@Max`/`@Positive`) belong on the request DTOs, not on entities.
- SQLite's case folding covers A–Z only: `findByNameIgnoreCase("écriture")` does not find `Écriture`
  (documented by `TagRepositoryTest`). Handled for tags in `TagService` (T061); keep it in mind for
  any other case-insensitive lookup.
- SQLite stores `NUMERIC(4,2)` as a float; `BigDecimal` stays the Java type for exact calculations.
- Never edit an applied migration, even for whitespace: Flyway checksums the file text and refuses
  to start (`Migration checksum mismatch`), in tests (`target/repository-test.db`) and in the app
  (`backend/data/fragments-instants.db`). Revert the edit (`git restore`). Never delete
  `backend/data/fragments-instants.db`: it holds the user's real data. Real changes go in a new `V5__…` migration.
- FR-018 extremes-explanation text: decided 2026-12-26, option B. It is static text in the Angular
  mood page (T072), different per scale (mood 7 = good, fatigue 7 = very tired), not sent by the
  backend. The contract, T070 and T072 are updated; `TodayMoodResponse` was removed (T071).
- Brief-vs-spec gaps noticed while doing T023: side navigation (T106) and weekly synthesis (T107)
  done; the motto is on the dashboard. Palette roles from
  the brief (page 2) are now applied in `styles.scss` (see T023 above).
- `PUT /tasks/{id}` semantics: closed 2027-01-01 (T098). Full replacement: absent and `null` both
  clear the field, except `priority` (unchanged when absent). The form always sends the whole task.

If you're picking up mid-implementation, check `tasks.md` checkboxes and `git log`/`git status`
against the plan before assuming what exists.

## Architecture (per plan.md — target state)

The repository is split into four folders at its root:

- `frontend/` — the Angular app
- `backend/` — the Spring Boot module
- `packaging/` — the Linux, Windows and Mac packages (written by Claude)
- `pilotage/` — project steering: `specs/`, `.specify/` (Spec Kit), `.claude/` (skills) and this
  `CLAUDE.md`. Spec Kit scripts locate the project root by searching upward for `.specify/`, so
  `pilotage/` is the Spec Kit root.

Two independent local processes, no shared build:

- **Frontend**: Angular 22 SPA in `frontend/`. Talks to the backend over HTTP at
  `http://localhost:8080/api`.
- **Backend**: Spring Boot 4.1.1 (Java 21) in a new `backend/` Maven module, layered as
  `domain/` (pure formula classes, zero Spring dependency) → `application/` (use-case services) →
  `infrastructure/` (JPA entities/repositories + REST controllers). Persists to a local SQLite
  file (`backend/data/fragments-instants.db`) via Flyway migrations. No auth, CORS restricted to
  `http://localhost:4200`.

Key architectural rules from the constitution (`.specify/memory/constitution.md`) that constrain
every implementation decision:

- **Données brutes d'abord**: only raw rows are ever persisted (tasks, sessions, tags, mood
  entries, settings). Every statistic (progress %, tag %, focus time, weekly averages) is computed
  on read — never stored as a column or cached total.
- **Exactitude des calculs**: the 9 domain formulas (data-model.md's numbered table — `TaskWeight`,
  `DailyProgress`, `RemainingTime`, `TagPercentageBreakdown`, `WeeklyMoodFatigueAverage`,
  `PomodoroDailyCount`, `PomodorosBeforeLongBreak`, `FocusTimeTotal`) must be pure Java classes
  under `domain/`, no Spring annotations, tests written before implementation (tasks.md pairs each
  formula's test task before its implementation task).
- **Bienveillance**: no punitive/streak-loss logic, no red-as-alarm UI, kind wording even in error
  messages. All business-rule rejections use one single error shape: `422` with
  `{ "code": "REGLE_METIER_VIOLEE", "message": string }` — never a per-rule code.
- **Gestion des données manquantes**: a day with no entry is never treated as `0` in an average; a
  zero denominator (no tasks planned, no time recorded) always renders `0%`, never an error.
- **Direction artistique** (constitution 1.1.0): dark, botanical palette named after the brief —
  Héliotrope `#DF73FF`, Doré ancien `#B08D57`, Prune `#4B2142`, Vert forêt `#234236`, Ivoire
  `#F2E8D5` — plus a main background "almost black or very dark prune", Nuit `#1A053B`; as CSS
  custom properties (`frontend/src/styles.scss`), AA contrast required, no red token.

Pomodoro timing is timestamp-based on the frontend (never an incrementing counter, so it survives
OS sleep/wake); only finished/interrupted sessions are POSTed to the backend, which recomputes the
actual duration server-side from the timestamps — the client-sent duration, if any, is ignored.

## Commands

### Frontend (from `frontend/`)

```bash
npm install          # first time / after pulling dependency changes
ng serve              # dev server at http://localhost:4200
ng build               # production build to dist/
ng test                 # unit tests via Vitest (not Karma/Jasmine — this is Angular 22's default)
```

Run a single test file: `ng test -- src/app/features/tasks/task-list/task-list.spec.ts` (Vitest
CLI args pass through after `--`).

Formatting: Prettier is configured (`.prettierrc`: 100-char width, single quotes, Angular parser
for `*.html`) — run via `npx prettier --write .`.

### Backend (from `backend/`; on Windows use `./mvnw.cmd`)

```bash
./mvnw spring-boot:run       # runs at http://localhost:8080, Flyway migrates on startup
./mvnw test                    # full suite
./mvnw test -Dtest=TaskWeightTest   # single test class
```

Swagger UI: `http://localhost:8080/api/swagger-ui.html` (springdoc enabled since T098; everything is
behind the `/api` context path).

### Full-stack validation

Follow `quickstart.md` — it has one runnable scenario per user story, cross-referenced to the
exact acceptance criteria in `spec.md`.

## Working in this repo

- **New feature work**: this repo uses Spec Kit slash commands (`/speckit-specify`,
  `/speckit-clarify`, `/speckit-plan`, `/speckit-tasks`, `/speckit-analyze`) rather than ad hoc
  planning. If asked to add or change something non-trivial, prefer routing through these commands
  so spec/plan/tasks stay in sync. `/speckit-implement` is deliberately excluded — see "Comment
  travailler avec moi".
- **Implementing tasks**: `tasks.md` tasks are self-contained (exact file path, referenced FR/SC,
  and for schema/entity tasks the field constraints are quoted verbatim from `data-model.md`) —
  read the task text itself rather than re-deriving requirements from `spec.md` each time, but
  check `contracts/api-overview.md` for the exact endpoint shape before discussing a controller.
- **IDs**: entities use `Long`/`IDENTITY` auto-increment (not UUID) per `data-model.md`'s
  "Identifier strategy". **Validated by tasks.md's T001 feasibility spike** (SQLite + Flyway +
  Hibernate): `IDENTITY` ids work under the community SQLite dialect, so neither the UUID nor the
  H2 fallback is needed.
- TypeScript is strict (see `tsconfig.json`); Angular components are standalone with signals, no
  NgModules.
