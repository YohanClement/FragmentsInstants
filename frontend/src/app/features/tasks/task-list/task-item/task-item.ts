import { Component, input, output, signal } from '@angular/core';
import { RouterLink } from '@angular/router';
import { Task, TaskAction, TaskPriority, TaskStatus } from '../../../../core/models/task.model';
import { DatePipe } from '@angular/common';
import { DurationPipe } from '../../../../shared/pipes/duration-pipe';

@Component({
  imports: [DurationPipe, RouterLink, DatePipe],
  selector: 'app-task-item',
  styleUrl: './task-item.scss',
  templateUrl: './task-item.html',
})
export class TaskItem {
  protected readonly priorityLabels: Record<TaskPriority, string> = {
    BASSE: 'Basse',
    NORMALE: 'Normale',
    HAUTE: 'Haute',
    CRITIQUE: 'Critique',
  };
  task = input.required<Task>();
  timerBusy = input(false); // false si la page parente ne dit rien
  startPomodoro = output<number>();
  askDeleteTask = output<number>();
  taskOutput = output<{
    action: TaskAction;
    taskId: number;
    taskTitle: string;
    taskStatus: TaskStatus;
  }>();

  protected outputTask(action: TaskAction) {
    this.taskOutput.emit({
      action,
      taskId: this.task().id,
      taskTitle: this.task().title,
      taskStatus: this.task().status,
    });
  }

  protected toDelete = signal(false);

  protected askDeletion() {
    this.toDelete.set(true);
  }

  protected cancelDeletion() {
    this.toDelete.set(false);
  }

  protected confirmDeletion() {
    this.askDeleteTask.emit(this.task().id);
    this.toDelete.set(false);
  }
}
