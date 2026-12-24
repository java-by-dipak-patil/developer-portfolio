import { HttpClient } from '@angular/common/http';
import { firstValueFrom } from 'rxjs';

/**
 * Create / update / delete calls for one API resource, e.g. crudApi<SkillRequest, Skill>(http, '/api/skills').
 * Reading stays in each service's httpResource; call resource.reload() after a change.
 * The auth interceptor adds the admin token to these requests.
 */
export function crudApi<TRequest, TResponse>(http: HttpClient, baseUrl: string) {
  return {
    create: (body: TRequest) => firstValueFrom(http.post<TResponse>(baseUrl, body)),
    update: (id: number, body: TRequest) => firstValueFrom(http.put<TResponse>(`${baseUrl}/${id}`, body)),
    remove: (id: number) => firstValueFrom(http.delete<void>(`${baseUrl}/${id}`)),
  };
}
