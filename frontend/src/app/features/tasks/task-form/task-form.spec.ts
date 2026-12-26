import { ComponentFixture, TestBed } from '@angular/core/testing';
import { TaskForm } from './task-form';
import { provideRouter } from '@angular/router';
import { Mock } from 'vitest';
import { of } from 'rxjs';
import { TagsApi } from '../../../core/services/tags-api';

describe('TaskForm', () => {
  let fauxTagsApi: { list: Mock };
  let component: TaskForm;
  let fixture: ComponentFixture<TaskForm>;

  beforeEach(async () => {
    fauxTagsApi = { list: vi.fn().mockReturnValue(of([])) };
    
    await TestBed.configureTestingModule({
      imports: [TaskForm],
      providers: [provideRouter([]),{ provide: TagsApi, useValue: fauxTagsApi }],
    }).compileComponents();

    fixture = TestBed.createComponent(TaskForm);
    component = fixture.componentInstance;
    await fixture.whenStable();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
