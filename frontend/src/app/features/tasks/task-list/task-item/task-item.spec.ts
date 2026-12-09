import { ComponentFixture, TestBed } from '@angular/core/testing';
import { TaskItem } from './task-item';
import { provideRouter } from '@angular/router';

describe('TaskItem', () => {
  let component: TaskItem;
  let fixture: ComponentFixture<TaskItem>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [TaskItem],
      providers: [provideRouter([])],
    }).compileComponents();

    fixture = TestBed.createComponent(TaskItem);
    fixture.componentRef.setInput(
      'task', {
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
        remainingMinutes: 0
      }
  );
    component = fixture.componentInstance;
    await fixture.whenStable();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
