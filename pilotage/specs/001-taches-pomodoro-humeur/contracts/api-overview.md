# API Contract: Les Fragments d'Instants — V1

**Date**: 2026-09-28
**Data model**: [../data-model.md](../data-model.md)

The authoritative, always-current machine-readable contract is generated at runtime by
springdoc-openapi from the controller annotations (`GET /api/v3/api-docs`, browsable at
`/api/swagger-ui.html` once the backend is running — FR/tooling choice from the technical context).
This document is the human contract that implementation (`tasks.md`) targets; it must stay in
sync with the controllers as they are built.

Base path: `http://localhost:8080/api`. CORS allows `http://localhost:4200` only (local dev
Angular origin). In the packaged version, the API and the pages share one address,
`http://127.0.0.1:47615/api`, and Swagger is off. No authentication (Local-first, single user).

All list/aggregate endpoints that divide by a possibly-zero denominator return the safe default
defined in `data-model.md` (0%, or an explicit "no data" marker for mood/fatigue averages) —
**never** an HTTP error for that reason.

## Tasks

| Method | Path | Purpose |
|---|---|---|
| GET | `/tasks?filter=all\|today\|important\|completed` | List tasks per FR-006/FR-007. Each task includes estimated/real/remaining time (FR-008, FR-029). |
| POST | `/tasks` | Create a task (FR-001). Body: title (required), description, tagIds, estimatedMinutes, priority, dueDate. No `tagIds` → server assigns `Autre` (FR-035). |
| GET | `/tasks/{id}` | Fetch one task. `404 Not Found` if no task has this id (including after a `DELETE`). |
| PUT | `/tasks/{id}` | Update any attribute (FR-002), including `tagIds` (triggers the Autre auto-add/remove rule, FR-035). **Full replacement**: the client sends the whole task; an absent or `null` `description`, `estimatedMinutes` or `dueDate` is cleared, absent `tagIds` gives `Autre`. Only `priority` is left unchanged when absent (clarified 2027-01-01, T098). |
| DELETE | `/tasks/{id}` | Delete a task (FR-003); associated past sessions keep their recorded time, `taskId` becomes null (spec edge case). Returns `200 OK`. |
| POST | `/tasks/{id}/complete` | Mark terminée; sets `completedAt` (FR-004). Returns `200 OK`. |
| POST | `/tasks/{id}/reopen` | Cancel completion; clears `completedAt`, status → active, time spent unchanged (FR-032). Returns `200 OK`. |
| POST | `/tasks/{id}/pause` | Status → en pause (FR-005). Returns `200 OK`. |
| POST | `/tasks/{id}/resume` | Status → active. Returns `200 OK`. |

**Task response fields** (every endpoint that returns a task, single or in a list): `id`, `title`,
`description`, `tags` (tag objects), `priority`, `dueDate`, `status` (`ACTIVE` \| `EN_PAUSE` \|
`TERMINEE`), `completedAt` (`null` unless `TERMINEE`), `createdAt`, `updatedAt`,
`estimatedMinutes` (nullable), `realMinutes`, `remainingMinutes` (FR-008, FR-029 — computed on
read, never stored). Time field names fixed 2026-12-01 to match `tasks.md` T034 and the
T025/T027 contract tests.

## Pomodoro sessions

| Method | Path | Purpose |
|---|---|---|
| POST | `/pomodoro-sessions` | Submit one finished/interrupted session (FR-012). Request body: `mode`, `taskId` (optional), `startedAt`, `endedAt`, `completionStatus` — **no `actualDurationSeconds` field**; the server always computes and stores it as `endedAt - startedAt` (data-model.md), never trusting a client-supplied duration. `endedAt` is the **effective** end, `startedAt + running time` with pauses excluded, not the wall-clock time of the final click (spec clarification 2026-12-18). Never called while a timer is running — the front end owns the live countdown via timestamps. |
| GET | `/pomodoro-sessions?date=YYYY-MM-DD` | List a day's sessions (used by the dashboard/debugging; day = `startedAt` date, per spec decision). |

## Tags

| Method | Path | Purpose |
|---|---|---|
| GET | `/tags` | List all tags (default + custom), with `isDefault`/`isProtected` flags. |
| POST | `/tags` | Create a custom tag (FR-015). |
| PUT | `/tags/{id}` | Rename a tag; `422 REGLE_METIER_VIOLEE` if the tag is protected (FR-036, FR-040). |
| DELETE | `/tags/{id}` | Delete a custom tag; `422 REGLE_METIER_VIOLEE` if protected; reassigns orphaned tasks to `Autre` (FR-036). Returns `200 OK`. |

## Mood / fatigue

| Method | Path | Purpose |
|---|---|---|
| GET | `/mood-entries/today` | Fetch today's entry (FR-017): `200` with the entry itself (`MoodEntry`, no envelope), or `200` with an empty body when today has no entry yet (read as `null` by the front; never a 404, never 0-value scores). The extremes-explanation text (FR-018) is static UI wording held by the Angular mood page, not returned here (user decision 2026-12-26). |
| PUT | `/mood-entries/today` | Upsert today's three scores (FR-019) — create if absent, overwrite in place if present. |
| GET | `/mood-entries?from=&to=` | Range fetch for the trend charts (FR-022); days without an entry are simply absent from the response (never a 0-value entry — FR-030). |

## Dashboard

| Method | Path | Purpose |
|---|---|---|
| GET | `/dashboard/today` | Aggregate for FR-013: today's tasks, weighted progress % (FR-028), cumulative focus time (FocusTimeTotal), completed-today count, Pomodoros-completed-today count (PomodoroDailyCount), `pomodorosRemainingBeforeLongBreak` + `nextBreakType` (`COURTE`\|`LONGUE`) computed by `PomodorosBeforeLongBreak` (FR-038 — the front never derives these itself), and `weeklyMoodFatigueAverages` (mood/physical fatigue/mental fatigue, each either a number or `null` for "no data" — FR-039, `WeeklyMoodFatigueAverage`), and `weeklyActivity` (`pomodoroCount`, `focusTimeMinutes`, `completedTasksCount` for the current week, Monday to Sunday, 0 when there is none — FR-043), and `weeklyAverageProgress` (mean of the daily weighted progress from Monday to today, days with no planned weight skipped; `null` when no day counts — FR-046). The "Bilan hebdo" page (FR-045) has no endpoint of its own: it combines this response with `/stats/tag-breakdown?period=week`. Computed on read from raw sessions/tasks/mood entries — nothing here is stored. |

## Statistics / visualizations

| Method | Path | Purpose |
|---|---|---|
| GET | `/stats/tag-breakdown?period=today\|week` | Donut data (client's brief, section 7): `totalMinutes` (total focus time over the period, shown at the center) and `tags`, a list of `tagId`, `tagName`, `durationMinutes`, `percentage`. Computed session by session over the period — each eligible Focus session's duration is split across its task's current tags, or attributed entirely to `Autre` if it has no task (FR-031). Percentages always sum to 100% (rounding aside) once ≥1 minute is recorded (SC-008). |
| GET | `/stats/weekly-focus` | Monday→Sunday focus-time histogram for the current week, including 0-value days (FR-021). |
| GET | `/stats/mood-fatigue-trend?from=&to=` | Three independent series (mood, physical fatigue, mental fatigue) for the requested range (FR-022); front end handles per-series show/hide. |
| GET | `/stats/completed-tasks-by-day?from=&to=` | Count of tasks completed per day (FR-023), keyed by `completedAt` date (`Europe/Paris`): a list of `date`, `count`, one item per day of the range, including days with no completed task (`count` = 0; client's brief, section 11). |

## Settings

| Method | Path | Purpose |
|---|---|---|
| GET | `/settings` | Fetch the single settings row (`id = 1`, seeded with the defaults by migration `V3`; the application never creates it). |
| PUT | `/settings` | Update any subset of settings fields (FR-025); subsequent Pomodoros/calculations use the new values immediately (FR-026, Acceptance Scenarios of US8). |

## Error shape

Two distinct cases, not mixed (FR-040):

- **Request validation** (missing required field, malformed JSON, wrong type): standard Spring
  `400 Bad Request` with the default validation error body.
- **Business-rule rejection** (renaming/deleting the protected `Autre` tag, an out-of-range mood
  score, an invalid task/session state transition, etc.): always `422 Unprocessable Entity` with
  body `{ "code": "REGLE_METIER_VIOLEE", "message": string }` — **one single code for every
  business rule in the API**, never a different code per rule. `message` carries the
  rule-specific, bienveillant explanation (constitution I) — no blaming language.
