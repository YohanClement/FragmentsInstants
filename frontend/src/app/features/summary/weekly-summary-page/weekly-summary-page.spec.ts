import { ComponentFixture, TestBed } from '@angular/core/testing';
import { WeeklySummaryPage } from './weekly-summary-page';
import { Dashboard } from '../../../core/models/dashboard.model';
import { TagBreakdown } from '../../../core/models/stats.model';
import { DashboardApi } from '../../../core/services/dashboard-api';
import { of } from 'rxjs';
import { StatsApi } from '../../../core/services/stats-api';

describe('WeeklySummaryPage', () => {
  const week: Partial<Dashboard> = {
    weeklyActivity: { pomodoroCount: 6, focusTimeMinutes: 150, completedTasksCount: 3 },
    weeklyAverageProgress: 62.5,
    weeklyMoodFatigueAverages: { mood: 5, physicalFatigue: 3, mentalFatigue: null },
  };
  const tagsShare: TagBreakdown = {
    totalMinutes: 150,
    tags: [{ tagId: 1, tagName: 'Écriture', durationMinutes: 150, percentage: 100 }],
  };

  const fakeDashboardApi = { getToday: vi.fn().mockReturnValue(of(week)) };
  const fakeStatsApi = { getTagBreakdown: vi.fn().mockReturnValue(of(tagsShare)) };
  let component: WeeklySummaryPage;
  let fixture: ComponentFixture<WeeklySummaryPage>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [WeeklySummaryPage],
      providers: [
        { provide: DashboardApi, useValue: fakeDashboardApi },
        { provide: StatsApi, useValue: fakeStatsApi },
      ],
    }).compileComponents();

    fixture = TestBed.createComponent(WeeklySummaryPage);
    component = fixture.componentInstance;
    await fixture.whenStable();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });

  it('should show the figures of the week', () => {
    const page: HTMLElement = fixture.nativeElement;
    const values = Array.from(page.querySelectorAll('.card strong')).map((value) =>
      value.textContent?.trim(),
    );
    expect(values).toEqual(['6', '150 min', '3', '62.5 %', '5 / 7', '3 / 7', 'aucune donnée']);
  });

  it('should list the time per tag of the week', () => {
    const page: HTMLElement = fixture.nativeElement;
    expect(fakeStatsApi.getTagBreakdown).toHaveBeenCalledWith('week');
    expect(page.querySelector('li')?.textContent).toContain('Écriture : 150 min (100 %)');
  });
});
