import { HttpClient } from '@angular/common/http';
import { inject, Service } from '@angular/core';
import { environment } from '../../../environments/environment';
import { Task, TaskFilter, TaskRequest } from '../models/task.model';
import { Observable } from 'rxjs';

@Service()
export class TasksApi {
    private readonly http = inject(HttpClient);
    private readonly url = `${environment.apiBaseUrl}/tasks`;

    list(filter: TaskFilter): Observable<Task[]> {
        return this.http.get<Task[]>(this.url, { params: { filter } });
    }

    get(id: number): Observable<Task> {
        return this.http.get<Task>(`${this.url}/${id}`);
    }

    create(request: TaskRequest): Observable<Task> {
        return this.http.post<Task>(this.url, request);
    }

    update(id: number, request: TaskRequest): Observable<Task> {
        return this.http.put<Task>(`${this.url}/${id}`, request);
    }

    delete(id: number): Observable<void> {
        return this.http.delete<void>(`${this.url}/${id}`);
    }

    complete(id: number): Observable<Task> {
        return this.http.post<Task>(`${this.url}/${id}/complete`, null);
    }

    reopen(id: number): Observable<Task> {
        return this.http.post<Task>(`${this.url}/${id}/reopen`, null);
    }

    pause(id: number): Observable<Task> {
        return this.http.post<Task>(`${this.url}/${id}/pause`, null);
    }
    
    resume(id: number): Observable<Task> {
        return this.http.post<Task>(`${this.url}/${id}/resume`, null);
    }
}
