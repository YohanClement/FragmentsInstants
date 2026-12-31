import { ComponentFixture, TestBed } from '@angular/core/testing';
import { WeeklyFocusChart } from './weekly-focus-chart';
import { WeeklyFocus } from '../../../core/models/stats.model';
import { StatsApi } from '../../../core/services/stats-api';
import { of, throwError } from 'rxjs';

describe('WeeklyFocusChart', () => {
    const focus: WeeklyFocus[] = [
    { date: '2026-03-09', focusTimeMinutes: 0 },
    { date: '2026-03-10', focusTimeMinutes: 0 },
    { date: '2026-03-11', focusTimeMinutes: 40 },
    { date: '2026-03-12', focusTimeMinutes: 15 },
    { date: '2026-03-13', focusTimeMinutes: 0 },
    { date: '2026-03-14', focusTimeMinutes: 0 },
    { date: '2026-03-15', focusTimeMinutes: 30 },
  ];

  const fakeStatsApi = { getWeeklyFocus: vi.fn() };

  let component: WeeklyFocusChart;
  let fixture: ComponentFixture<WeeklyFocusChart>;

  beforeEach(async () => {
     fakeStatsApi.getWeeklyFocus.mockReturnValue(of(focus));

    await TestBed.configureTestingModule({
      imports: [WeeklyFocusChart],
      providers: [{ provide: StatsApi, useValue: fakeStatsApi }],
    }).compileComponents();

    fixture = TestBed.createComponent(WeeklyFocusChart);
    component = fixture.componentInstance;
    await fixture.whenStable();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });


  it('should give one bar per day, including days without figures', () => {
    const chartData = component['chartData']();
    expect(chartData.datasets[0].data).toEqual([0, 0, 40, 15, 0, 0, 30]);
  });

  it('should show a message when the loading fails', async () => {
    fakeStatsApi.getWeeklyFocus.mockReturnValue(throwError(() => new Error()));
    const failedFixture = TestBed.createComponent(WeeklyFocusChart);
    await failedFixture.whenStable();

    const page: HTMLElement = failedFixture.nativeElement;
    expect(page.textContent).toContain("n'ont pas pu être chargés");
  });
});
