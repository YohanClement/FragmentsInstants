import { HttpClient } from '@angular/common/http';
import { inject, Service } from '@angular/core';
import { environment } from '../../../environments/environment';
import { Observable } from 'rxjs';
import { MoodEntry, MoodEntryRequest } from '../models/mood-entry.model';

@Service()
export class MoodApi {
  private readonly http = inject(HttpClient);
  private readonly url = `${environment.apiBaseUrl}/mood-entries`;

  get(from: string, to: string): Observable<MoodEntry[]> {
    return this.http.get<MoodEntry[]>(this.url, { params: { from, to } });
  }

  getToday(): Observable<MoodEntry | null> {
    return this.http.get<MoodEntry | null>(`${this.url}/today`);
  }

  putToday(request: MoodEntryRequest): Observable<MoodEntry> {
    return this.http.put<MoodEntry>(`${this.url}/today`, request);
  }
}
