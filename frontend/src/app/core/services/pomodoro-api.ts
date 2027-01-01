import { HttpClient } from '@angular/common/http';
import { inject, Service } from '@angular/core';
import { environment } from '../../../environments/environment';
import { PomodoroSession, PomodoroSessionRequest } from '../models/pomodoro-session.model';
import { Observable } from 'rxjs';

@Service()
export class PomodoroApi {
  private readonly http = inject(HttpClient);
  private readonly url = `${environment.apiBaseUrl}/pomodoro-sessions`;

  create(request: PomodoroSessionRequest): Observable<PomodoroSession> {
    return this.http.post<PomodoroSession>(this.url, request, { keepalive: true });
  }

  list(date: string): Observable<PomodoroSession[]> {
    return this.http.get<PomodoroSession[]>(this.url, { params: { date } });
  }
}
