import { Component, inject, signal } from '@angular/core';
import { SettingsApi } from '../../../core/services/settings-api';
import { Settings, SETTINGS_DEFAULT } from '../../../core/models/settings.model';
import { form, FormField, required, min } from '@angular/forms/signals';
import { HttpErrorResponse } from '@angular/common/http';

@Component({
  imports: [FormField],
  selector: 'app-settings-page',
  styleUrl: './settings-page.scss',
  templateUrl: './settings-page.html',
})
export class SettingsPage {
  private readonly settingsApi = inject(SettingsApi);
  protected readonly settings = signal<Settings>(SETTINGS_DEFAULT);
  protected readonly message = signal('');
  protected readonly settingsForm = form(this.settings, (path) => {
    required(path.focusDurationMinutes, { message: 'Indiquez une durée en minutes' });
    min(path.focusDurationMinutes, 1, {
      message: "La durée doit être d'au moins 1 minute",
    });

    required(path.shortBreakDurationMinutes, { message: 'Indiquez une durée en minutes' });
    min(path.shortBreakDurationMinutes, 1, {
      message: "La durée doit être d'au moins 1 minute",
    });

    required(path.longBreakDurationMinutes, { message: 'Indiquez une durée en minutes' });
    min(path.longBreakDurationMinutes, 1, {
      message: "La durée doit être d'au moins 1 minute",
    });

    required(path.pomodorosBeforeLongBreak, { message: 'Indiquez une valeur' });
    min(path.pomodorosBeforeLongBreak, 1, {
      message: "La valeur doit être d'au moins 1",
    });

    required(path.priorityCoefficientLow, { message: 'Indiquez un coefficient de priorité' });
    min(path.priorityCoefficientLow, 0.05, {
      message: "Le coefficient doit être d'au moins 0.05",
    });

    required(path.priorityCoefficientNormal, { message: 'Indiquez un coefficient de priorité' });
    min(path.priorityCoefficientNormal, 0.05, {
      message: "Le coefficient doit être d'au moins 0.05",
    });

    required(path.priorityCoefficientHigh, { message: 'Indiquez un coefficient de priorité' });
    min(path.priorityCoefficientHigh, 0.05, {
      message: "Le coefficient doit être d'au moins 0.05",
    });

    required(path.priorityCoefficientCritical, { message: 'Indiquez un coefficient de priorité' });
    min(path.priorityCoefficientCritical, 0.05, {
      message: "Le coefficient doit être d'au moins 0.05",
    });
  });

  constructor() {
    this.settingsApi.get().subscribe({
      next: (fromServerSettings) => this.settings.set(fromServerSettings),
      error: () =>
        this.message.set(
          "Les paramètres n'ont pas pu être chargés, vous pouvez recharger la page.",
        ),
    });
  }

  protected saveSettings(event: Event): void {
    event.preventDefault();
    if (this.settingsForm().invalid()) {
      this.message.set('Certains réglages sont à revoir.');
      return;
    }
    this.settingsApi.update(this.settings()).subscribe({
      next: (saved) => {
        this.settings.set(saved);
        this.message.set('Paramétrages enregistrés.');
      },
      error: (err: HttpErrorResponse) =>
        this.message.set(
          err.error?.message ?? "L'enregistrement n'a pas abouti, vous pouvez réessayer.",
        ),
    });
  }

  protected resetToDefaults(): void {
    this.settings.set(SETTINGS_DEFAULT);
    this.message.set('Valeurs par défaut rétablies. Enregistrez pour les conserver.');
  }
}
