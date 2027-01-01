import { Component, computed, inject, signal } from '@angular/core';
import { DashboardApi } from '../../../core/services/dashboard-api';
import { Dashboard } from '../../../core/models/dashboard.model';
import { DecimalPipe } from '@angular/common';
import { PomodoroTimerService } from '../../pomodoro/pomodoro-timer.service';
import { DurationPipe } from '../../../shared/pipes/duration-pipe';

@Component({
  imports: [DecimalPipe, DurationPipe],
  selector: 'app-dashboard-page',
  styleUrl: './dashboard-page.scss',
  templateUrl: './dashboard-page.html',
})
export class DashboardPage {
  private readonly dashboardApi = inject(DashboardApi);
  protected readonly dashboard = signal<Dashboard | null>(null);
  protected readonly message = signal('');
  protected readonly timer = inject(PomodoroTimerService);

  constructor() {
    this.dashboardApi.getToday().subscribe({
      next: (dashboard) => this.dashboard.set(dashboard),
      error: () =>
        this.message.set(
          "Le tableau de bord du jour n'a pas pu être chargé, tu peux recharger la page.",
        ),
    });
  }

  protected readonly completedTasks = computed(
    () => this.dashboard()?.todaysTasks.filter((task) => task.status === 'TERMINEE') ?? [],
  );
  protected readonly toDoTasks = computed(
    () => this.dashboard()?.todaysTasks.filter((task) => task.status !== 'TERMINEE') ?? [],
  );
}
