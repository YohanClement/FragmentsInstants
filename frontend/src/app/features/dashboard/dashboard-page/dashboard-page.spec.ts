import { ComponentFixture, TestBed } from '@angular/core/testing';
import { DashboardPage } from './dashboard-page';
import { of } from 'rxjs';
import { signal } from '@angular/core';
import { Dashboard } from '../../../core/models/dashboard.model';
import { DashboardApi } from '../../../core/services/dashboard-api';
import { PomodoroTimerService } from '../../pomodoro/pomodoro-timer.service';

describe('DashboardPage', () => {
  const emptyDay: Dashboard = {
    todaysTasks: [],
    pomodoroDailyCount: 0,
    weightedProgress: 0,
    completedTaskTodayCount: 0,
    pomodorosRemainingBeforeLongBreak: 0,
    cumulativeFocusTimeMinutes: 0,
    nextBreakType: 'COURTE',
    weeklyMoodFatigueAverages: { mood: null, physicalFatigue: null, mentalFatigue: null },
    weeklyActivity: { pomodoroCount: 0, focusTimeMinutes: 0, completedTasksCount: 0 },
    weeklyAverageProgress: null,
  };

  const fakeDashboardApi = { getToday: vi.fn().mockReturnValue(of(emptyDay)) };
  const fakeTimer = { state: signal('STANDBY'), display: signal('25:00') };

  let component: DashboardPage;
  let fixture: ComponentFixture<DashboardPage>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [DashboardPage],
      providers: [
        { provide: DashboardApi, useValue: fakeDashboardApi },
        { provide: PomodoroTimerService, useValue: fakeTimer },
      ],
    }).compileComponents();

    fixture = TestBed.createComponent(DashboardPage);
    component = fixture.componentInstance;
    await fixture.whenStable();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });

  it('should show 0 % when nothing is planned', () => {
    const page: HTMLElement = fixture.nativeElement;
    const firstCard = page.querySelector('.card');
    expect(firstCard?.textContent).toContain('0 %');
  });

  it('should show "aucune donnée" when the week has no rating', () => {
    const page: HTMLElement = fixture.nativeElement;
    const cards = Array.from(page.querySelectorAll('.card'));
    const emptyCards = cards.filter((card) => card.textContent?.includes('aucune donnée'));
    expect(emptyCards.length).toBe(3);
  });

  it('should show the activity of the week', async () => {
    // 1. Une semaine remplie, avec trois nombres différents
    const busyDay: Dashboard = {
      ...emptyDay,
      weeklyActivity: { pomodoroCount: 6, focusTimeMinutes: 150, completedTasksCount: 3 },
    };
    fakeDashboardApi.getToday.mockReturnValueOnce(of(busyDay));

    // 2. On crée une nouvelle page, qui reçoit cette semaine
    fixture = TestBed.createComponent(DashboardPage);
    await fixture.whenStable();

    // 3. On lit les valeurs de toutes les cartes
    const page: HTMLElement = fixture.nativeElement;
    const values = Array.from(page.querySelectorAll('.card strong')).map((value) =>
      value.textContent?.trim(),
    );
    expect(values.slice(4, 7)).toEqual(['6', '150 min', '3']);
  });
});
