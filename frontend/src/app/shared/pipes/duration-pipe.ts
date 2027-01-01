import { Pipe, PipeTransform } from '@angular/core';

@Pipe({
  name: 'duration', // le nom à écrire dans le HTML
})
export class DurationPipe implements PipeTransform {
  transform(totalMinutes: number | null): string {
    if (totalMinutes === null) return ''; // rien à afficher

    const hours = Math.floor(totalMinutes / 60);
    const minutes = totalMinutes % 60;

    if (hours === 0) return `${minutes} min`;
    if (minutes === 0) return `${hours} h`;
    return `${hours} h ${String(minutes).padStart(2, '0')}`;
  }
}
