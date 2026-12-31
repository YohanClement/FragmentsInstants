import { ComponentFixture, TestBed } from '@angular/core/testing';
import { MoodFatigueTrendChart } from './mood-fatigue-trend-chart';
import { MoodFatigueTrend } from '../../../core/models/stats.model';
import { of } from 'rxjs';
import { StatsApi } from '../../../core/services/stats-api';

describe('MoodFatigueTrendChart', () => {
  const trend: MoodFatigueTrend = {
    mood: [
      { date: '2026-12-11', value: 7 },
      { date: '2026-12-13', value: 1 },
    ],
    physicalFatigue: [
      { date: '2026-12-11', value: 2 },
      { date: '2026-12-12', value: 4 },
      { date: '2026-12-13', value: 1 },
    ],
    mentalFatigue: [
      { date: '2026-12-12', value: 5 },
      { date: '2026-12-13', value: 6 },
    ],
  };

  const fakeStatsApi = { getMoodFatigueTrend: vi.fn().mockReturnValue(of(trend)) };

  let component: MoodFatigueTrendChart;
  let fixture: ComponentFixture<MoodFatigueTrendChart>;

  beforeEach(async () => {
    vi.useFakeTimers({ toFake: ['Date'] });
    vi.setSystemTime(new Date(2026, 11, 13, 12));

    await TestBed.configureTestingModule({
      imports: [MoodFatigueTrendChart],
      providers: [{ provide: StatsApi, useValue: fakeStatsApi }],
    }).compileComponents();

    fixture = TestBed.createComponent(MoodFatigueTrendChart);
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
    expect(fakeStatsApi.getMoodFatigueTrend).toHaveBeenLastCalledWith('2026-12-07', '2026-12-13');
  });

  it('should leave a hole for a day without reading, never 0', () => {
    const datasets = component['chartData']().datasets;
    expect(datasets[0].data).toEqual([null, null, null, null, 7, null, 1]);
    expect(datasets[1].data).toEqual([null, null, null, null, 2, 4, 1]);
    expect(datasets[2].data).toEqual([null, null, null, null, null, 5, 6]);
  });
});
