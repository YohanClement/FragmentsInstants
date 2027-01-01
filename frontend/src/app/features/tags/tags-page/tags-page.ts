import { Component, inject, signal } from '@angular/core';
import { TagsApi } from '../../../core/services/tags-api';
import { Tag } from '../../../core/models/tag.model';
import { form, FormField, required } from '@angular/forms/signals';

@Component({
  imports: [FormField],
  selector: 'app-tags-page',
  styleUrl: './tags-page.scss',
  templateUrl: './tags-page.html',
})
export class TagsPage {
  private readonly tagsApi = inject(TagsApi);
  protected readonly tags = signal<Tag[]>([]);
  protected readonly message = signal('');
  private readonly model = signal({ name: '' });

  protected readonly idToUpdate = signal<number | null>(null);
  protected readonly newTagName = signal('');

  protected readonly form = form(this.model, (field) => {
    required(field.name, { message: 'Nomme cette étiquette' });
  });

  constructor() {
    this.load();
  }

  private load(): void {
    this.tagsApi.list().subscribe({
      next: (tags) => this.tags.set(tags),
      error: () =>
        this.message.set("Les étiquettes n'ont pas pu être chargées, tu peux recharger la page."),
    });
  }

  protected creer(event: Event): void {
    event.preventDefault(); // évite le rechargement de la page
    if (this.form().invalid()) {
      this.form.name().markAsTouched(); // fait apparaître le message
      return;
    }
    this.tagsApi.create(this.model()).subscribe({
      next: () => {
        this.form().reset(); // efface l'état « touché »
        this.model.set({ name: '' }); // vide le champ
        this.message.set('Étiquette ajoutée.');
        this.load(); // rafraîchit la liste
      },
      error: (erreur) =>
        this.message.set(erreur.error?.message ?? "L'étiquette n'a pas pu être ajoutée."),
    });
  }

  protected update(tag: Tag): void {
    this.idToUpdate.set(tag.id);
    this.newTagName.set(tag.name);
  }

  protected cancel(): void {
    this.idToUpdate.set(null);
  }

  protected save(id: number): void {
    this.tagsApi.update(id, { name: this.newTagName() }).subscribe({
      next: () => {
        this.idToUpdate.set(null);
        this.message.set('Étiquette modifiée.');
        this.load();
      },
      error: (erreur) =>
        this.message.set(erreur.error?.message ?? "L'étiquette n'a pas pu être renommée."),
    });
  }

  protected delete(tag: Tag): void {
    // Demande de confirmation : le navigateur renvoie true ou false
    if (!confirm(`Supprimer l'étiquette « ${tag.name} » ?`)) {
      return;
    }
    this.tagsApi.delete(tag.id).subscribe({
      next: () => {
        this.message.set('Étiquette supprimée.');
        this.load();
      },
      error: (erreur) =>
        this.message.set(erreur.error?.message ?? "L'étiquette n'a pas pu être supprimée."),
    });
  }
}
