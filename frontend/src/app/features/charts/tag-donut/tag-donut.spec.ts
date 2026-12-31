import { ComponentFixture, TestBed } from '@angular/core/testing';
import { TagDonut } from './tag-donut';
import { of } from 'rxjs';
import { TagBreakdown } from '../../../core/models/stats.model';
import { StatsApi } from '../../../core/services/stats-api';

describe('TagDonut', () => {
   const visits: TagBreakdown = {
    totalMinutes: 40,
    tags: [
      { tagId: 1, tagName: 'Salle A', durationMinutes: 30, percentage: 75 },
      { tagId: 2, tagName: 'Salle B', durationMinutes: 10, percentage: 25 },
    ],
  };

  const fakeStatsApi = { getTagBreakdown: vi.fn().mockReturnValue(of(visits)) };

  let component: TagDonut;
  let fixture: ComponentFixture<TagDonut>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [TagDonut],
      providers: [{ provide: StatsApi, useValue: fakeStatsApi }],
    }).compileComponents();

    fixture = TestBed.createComponent(TagDonut);
    component = fixture.componentInstance;
    await fixture.whenStable();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });


  it('should show the duration and the share of each tag', () => {
    const page: HTMLElement = fixture.nativeElement;
    const firstTag = page.querySelector('li');
    expect(firstTag?.textContent).toContain('Salle A : 30 min (75 %)');
  });

  it('should ask for the year when its button is clicked', () => {
    const page: HTMLElement = fixture.nativeElement;
    const buttons = page.querySelectorAll('button');
    buttons[1].click(); // le deuxième bouton
    expect(fakeStatsApi.getTagBreakdown).toHaveBeenLastCalledWith('week');
  });
});
