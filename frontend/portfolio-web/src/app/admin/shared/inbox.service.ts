import { Injectable, inject, signal } from '@angular/core';
import { HttpClient, httpResource } from '@angular/common/http';
import { firstValueFrom } from 'rxjs';
import { PagedResponse } from '../../models/paged-response';
import { ContactMessage, ContactStatus } from '../../models/contact';

/** Admin contact inbox. Lives in the admin chunk: the interceptor adds the token to these requests. */
@Injectable({ providedIn: 'root' })
export class InboxService {
  private readonly http = inject(HttpClient);

  /** Status filter for the inbox list; null = all messages. */
  readonly statusFilter = signal<ContactStatus | null>('NEW');

  /** Re-fetches automatically whenever statusFilter changes: the URL function reads that signal. */
  readonly messages = httpResource<PagedResponse<ContactMessage>>(() => {
    const status = this.statusFilter();
    return `/api/contact?size=100&sortBy=createdAt&direction=desc${status ? `&status=${status}` : ''}`;
  });

  /** Count of unread messages for the sidebar badge and dashboard (size=1: we only need totalElements). */
  readonly unread = httpResource<PagedResponse<ContactMessage>>(() => '/api/contact?status=NEW&size=1');

  async setStatus(id: number, status: ContactStatus): Promise<void> {
    await firstValueFrom(this.http.patch(`/api/contact/${id}/status`, { status }));
    this.refresh();
  }

  async remove(id: number): Promise<void> {
    await firstValueFrom(this.http.delete(`/api/contact/${id}`));
    this.refresh();
  }

  private refresh(): void {
    this.messages.reload();
    this.unread.reload();
  }
}
