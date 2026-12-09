import { Component, inject, signal } from '@angular/core';
import { TasksApi } from '../../../core/services/tasks-api';
import { Task, TaskFilter } from '../../../core/models/task.model';
import { RouterLink } from '@angular/router';

@Component({
  imports: [RouterLink],
  selector: 'app-task-list',
  styleUrl: './task-list.scss',
  templateUrl: './task-list.html',
})
export class TaskList {
  private readonly tasksApi = inject(TasksApi);
  protected readonly tasks = signal<Task[]>([]);
  protected readonly filter = signal<TaskFilter>("all");
  constructor() {
    this.selectFilter('all');
  }

  protected selectFilter(filter: TaskFilter){
    this.filter.set(filter);
    this.tasksApi.list(filter).subscribe((tasks) => this.tasks.set(tasks))
  }
}
