import { TestBed } from '@angular/core/testing';
import { PomodoroTimerService } from './pomodoro-timer.service';
import { Mock } from 'vitest';
import { SETTINGS_DEFAULT } from '../../core/models/settings.model';
import { PomodoroApi } from '../../core/services/pomodoro-api';
import { of } from 'rxjs';
import { SettingsApi } from '../../core/services/settings-api';
import { PomodoroSessionRequest } from '../../core/models/pomodoro-session.model';

describe('PomodoroTimerService', () => {
  let service: PomodoroTimerService;
  let fauxPomodoroApi: { create: Mock };
  let fauxSettingsApi: { get: Mock };

  beforeEach(() => {
    vi.useFakeTimers();
    vi.setSystemTime(new Date('2026-12-19T09:00:00Z'));

    fauxPomodoroApi = { create: vi.fn().mockReturnValue(of({})) };
    fauxSettingsApi = { get: vi.fn().mockReturnValue(of(SETTINGS_DEFAULT)) };

    TestBed.configureTestingModule({
      providers: [
        { provide: PomodoroApi, useValue: fauxPomodoroApi },
        { provide: SettingsApi, useValue: fauxSettingsApi },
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
});
