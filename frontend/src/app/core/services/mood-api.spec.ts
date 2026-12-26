import { TestBed } from '@angular/core/testing';
import { MoodApi } from './mood-api';

describe('MoodApi', () => {
  let service: MoodApi;

  beforeEach(() => {
    TestBed.configureTestingModule({});
    service = TestBed.inject(MoodApi);
  });

  it('should be created', () => {
    expect(service).toBeTruthy();
  });
});
