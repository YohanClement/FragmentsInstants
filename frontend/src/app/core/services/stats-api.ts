import { HttpClient } from '@angular/common/http';
import { inject, Service } from '@angular/core';
import { environment } from '../../../environments/environment';
import { Observable } from 'rxjs';
import {
  DailyCompletedTask,
  MoodFatigueTrend,
  StatsPeriod,
  TagBreakdown,
  WeeklyFocus,
} from '../models/stats.model';

@Service()
export class StatsApi {
  private readonly http = inject(HttpClient);
  private readonly url = `${environment.apiBaseUrl}/stats`;

  getWeeklyFocus(): Observable<WeeklyFocus[]> {
    return this.http.get<WeeklyFocus[]>(`${this.url}/weekly-focus`);
  }

  getTagBreakdown(period: StatsPeriod): Observable<TagBreakdown> {
    return this.http.get<TagBreakdown>(`${this.url}/tag-breakdown`, { params: { period } });
  }

  getCompletedTasksByDay(from: string, to: string): Observable<DailyCompletedTask[]> {
    return this.http.get<DailyCompletedTask[]>(`${this.url}/completed-tasks-by-day`, {
      params: { from, to },
    });
  }

  getMoodFatigueTrend(from: string, to: string): Observable<MoodFatigueTrend> {
    return this.http.get<MoodFatigueTrend>(`${this.url}/mood-fatigue-trend`, {
      params: { from, to },
    });
  }
}
