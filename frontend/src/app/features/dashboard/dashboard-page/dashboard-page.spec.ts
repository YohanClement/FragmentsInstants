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

  it('should show 0 % when nothing is borrowed', () => {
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
});
