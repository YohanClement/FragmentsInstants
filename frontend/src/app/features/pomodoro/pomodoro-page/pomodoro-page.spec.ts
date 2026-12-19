import { ComponentFixture, TestBed } from '@angular/core/testing';
import { PomodoroPage } from './pomodoro-page';
import { Mock } from 'vitest';
import { PomodoroTimerService } from '../pomodoro-timer.service';
import { signal } from '@angular/core';
import { TasksApi } from '../../../core/services/tasks-api';
import { of } from 'rxjs';

describe('PomodoroPage', () => {
  let component: PomodoroPage;
  let fixture: ComponentFixture<PomodoroPage>;
  let fauxTaskApi: { list: Mock };

  const fauxTimer = {
    state: signal('STANDBY'),
    mode: signal('FOCUS'),
    taskId: signal(null),
    display: signal('25:00'),

    loadUserSettings: vi.fn(),
    selectTask: vi.fn(),
    skip: vi.fn(),
    reset: vi.fn(),
    resume: vi.fn(),
    pause: vi.fn(),
    start: vi.fn(),
  };

  beforeEach(async () => {
    fauxTaskApi = { list: vi.fn().mockReturnValue(of([])) };

    await TestBed.configureTestingModule({
      imports: [PomodoroPage],
      providers: [
        { provide: PomodoroTimerService, useValue: fauxTimer },
        { provide: TasksApi, useValue: fauxTaskApi },
      ],
    }).compileComponents();

    fixture = TestBed.createComponent(PomodoroPage);
    component = fixture.componentInstance;
    await fixture.whenStable();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
