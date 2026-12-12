import { Component, inject, signal } from '@angular/core';
import { form, required, maxLength, FormField, min } from '@angular/forms/signals';
import { TasksApi } from '../../../core/services/tasks-api';
import { ActivatedRoute, Router } from '@angular/router';
import { TaskPriority } from '../../../core/models/task.model';

@Component({
  imports: [FormField],
  selector: 'app-task-form',
  styleUrl: './task-form.scss',
  templateUrl: './task-form.html',
})
export class TaskForm {
  protected readonly model = signal({
    title: '',
    description: '',
    priority: 'NORMALE' as TaskPriority,
    estimatedMinutes: null as number | null,
    dueDate: '',
  });
  private readonly taskApi = inject(TasksApi);
  private readonly router = inject(Router);
  private readonly route = inject(ActivatedRoute);
  private readonly taskId = this.route.snapshot.paramMap.get('id');

  protected readonly taskForm = form(this.model, (path) => {
    required(path.title);
    maxLength(path.title, 100);
    maxLength(path.description, 1000);
    min(path.estimatedMinutes, 0);
  });

  protected save(event: Event): void {
    event.preventDefault();
    if (this.taskForm().invalid()) {
      return;
    }
    const request = { ...this.model(), dueDate: this.model().dueDate || null };

    const action = this.taskId
      ? this.taskApi.update(Number(this.taskId), request)
      : this.taskApi.create(request);
    action.subscribe(() => this.router.navigate(['/tasks']));
  }
  constructor() {
    if (this.taskId) {
      this.taskApi.get(Number(this.taskId)).subscribe((task) =>
        this.model.set({
          title: task.title,
          priority: task.priority,
          description: task.description ?? '',
          estimatedMinutes: task.estimatedMinutes,
          dueDate: task.dueDate ?? '',
        }),
      );
    }
  }
}
