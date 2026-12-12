export interface Settings {
  focusDurationMinutes: number;
  shortBreakDurationMinutes: number;
  longBreakDurationMinutes: number;
  pomodorosBeforeLongBreak: number;
  priorityCoefficientLow: number;
  priorityCoefficientNormal: number;
  priorityCoefficientHigh: number;
  priorityCoefficientCritical: number;
  soundNotificationsEnabled: boolean;
}

export interface SettingsRequest {
  focusDurationMinutes?: number;
  shortBreakDurationMinutes?: number;
  longBreakDurationMinutes?: number;
  pomodorosBeforeLongBreak?: number;
  priorityCoefficientLow?: number;
  priorityCoefficientNormal?: number;
  priorityCoefficientHigh?: number;
  priorityCoefficientCritical?: number;
  soundNotificationsEnabled?: boolean;
}

// Valeurs par défaut côté front (attente du chargement, bouton « Revenir aux valeurs par défaut »).
// Doivent rester identiques à backend/src/main/resources/db/migration/V3__seed_default_settings.sql.
export const SETTINGS_DEFAULT: Settings = {
  focusDurationMinutes: 25,
  shortBreakDurationMinutes: 5,
  longBreakDurationMinutes: 15,
  pomodorosBeforeLongBreak: 4,
  priorityCoefficientLow: 1.0,
  priorityCoefficientNormal: 1.25,
  priorityCoefficientHigh: 1.5,
  priorityCoefficientCritical: 2.0,
  soundNotificationsEnabled: true,
};
