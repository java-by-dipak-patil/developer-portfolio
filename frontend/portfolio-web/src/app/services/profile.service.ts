import { Injectable } from '@angular/core';
import { httpResource } from '@angular/common/http';
import { Profile } from '../models/profile';

@Injectable({ providedIn: 'root' })
export class ProfileService {
  /** Loads GET /api/profile once; every component that injects this service shares the result. */
  readonly profile = httpResource<Profile>(() => '/api/profile');
}