import { DecimalPipe } from '@angular/common';
import { Component, inject, signal } from '@angular/core';
import { DashboardApi } from '../../../core/services/dashboard-api';
import { Dashboard } from '../../../core/models/dashboard.model';
import { StatsApi } from '../../../core/services/stats-api';
import { TagBreakdown } from '../../../core/models/stats.model';
import { DurationPipe } from '../../../shared/pipes/duration-pipe';

@Component({
  imports: [DurationPipe, DecimalPipe],
  selector: 'app-weekly-summary-page',
  styleUrl: './weekly-summary-page.scss',
  templateUrl: './weekly-summary-page.html',
})
export class WeeklySummaryPage {
  private readonly dashboardApi = inject(DashboardApi);
  private readonly statsApi = inject(StatsApi);

  protected readonly dashboard = signal<Dashboard | null>(null);
  protected readonly breakdown = signal<TagBreakdown | null>(null);
  protected readonly message = signal('');

  constructor() {
    this.dashboardApi.getToday().subscribe({
      next: (dashboard) => this.dashboard.set(dashboard),
      error: () => this.showError(),
    });
    this.statsApi.getTagBreakdown('week').subscribe({
      next: (breakdown) => this.breakdown.set(breakdown),
      error: () => this.showError(),
    });
  }

  private showError(): void {
    this.message.set("Le bilan n'a pas pu être chargé en entier, tu peux recharger la page.");
  }
}
