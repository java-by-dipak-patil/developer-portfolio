import { Injectable, inject } from '@angular/core';
import { HttpClient, httpResource } from '@angular/common/http';
import { firstValueFrom } from 'rxjs';
import { Profile, ProfileRequest } from '../models/profile';

@Injectable({ providedIn: 'root' })
export class ProfileService {
  /** Loads GET /api/profile once; every component that injects this service shares the result. */
  readonly profile = httpResource<Profile>(() => '/api/profile');

  private readonly http = inject(HttpClient);

  /** Admin only: creates the profile the first time, replaces it afterwards. */
  save(profile: ProfileRequest): Promise<Profile> {
    return firstValueFrom(this.http.put<Profile>('/api/profile', profile));
  }
}
