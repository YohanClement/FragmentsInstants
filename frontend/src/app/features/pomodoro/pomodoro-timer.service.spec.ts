import { TestBed } from '@angular/core/testing';
import { PomodoroTimerService } from './pomodoro-timer.service';
import { Mock } from 'vitest';
import { SETTINGS_DEFAULT } from '../../core/models/settings.model';
import { PomodoroApi } from '../../core/services/pomodoro-api';
import { of } from 'rxjs';
import { SettingsApi } from '../../core/services/settings-api';
import { PomodoroSessionRequest } from '../../core/models/pomodoro-session.model';
import { DashboardApi } from '../../core/services/dashboard-api';
import { Chime } from '../../core/services/chime';

describe('PomodoroTimerService', () => {
  let service: PomodoroTimerService;
  let fauxPomodoroApi: { create: Mock };
  let fauxSettingsApi: { get: Mock };
  let fauxDashboardApi: { getToday: Mock };
  let fauxChime: { play: Mock };

  beforeEach(() => {
    vi.useFakeTimers();
    vi.setSystemTime(new Date('2026-12-19T09:00:00Z'));

    fauxPomodoroApi = { create: vi.fn().mockReturnValue(of({})) };
    fauxSettingsApi = { get: vi.fn().mockReturnValue(of(SETTINGS_DEFAULT)) };
    fauxDashboardApi = { getToday: vi.fn().mockReturnValue(of({ nextBreakType: 'COURTE' })) };
    fauxChime = { play: vi.fn() };

    TestBed.configureTestingModule({
      providers: [
        { provide: PomodoroApi, useValue: fauxPomodoroApi },
        { provide: SettingsApi, useValue: fauxSettingsApi },
        { provide: DashboardApi, useValue: fauxDashboardApi },
        { provide: Chime, useValue: fauxChime },
      ],
    });
    service = TestBed.inject(PomodoroTimerService);
  });

  afterEach(() => {
    vi.useRealTimers();
  });

  it('should be created', () => {
    expect(service).toBeTruthy();
  });

  it('should be on stand by state and have a duration of 25:00', () => {
    expect(service.state()).toBe('STANDBY');
    expect(service.modeDurationMs()).toBe(1_500_000);
    expect(service.display()).toBe('25:00');
  });

  it('pause then resume keep elapsed time', () => {
    const minute = 60 * 1000;
    expect(service.elapsedMs()).toBe(0);

    service.start();
    vi.advanceTimersByTime(5 * minute);

    service.pause();
    expect(service.elapsedMs()).toBe(5 * minute);

    vi.advanceTimersByTime(3 * minute);
    expect(service.elapsedMs()).toBe(5 * minute);

    service.resume();
    vi.advanceTimersByTime(2 * minute);
    expect(service.elapsedMs()).toBe(7 * minute);
  });

  it('saving pomodoro ignores pauses time', () => {
    const minute = 60 * 1000;
    service.start();
    vi.advanceTimersByTime(6 * minute);
    service.pause();
    vi.advanceTimersByTime(3 * minute);
    service.resume();
    vi.advanceTimersByTime(4 * minute);
    service.reset();

    expect(fauxPomodoroApi.create).toHaveBeenCalledTimes(1);
    const request: PomodoroSessionRequest = fauxPomodoroApi.create.mock.calls[0][0];
    expect(request.completionStatus).toBe('INTERROMPUE');
    expect(request.startedAt).toBe('2026-12-19T09:00:00.000Z');
    expect(request.endedAt).toBe('2026-12-19T09:10:00.000Z');
    expect(request.mode).toBe('FOCUS');
  });

  it('system sleep is counted on wake-up', () => {
    const minute = 60 * 1000;
    service.start();
    vi.advanceTimersByTime(5 * minute);
    vi.setSystemTime(new Date('2026-12-19T09:20:00.000Z'));
    vi.advanceTimersByTime(250);
    expect(service.elapsedMs()).toBe(20 * minute + 250);
  });

  it('system sleep is longer than focus time limit', () => {
    const minute = 60 * 1000;
    service.start();
    vi.advanceTimersByTime(5 * minute);
    vi.setSystemTime(new Date('2026-12-19T09:40:00.000Z'));
    vi.advanceTimersByTime(250);

    expect(service.state()).toBe('STANDBY');

    expect(fauxPomodoroApi.create).toHaveBeenCalledTimes(1);
    const request: PomodoroSessionRequest = fauxPomodoroApi.create.mock.calls[0][0];
    expect(request.completionStatus).toBe('TERMINEE');
    expect(request.startedAt).toBe('2026-12-19T09:00:00.000Z');
    expect(request.endedAt).toBe('2026-12-19T09:25:00.000Z');
    expect(request.mode).toBe('FOCUS');

    vi.advanceTimersByTime(1 * minute);
    expect(fauxPomodoroApi.create).toHaveBeenCalledTimes(1);
  });

  it('should switch to a short break when the server says so', () => {
    service.start();
    vi.advanceTimersByTime(25 * 60 * 1000);
    service.skip();

    expect(service.mode()).toBe('PAUSE_COURTE');
  });

  it('should switch to a long break once the server says so', () => {
    service.start();
    fauxDashboardApi.getToday.mockReturnValue(of({ nextBreakType: 'LONGUE' }));
    vi.advanceTimersByTime(25 * 60 * 1000);
    service.skip();

    expect(service.mode()).toBe('PAUSE_LONGUE');
  });

  it('should ring when the baking reaches its end', () => {
    service.start();
    vi.advanceTimersByTime(25 * 60 * 1000);

    expect(fauxChime.play).toHaveBeenCalledTimes(1);
  });

  it('should stay silent when the session is interrupted', () => {
    service.start();
    vi.advanceTimersByTime(3 * 60 * 1000);
    service.reset();

    expect(fauxChime.play).not.toHaveBeenCalled();
  });

  it('should stay silent when the sound is turned off', () => {
    fauxSettingsApi.get.mockReturnValue(
      of({ ...SETTINGS_DEFAULT, soundNotificationsEnabled: false }),
    );
    service.loadUserSettings();

    service.start();
    vi.advanceTimersByTime(25 * 60 * 1000);

    expect(fauxChime.play).not.toHaveBeenCalled();
  });

  it('should start a focus on the task even if the timer was on a break', () => {
    service.skip();
    service.reset();
    expect(service.mode()).toBe('PAUSE_COURTE');

    service.startFocusOn(7);

    expect(service.mode()).toBe('FOCUS');
    expect(service.taskId()).toBe(7);
    expect(service.state()).toBe('RUNNING');
    window.dispatchEvent(new Event('pagehide'));
  });

  it('should save the session when the page is closed', () => {
    service.start();
    vi.advanceTimersByTime(10 * 60 * 1000); // dix minutes d'écoute
    window.dispatchEvent(new Event('pagehide')); // « la page se ferme »

    expect(fauxPomodoroApi.create).toHaveBeenCalledTimes(1);
    const request: PomodoroSessionRequest = fauxPomodoroApi.create.mock.calls[0][0];
    expect(request.completionStatus).toBe('INTERROMPUE');
    expect(request.endedAt).toBe('2026-12-19T09:10:00.000Z');
  });

  it('should save nothing on close when no session is running', () => {
    window.dispatchEvent(new Event('pagehide'));
    expect(fauxPomodoroApi.create).not.toHaveBeenCalled();
  });
});
