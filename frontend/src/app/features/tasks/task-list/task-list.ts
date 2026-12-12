import { Component, inject, signal } from '@angular/core';
import { TasksApi } from '../../../core/services/tasks-api';
import { Task, TaskAction, TaskFilter } from '../../../core/models/task.model';
import { RouterLink } from '@angular/router';
import { TaskItem } from './task-item/task-item';
import { Observable } from 'rxjs';

@Component({
  imports: [RouterLink, TaskItem],
  selector: 'app-task-list',
  styleUrl: './task-list.scss',
  templateUrl: './task-list.html',
})
export class TaskList {
  private readonly tasksApi = inject(TasksApi);
  protected readonly tasks = signal<Task[]>([]);
  protected readonly filter = signal<TaskFilter>('all');

  constructor() {
    this.selectFilter('all');
  }

  protected selectFilter(filter: TaskFilter) {
    this.filter.set(filter);
    this.tasksApi.list(filter).subscribe((fromServertasks) => this.tasks.set(fromServertasks));
  }

  protected message = signal('');

  protected changeTaskStatus(fiche: { action: TaskAction; taskId: number; taskTitle: string }) {
    let call: Observable<Task>;
    switch (fiche.action) {
      case 'complete':
        call = this.tasksApi.complete(fiche.taskId);
        break;
      case 'resume':
        call = this.tasksApi.resume(fiche.taskId);
        break;
      case 'pause':
        call = this.tasksApi.pause(fiche.taskId);
        break;
      case 'reopen':
        call = this.tasksApi.reopen(fiche.taskId);
        break;
    }

    call.subscribe({
      next: () => {
        this.selectFilter(this.filter());
        this.message.set('');
      },
      error: () =>
        this.message.set(
          'Un souci est survenu avec ' + fiche.taskTitle + ', vous pouvez réessayer.',
        ),
    });
  }

  protected suppression(id: number) {
    this.tasksApi.delete(id).subscribe({
      next: () => {
        this.selectFilter(this.filter());
        this.message.set('');
      },
      error: () => this.message.set('Un souci est survenu, vous pouvez réessayer.'),
    });
  }
}
