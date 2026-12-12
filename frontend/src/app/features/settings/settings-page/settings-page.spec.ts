import { ComponentFixture, TestBed } from '@angular/core/testing';
import { SettingsPage } from './settings-page';
import { Mock } from 'vitest';
import { provideRouter } from '@angular/router';
import { SettingsApi } from '../../../core/services/settings-api';
import { of } from 'rxjs';
import { SETTINGS_DEFAULT } from '../../../core/models/settings.model';

describe('SettingsPage', () => {
  let fauxSettingsApi: { get: Mock };
  let component: SettingsPage;
  let fixture: ComponentFixture<SettingsPage>;

  beforeEach(async () => {
    fauxSettingsApi = { get: vi.fn().mockReturnValue(of(SETTINGS_DEFAULT)) };
    await TestBed.configureTestingModule({
      imports: [SettingsPage],
      providers: [provideRouter([]), { provide: SettingsApi, useValue: fauxSettingsApi }],
    }).compileComponents();

    fixture = TestBed.createComponent(SettingsPage);
    component = fixture.componentInstance;
    await fixture.whenStable();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });

  it('charge les préférences au démarrage', () => {
    expect(fauxSettingsApi.get).toHaveBeenCalled();
  });
});
