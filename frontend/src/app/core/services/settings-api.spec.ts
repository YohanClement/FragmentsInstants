import { TestBed } from '@angular/core/testing';
import { SettingsApi } from './settings-api';

describe('SettingsApi', () => {
  let service: SettingsApi;

  beforeEach(() => {
    TestBed.configureTestingModule({});
    service = TestBed.inject(SettingsApi);
  });

  it('should be created', () => {
    expect(service).toBeTruthy();
  });
});
