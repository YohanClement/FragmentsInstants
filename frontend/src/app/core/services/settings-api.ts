import { HttpClient } from '@angular/common/http';
import { inject, Service } from '@angular/core';
import { environment } from '../../../environments/environment';
import { Observable } from 'rxjs';
import { Settings, SettingsRequest } from '../models/settings.model';

@Service()
export class SettingsApi {
  private readonly http = inject(HttpClient);
  private readonly url = `${environment.apiBaseUrl}/settings`;

  get(): Observable<Settings> {
    return this.http.get<Settings>(this.url);
  }

  update(request: SettingsRequest): Observable<Settings> {
    return this.http.put<Settings>(this.url, request);
  }
}
