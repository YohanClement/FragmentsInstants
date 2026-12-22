import { TestBed } from '@angular/core/testing';
import { PomodoroApi } from './pomodoro-api';

describe('PomodoroApi', () => {
  let service: PomodoroApi;

  beforeEach(() => {
    TestBed.configureTestingModule({});
    service = TestBed.inject(PomodoroApi);
  });

  it('should be created', () => {
    expect(service).toBeTruthy();
  });
});
