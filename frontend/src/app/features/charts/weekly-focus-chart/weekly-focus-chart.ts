import { Component, computed, inject, signal } from '@angular/core';
import { BaseChartDirective } from 'ng2-charts';
import { StatsApi } from '../../../core/services/stats-api';
import { WeeklyFocus } from '../../../core/models/stats.model';
import { ChartData, ChartOptions } from 'chart.js';

const DAY_LABELS = ['Lundi', 'Mardi', 'Mercredi', 'Jeudi', 'Vendredi', 'Samedi', 'Dimanche'];

@Component({
  imports: [BaseChartDirective],
  selector: 'app-weekly-focus-chart',
  styleUrl: './weekly-focus-chart.scss',
  templateUrl: './weekly-focus-chart.html',
})
export class WeeklyFocusChart {
  private readonly statsApi = inject(StatsApi);
  protected readonly days = signal<WeeklyFocus[]>([]);
  protected readonly message = signal('');

  protected readonly chartData = computed<ChartData<'bar', number[], string>>(() => ({
    labels: DAY_LABELS,
    datasets: [
      {
        label: 'Minutes de focus',
        data: this.days().map((focus) => focus.focusTimeMinutes),
        backgroundColor: '#C95FE8',
      },
    ],
  }));

  constructor() {
    this.statsApi.getWeeklyFocus().subscribe({
      next: (focus) => this.days.set(focus),
      error: () =>
        this.message.set("Les focus n'ont pas pu être chargés, tu peux recharger la page."),
    });
  }

  protected readonly chartOptions: ChartOptions<'bar'> = {
    scales: {
      y: {
        title: { display: true, text: 'Minutes' },
        ticks: { precision: 0 }, // seulement des nombres entiers
      },
    },
  };
}
