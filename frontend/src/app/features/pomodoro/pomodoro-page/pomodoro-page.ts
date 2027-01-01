import { Component, computed, inject, signal } from '@angular/core';
import { PomodoroTimerService } from '../pomodoro-timer.service';
import { PomodoroSessionMode } from '../../../core/models/pomodoro-session.model';
import { Task } from '../../../core/models/task.model';
import { TasksApi } from '../../../core/services/tasks-api';
import { DurationPipe } from '../../../shared/pipes/duration-pipe';

@Component({
  imports: [DurationPipe],
  selector: 'app-pomodoro-page',
  styleUrl: './pomodoro-page.scss',
  templateUrl: './pomodoro-page.html',
})
export class PomodoroPage {
  protected readonly timer = inject(PomodoroTimerService);
  private readonly tasksApi = inject(TasksApi);

  protected readonly pomodoroModeLabels: Record<PomodoroSessionMode, string> = {
    FOCUS: 'En concentration',
    PAUSE_COURTE: 'Une petite pause pour reprendre du poil de la bête',
    PAUSE_LONGUE: 'Un repos bien mérité',
  };

  private readonly tasks = signal<Task[]>([]);
  protected readonly toDoTasks = computed(() =>
    this.tasks().filter((task) => task.status !== 'TERMINEE'),
  );

  constructor() {
    this.timer.loadUserSettings();
    this.timer.loadToday();
    this.tasksApi.list('all').subscribe({
      next: (loaded) => this.tasks.set(loaded),
      error: () => console.error("La liste des tâches n'a pas pu être chargée."),
    });
  }

  protected onTaskChange(event: Event): void {
    const value = (event.target as HTMLSelectElement).value;
    this.timer.selectTask(value === '' ? null : Number(value));
  }
}
