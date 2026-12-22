import { HttpClient } from '@angular/common/http';
import { inject, Service } from '@angular/core';
import { environment } from '../../../environments/environment';
import { Observable } from 'rxjs';
import { Tag, TagRequest } from '../models/tag.model';

@Service()
export class TagsApi {
  private readonly http = inject(HttpClient);
  private readonly url = `${environment.apiBaseUrl}/tags`;

  list(): Observable<Tag[]> {
    return this.http.get<Tag[]>(this.url);
  }

  create(request: TagRequest): Observable<Tag> {
    return this.http.post<Tag>(this.url, request);
  }

  update(id: number, request: TagRequest): Observable<Tag> {
    return this.http.put<Tag>(`${this.url}/${id}`, request);
  }

  delete(id: number): Observable<void> {
    return this.http.delete<void>(`${this.url}/${id}`);
  }
}
