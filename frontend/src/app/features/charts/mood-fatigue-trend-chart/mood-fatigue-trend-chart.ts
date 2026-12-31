import { Component, computed, inject, signal } from '@angular/core';
import { ChartData, ChartOptions } from 'chart.js';
import { StatsApi } from '../../../core/services/stats-api';
import { weekDays } from '../../../core/utils/week-days';
import { Measure, MoodFatigueTrend } from '../../../core/models/stats.model';
import { BaseChartDirective } from 'ng2-charts';
const DAY_LABELS = ['Lundi', 'Mardi', 'Mercredi', 'Jeudi', 'Vendredi', 'Samedi', 'Dimanche'];

@Component({
  imports: [BaseChartDirective],
  selector: 'app-mood-fatigue-trend-chart',
  styleUrl: './mood-fatigue-trend-chart.scss',
  templateUrl: './mood-fatigue-trend-chart.html',
})
export class MoodFatigueTrendChart {
  private readonly statsApi = inject(StatsApi);
  private readonly week = weekDays(new Date());
  protected readonly trend = signal<MoodFatigueTrend | null>(null);
  protected readonly message = signal('');

  protected readonly chartData = computed<ChartData<'line', (number | null)[], string>>(() => ({
    labels: DAY_LABELS,
    datasets: [
      {
        label: 'Humeur',
        data: this.valuesByDay(this.trend()?.mood ?? []),
        borderColor: '#C95FE8',
        backgroundColor: '#C95FE8',
      },
      {
        label: 'Fatigue physique',
        data: this.valuesByDay(this.trend()?.physicalFatigue ?? []),
        borderColor: '#C98500',
        backgroundColor: '#C98500',
      },
      {
        label: 'Fatigue mentale',
        data: this.valuesByDay(this.trend()?.mentalFatigue ?? []),
        borderColor: '#1FA3A3',
        backgroundColor: '#1FA3A3',
      },
    ],
  }));

  protected readonly chartOptions: ChartOptions<'line'> = {
    scales: { y: { min: 1, max: 7, title: { display: true, text: 'Note' } } },
  };

  constructor() {
    this.statsApi.getMoodFatigueTrend(this.week[0], this.week[6]).subscribe({
      next: (trend) => this.trend.set(trend),
      error: () =>
        this.message.set(
          "L'humeur et la fatigue n'ont pas pu être chargées, tu peux recharger la page.",
        ),
    });
  }

  private valuesByDay(measures: Measure[]): (number | null)[] {
    return this.week.map((day) => measures.find((measure) => measure.date === day)?.value ?? null);
  }
}
