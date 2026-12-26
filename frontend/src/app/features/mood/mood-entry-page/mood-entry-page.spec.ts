import { ComponentFixture, TestBed } from '@angular/core/testing';
import { MoodEntryPage } from './mood-entry-page';
import { Mock } from 'vitest';
import { of } from 'rxjs';
import { MoodApi } from '../../../core/services/mood-api';

describe('MoodEntryPage', () => {
  let fakeApi: { getToday: Mock; putToday: Mock };
  let component: MoodEntryPage;
  let fixture: ComponentFixture<MoodEntryPage>;

  beforeEach(async () => {
    const saved = {
      id: 1,
      date: '2026-01-10',
      moodScore: 5,
      physicalFatigueScore: 3,
      mentalFatigueScore: 7,
      updatedAt: '2026-01-10T09:00:00Z',
    };
    fakeApi = {
      getToday: vi.fn().mockReturnValue(of(saved)),
      putToday: vi.fn().mockReturnValue(of(saved)),
    };

    await TestBed.configureTestingModule({
      imports: [MoodEntryPage],
      providers: [{ provide: MoodApi, useValue: fakeApi }],
    }).compileComponents();

    fixture = TestBed.createComponent(MoodEntryPage);
    component = fixture.componentInstance;
    await fixture.whenStable();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });

  it('should show the saved score', () => {
    const sliderMood: HTMLInputElement = fixture.nativeElement.querySelector('#moodScore');
    expect(sliderMood.value).toBe('5');
    const sliderPhysical: HTMLInputElement =
      fixture.nativeElement.querySelector('#physicalFatigueScore');
    expect(sliderPhysical.value).toBe('3');
    const sliderMental: HTMLInputElement =
      fixture.nativeElement.querySelector('#mentalFatigueScore');
    expect(sliderMental.value).toBe('7');
  });

  it('should send only the score', () => {
    const form: HTMLFormElement = fixture.nativeElement.querySelector('form');
    form.dispatchEvent(new Event('submit'));
    expect(fakeApi.putToday).toHaveBeenCalledWith({
      moodScore: 5,
      physicalFatigueScore: 3,
      mentalFatigueScore: 7,
    });
  });
});
