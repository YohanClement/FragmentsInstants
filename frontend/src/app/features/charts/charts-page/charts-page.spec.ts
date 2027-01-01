import { ComponentFixture, TestBed } from '@angular/core/testing';
import { ChartsPage } from './charts-page';
import { of } from 'rxjs';
import { StatsApi } from '../../../core/services/stats-api';

describe('ChartsPage', () => {
  const fakeStatsApi = {
    getTagBreakdown: vi.fn().mockReturnValue(of({ totalMinutes: 0, tags: [] })),
    getWeeklyFocus: vi.fn().mockReturnValue(of([])),
    getCompletedTasksByDay: vi.fn().mockReturnValue(of([])),
     getMoodFatigueTrend: vi.fn().mockReturnValue(of({
      mood: [], physicalFatigue: [], mentalFatigue: []
     }))
  };

  let component: ChartsPage;
  let fixture: ComponentFixture<ChartsPage>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [ChartsPage],
      providers: [{ provide: StatsApi, useValue: fakeStatsApi }],
    }).compileComponents();

    fixture = TestBed.createComponent(ChartsPage);
    component = fixture.componentInstance;
    await fixture.whenStable();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });

  it('should show every chart', () => {
    const page: HTMLElement = fixture.nativeElement;
    const titles = Array.from(page.querySelectorAll('h2')).map((title) => title.textContent);
    expect(titles).toEqual(['Temps par étiquette', 'Focus de la semaine', 'Humeur et fatigue', 'Tâches terminées']);
  });
});
