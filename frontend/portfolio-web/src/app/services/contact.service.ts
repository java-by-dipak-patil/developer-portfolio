import { Injectable, inject } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { firstValueFrom } from 'rxjs';
import { ContactRequest, ContactSubmissionResponse } from '../models/contact';

@Injectable({ providedIn: 'root' })
export class ContactService {
  private readonly http = inject(HttpClient);

  /**
   * POST /api/contact. httpResource is for loading data; sending data uses HttpClient directly.
   * HttpClient returns an Observable; firstValueFrom turns it into a Promise we can await.
   */
  send(request: ContactRequest): Promise<ContactSubmissionResponse> {
    return firstValueFrom(this.http.post<ContactSubmissionResponse>('/api/contact', request));
  }
}
