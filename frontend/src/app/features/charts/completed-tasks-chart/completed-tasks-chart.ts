import { Component, computed, inject, signal } from '@angular/core';
import { BaseChartDirective } from 'ng2-charts';
import { StatsApi } from '../../../core/services/stats-api';
import { ChartData, ChartOptions } from 'chart.js';
import { DailyCompletedTask } from '../../../core/models/stats.model';
import { weekDays } from '../../../core/utils/week-days';

const DAY_LABELS = ['Lundi', 'Mardi', 'Mercredi', 'Jeudi', 'Vendredi', 'Samedi', 'Dimanche'];

@Component({
  imports: [BaseChartDirective],
  selector: 'app-completed-tasks-chart',
  styleUrl: './completed-tasks-chart.scss',
  templateUrl: './completed-tasks-chart.html',
})
export class CompletedTasksChart {
  private readonly statsApi = inject(StatsApi);
  protected readonly days = signal<DailyCompletedTask[]>([]);
  protected readonly message = signal('');
  private readonly week = weekDays(new Date());

  protected readonly chartData = computed<ChartData<'bar', number[], string>>(() => ({
    labels: DAY_LABELS,
    datasets: [
      {
        label: 'Tâches terminées',
        data: this.days().map((day) => day.count),
        backgroundColor: '#2F9E6E',
      },
    ],
  }));

  constructor() {
    this.statsApi.getCompletedTasksByDay(this.week[0], this.week[6]).subscribe({
      next: (days) => this.days.set(days),
      error: () =>
        this.message.set(
          "Les tâches terminées n'ont pas pu être chargées, tu peux recharger la page.",
        ),
    });
  }

  protected readonly chartOptions: ChartOptions<'bar'> = {
    scales: {
      y: {
        title: { display: true, text: 'Tâches' },
        ticks: { precision: 0 }, // seulement des nombres entiers
      },
    },
  };
}
