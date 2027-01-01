import { DecimalPipe } from '@angular/common';
import { Component, computed, inject, signal } from '@angular/core';
import { ChartData } from 'chart.js';
import { BaseChartDirective } from 'ng2-charts';
import { StatsApi } from '../../../core/services/stats-api';
import { StatsPeriod, TagBreakdown } from '../../../core/models/stats.model';
import { DurationPipe } from '../../../shared/pipes/duration-pipe';

const TAG_COLORS = [
  '#C95FE8',
  '#2F9E6E',
  '#5B8DEF',
  '#D9668F',
  '#8B78E6',
  '#C98500',
  '#1FA3A3',
  '#D9703A',
];
const OTHER_COLOR = '#9C9C9C';

@Component({
  imports: [DurationPipe, DecimalPipe, BaseChartDirective],
  selector: 'app-tag-donut',
  styleUrl: './tag-donut.scss',
  templateUrl: './tag-donut.html',
})
export class TagDonut {
  private readonly statsApi = inject(StatsApi);
  protected readonly breakdown = signal<TagBreakdown | null>(null);
  protected readonly message = signal('');
  protected readonly period = signal<StatsPeriod>('today');

  protected readonly chartData = computed<ChartData<'doughnut', number[], string>>(() => {
    const tags = this.breakdown()?.tags ?? [];
    return {
      labels: tags.map((tag) => tag.tagName),
      datasets: [
        {
          data: tags.map((tag) => tag.percentage),
          backgroundColor: tags.map((_, index) => this.colorOf(index)),
          borderColor: '#1a053b',
        },
      ],
    };
  });

  constructor() {
    this.selectPeriod('today');
  }

  protected selectPeriod(period: StatsPeriod) {
    this.period.set(period);
    this.statsApi.getTagBreakdown(period).subscribe({
      next: (breakdown) => {
        this.breakdown.set(breakdown);
        this.message.set('');
      },
      error: () =>
        this.message.set(
          "La répartition des étiquettes n'a pas pu être chargée, tu peux recharger la page.",
        ),
    });
  }

  protected colorOf(index: number): string {
    return TAG_COLORS[index] ?? OTHER_COLOR;
  }
}
