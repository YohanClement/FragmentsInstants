import { TestBed } from '@angular/core/testing';
import { Chime } from './chime';

describe('Chime', () => {
  let service: Chime;

  beforeEach(() => {
    TestBed.configureTestingModule({});
    service = TestBed.inject(Chime);
  });

  it('should be created', () => {
    expect(service).toBeTruthy();
  });
});
