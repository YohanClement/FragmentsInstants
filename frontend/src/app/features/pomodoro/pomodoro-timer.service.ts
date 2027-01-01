import { computed, DestroyRef, inject, Service, signal } from '@angular/core';
import {
  CompletionStatus,
  PomodoroSessionMode,
  PomodoroSessionRequest,
} from '../../core/models/pomodoro-session.model';
import { PomodoroApi } from '../../core/services/pomodoro-api';
import { Settings, SETTINGS_DEFAULT } from '../../core/models/settings.model';
import { SettingsApi } from '../../core/services/settings-api';
import { DashboardApi } from '../../core/services/dashboard-api';
import { Dashboard, NextBreakType } from '../../core/models/dashboard.model';
import { Chime } from '../../core/services/chime';

type PomodoroTimerState = 'RUNNING' | 'STANDBY' | 'PAUSED';

@Service()
export class PomodoroTimerService {
  private readonly pomodoroApi = inject(PomodoroApi);
  private readonly settingsApi = inject(SettingsApi);
  private readonly dashboardApi = inject(DashboardApi);
  private readonly chime = inject(Chime);

  private readonly _state = signal<PomodoroTimerState>('STANDBY');
  private readonly _mode = signal<PomodoroSessionMode>('FOCUS');
  private readonly accumulatedMs = signal(0);
  private readonly runStartedAt = signal<number | null>(null);
  private readonly sessionStartedAt = signal<number | null>(null);
  private readonly now = signal(this.clock()); // avancé par l'intervalle
  private readonly _taskId = signal<number | null>(null);
  private readonly settings = signal<Settings>(SETTINGS_DEFAULT);
  private readonly nextBreakType = signal<NextBreakType>('COURTE');
  private readonly _today = signal<Dashboard | null>(null);

  readonly state = this._state.asReadonly();
  readonly mode = this._mode.asReadonly();
  readonly taskId = this._taskId.asReadonly();
  readonly today = this._today.asReadonly();

  protected clock(): number {
    return Date.now();
  }

  /** Appelé toutes les 250 ms : avance l'horloge et détecte la fin. */
  private tick(): void {
    this.now.set(this.clock());
    if (this.remainingMs() === 0) {
      this.finishSession();
    }
  }

  readonly modeDurationMs = computed(() => {
    const p = this.settings();
    switch (this._mode()) {
      case 'FOCUS':
        return p.focusDurationMinutes * 60 * 1000;
      case 'PAUSE_COURTE':
        return p.shortBreakDurationMinutes * 60 * 1000;
      case 'PAUSE_LONGUE':
        return p.longBreakDurationMinutes * 60 * 1000;
    }
  });

  readonly nextMode = computed<PomodoroSessionMode>(() => {
    switch (this._mode()) {
      case 'FOCUS':
        return this.nextBreakType() === 'LONGUE' ? 'PAUSE_LONGUE' : 'PAUSE_COURTE';
      case 'PAUSE_COURTE':
        return 'FOCUS';
      case 'PAUSE_LONGUE':
        return 'FOCUS';
    }
  });

  // --- 3. Valeurs déduites (jamais stockées) ---
  readonly elapsedMs = computed(() => {
    const start = this.runStartedAt();
    if (this._state() === 'RUNNING' && start !== null) {
      return this.accumulatedMs() + (this.now() - start);
    }
    return this.accumulatedMs();
  });

  readonly remainingMs = computed(() => Math.max(0, this.modeDurationMs() - this.elapsedMs()));

  readonly display = computed(() => {
    const totalSeconds = Math.ceil(this.remainingMs() / 1000);
    const minutes = String(Math.floor(totalSeconds / 60)).padStart(2, '0');
    const seconds = String(totalSeconds % 60).padStart(2, '0');
    return `${minutes}:${seconds}`;
  });

  constructor() {
    this.loadToday();
    this.loadUserSettings();
    const id = setInterval(() => this.tick(), 250);
    const saveOnClose = () => this.reset();
    window.addEventListener('pagehide', saveOnClose);
    inject(DestroyRef).onDestroy(() => {
      clearInterval(id);
      window.removeEventListener('pagehide', saveOnClose);
    }); // nettoyage
  }

  selectTask(taskId: number | null): void {
    if (this._state() !== 'STANDBY') return;
    this._taskId.set(taskId);
  }

  start(): void {
    if (this._state() !== 'STANDBY') return;

    const t = this.clock();
    this.sessionStartedAt.set(t);
    this.runStartedAt.set(t);
    this._state.set('RUNNING');
    this.now.set(t);
  }

  startFocusOn(taskId: number): void {
    if (this._state() !== 'STANDBY') return; // on n'interrompt pas la session en cours
    this._mode.set('FOCUS');
    this.selectTask(taskId);
    this.start();
  }

  pause(): void {
    const started = this.runStartedAt();
    if (this._state() !== 'RUNNING' || started === null) return;

    const t = this.clock();
    this.accumulatedMs.update((total) => total + (t - started));
    this.runStartedAt.set(null);
    this._state.set('PAUSED');
  }

  resume(): void {
    if (this._state() !== 'PAUSED') return;

    const t = this.clock();
    this.runStartedAt.set(t);
    this.now.set(t);
    this._state.set('RUNNING');
  }

  reset(): void {
    if (this._state() === 'STANDBY') return;

    const t = this.clock();
    const runStartAt = this.runStartedAt();
    const durationMs =
      this._state() === 'RUNNING' && runStartAt !== null
        ? this.accumulatedMs() + (t - runStartAt)
        : this.accumulatedMs();

    this.saveSession('INTERROMPUE', durationMs);

    this.clearSession();
  }

  skip(): void {
    this.reset();
    this._mode.set(this.nextMode());
    if (this._mode() !== 'FOCUS') this.start();
  }

  private finishSession(): void {
    if (this._state() !== 'RUNNING') return;
    this.saveSession('TERMINEE', this.modeDurationMs());
    this.clearSession();
    if (this.settings().soundNotificationsEnabled) this.chime.play();
  }

  private clearSession(): void {
    this.sessionStartedAt.set(null);
    this.runStartedAt.set(null);
    this.accumulatedMs.set(0);
    this._state.set('STANDBY');
  }

  private saveSession(outcome: CompletionStatus, durationMs: number): void {
    const startedAt = this.sessionStartedAt();
    if (startedAt === null) return;

    const request: PomodoroSessionRequest = {
      mode: this._mode(),
      startedAt: new Date(startedAt).toISOString(),
      endedAt: new Date(startedAt + durationMs).toISOString(),
      completionStatus: outcome,
      taskId: this._mode() === 'FOCUS' ? this._taskId() : null,
    };

    this.pomodoroApi.create(request).subscribe({
      next: () => this.loadToday(),
      error: () => console.error("Une erreur est survenue lors de l'enregistrement de la session"),
    });
  }

  loadUserSettings(): void {
    this.settingsApi.get().subscribe({
      next: (loaded) => {
        if (this._state() !== 'STANDBY') return;
        this.settings.set(loaded);
      },
      error: () =>
        console.error(
          "Tes réglages n'ont pas pu être chargés, les valeurs par défaut sont employées.",
        ),
    });
  }

  loadToday(): void {
    this.dashboardApi.getToday().subscribe({
      next: (dashboard) => {
        this._today.set(dashboard);
        this.nextBreakType.set(dashboard.nextBreakType);
      },
      error: () => console.error("Le type de la prochaine pause n'a pas pu être chargé."),
    });
  }
}
