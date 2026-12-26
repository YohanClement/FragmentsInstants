import { Component, inject, signal } from '@angular/core';
import { form, FormField, max, min } from '@angular/forms/signals';
import { MoodEntryRequest } from '../../../core/models/mood-entry.model';
import { MoodApi } from '../../../core/services/mood-api';
import { HttpErrorResponse } from '@angular/common/http';

@Component({
  imports: [FormField],
  selector: 'app-mood-entry-page',
  styleUrl: './mood-entry-page.scss',
  templateUrl: './mood-entry-page.html',
})
export class MoodEntryPage {
  private readonly moodApi = inject(MoodApi);
  protected readonly message = signal('');
  protected readonly mood = signal<MoodEntryRequest>({
    moodScore: 4,
    physicalFatigueScore: 4,
    mentalFatigueScore: 4,
  });

  protected readonly moodForm = form(this.mood, (path) => {
    min(path.moodScore, 1);
    max(path.moodScore, 7);

    min(path.physicalFatigueScore, 1);
    max(path.physicalFatigueScore, 7);

    min(path.mentalFatigueScore, 1);
    max(path.mentalFatigueScore, 7);
  });

  constructor() {
    this.moodApi.getToday().subscribe({
      next: (saved) => {
        if (saved !== null) {
          this.mood.set({
            moodScore: saved.moodScore,
            physicalFatigueScore: saved.physicalFatigueScore,
            mentalFatigueScore: saved.mentalFatigueScore,
          });
        }
      },
      error: () =>
        this.message.set("Ton état du jour n'a pas pu être chargé, tu peux recharger la page."),
    });
  }

  protected saveMoodEntry(event: Event): void {
    event.preventDefault(); // évite le rechargement de la page
    if (this.moodForm().invalid()) {
      this.moodForm().markAsTouched(); // fait apparaître les messages
      this.message.set('Il manque encore une note.');
      return;
    }
    this.moodApi.putToday(this.mood()).subscribe({
      next: () => this.message.set('Ton humeur est bien enregistrée.'),
      error: (err: HttpErrorResponse) =>
        this.message.set(
          err.error?.message ?? "L'enregistrement n'a pas abouti, tu peux réessayer.",
        ),
    });
  }
}
