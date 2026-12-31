import { ComponentFixture, TestBed } from '@angular/core/testing';
import { CompletedTasksChart } from './completed-tasks-chart';
import { DailyCompletedTask } from '../../../core/models/stats.model';
import { of } from 'rxjs';
import { StatsApi } from '../../../core/services/stats-api';

describe('CompletedTasksChart', () => {
  const tasks: DailyCompletedTask[] = [
    { date: '2026-03-09', count: 1 },
    { date: '2026-03-10', count: 0 },
    { date: '2026-03-11', count: 4 },
    { date: '2026-03-12', count: 5 },
    { date: '2026-03-13', count: 0 },
    { date: '2026-03-14', count: 0 },
    { date: '2026-03-15', count: 3 },
  ];

  const fakeStatsApi = { getCompletedTasksByDay: vi.fn() };

  let component: CompletedTasksChart;
  let fixture: ComponentFixture<CompletedTasksChart>;

  beforeEach(async () => {
    fakeStatsApi.getCompletedTasksByDay.mockReturnValue(of(tasks));
    vi.useFakeTimers({ toFake: ['Date'] });
    vi.setSystemTime(new Date(2026, 11, 13, 12));

    await TestBed.configureTestingModule({
      imports: [CompletedTasksChart],
      providers: [{ provide: StatsApi, useValue: fakeStatsApi }],
    }).compileComponents();

    fixture = TestBed.createComponent(CompletedTasksChart);
    component = fixture.componentInstance;
    await fixture.whenStable();
  });

  afterEach(() => {
    vi.useRealTimers();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });

  it('should ask for the whole week', () => {
    expect(fakeStatsApi.getCompletedTasksByDay).toHaveBeenLastCalledWith(
      '2026-12-07',
      '2026-12-13',
    );
  });

  it('should give one bar per day, including days without figures', () => {
    const chartData = component['chartData']();
    expect(chartData.datasets[0].data).toEqual([1, 0, 4, 5, 0, 0, 3]);
  });
});
