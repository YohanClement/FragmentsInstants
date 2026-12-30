import { HttpClient } from '@angular/common/http';
import { inject, Service } from '@angular/core';
import { environment } from '../../../environments/environment';
import { Observable } from 'rxjs';
import { Dashboard } from '../models/dashboard.model';

@Service()
export class DashboardApi {
  private readonly http = inject(HttpClient);
  private readonly url = `${environment.apiBaseUrl}/dashboard`;

  getToday(): Observable<Dashboard> {
    return this.http.get<Dashboard>(`${this.url}/today`);
  }
}
