import { ComponentFixture, TestBed } from '@angular/core/testing';
import { TaskItem } from './task-item';
import { provideRouter } from '@angular/router';
import { Task } from '../../../../core/models/task.model';

describe('TaskItem', () => {
  const task: Task = {
    id: 1,
    title: 'mytask',
    description: null,
    estimatedMinutes: null,
    priority: 'NORMALE',
    dueDate: null,
    status: 'ACTIVE',
    completedAt: null,
    createdAt: '2026-12-01T10:00:00Z',
    updatedAt: '2026-12-01T10:00:00Z',
    tags: [],
    realMinutes: 0,
    remainingMinutes: 0,
  };

  let component: TaskItem;
  let fixture: ComponentFixture<TaskItem>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [TaskItem],
      providers: [provideRouter([])],
    }).compileComponents();

    fixture = TestBed.createComponent(TaskItem);
    fixture.componentRef.setInput('task', task);
    component = fixture.componentInstance;
    await fixture.whenStable();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });

  it('should show every detail of the task', async () => {
    fixture.componentRef.setInput('task', {
      ...task,
      description: 'Penser aux vitres',
      priority: 'HAUTE',
      estimatedMinutes: 12,
      realMinutes: 5,
      remainingMinutes: 7,
      dueDate: '2026-03-14',
      tags: [{ id: 2, name: 'Maison', isDefault: true, isProtected: false }],
    });
    await fixture.whenStable();

    const page: HTMLElement = fixture.nativeElement;
    expect(page.textContent).toContain('Temps réel : 5 min');
    expect(page.textContent).toContain('Estimé : 12 min');
    expect(page.textContent).toContain('Restant : 7 min');
    expect(page.textContent).toContain('Priorité : Haute');
    expect(page.textContent).toContain('Échéance : 14/03/2026');
    expect(page.textContent).toContain('Maison');
    expect(page.textContent).toContain('mytask');
    expect(page.textContent).toContain('Penser aux vitres');
  });

  it('should hide the estimated time when there is none', async () => {
    const page: HTMLElement = fixture.nativeElement;
    expect(page.textContent).toContain('Temps réel : 0 min');
    expect(page.textContent).not.toContain('Estimé');
    expect(page.textContent).not.toContain('Restant');
    expect(page.textContent).toContain('Priorité : Normale');
    expect(page.textContent).not.toContain('Échéance');
    expect(page.textContent).not.toContain('Maison');
  });
});
