import { Service } from '@angular/core';

@Service()
export class Chime {
  private context: AudioContext | null = null;

  play(): void {
    this.context ??= new AudioContext(); // créé au premier appel, puis réutilisé
    const start = this.context.currentTime;

    this.playNote(this.context, 523, start);
    this.playNote(this.context, 659, start + 0.25);
    this.playNote(this.context, 784, start + 0.5);
  }

  private playNote(context: AudioContext, frequency: number, start: number): void {
    const oscillator = context.createOscillator();
    const gain = context.createGain();

    oscillator.type = 'sine';
    oscillator.frequency.value = frequency; // la hauteur de la note, en hertz

    gain.gain.setValueAtTime(0.2, start); // le volume de départ, entre 0 et 1
    gain.gain.exponentialRampToValueAtTime(0.001, start + 1.2); // puis il s'éteint doucement

    oscillator.connect(gain);
    gain.connect(context.destination);

    oscillator.start(start);
    oscillator.stop(start + 1.2);
  }
}
