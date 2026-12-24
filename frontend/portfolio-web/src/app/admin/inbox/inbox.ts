import { Component, inject } from '@angular/core';
import { DatePipe } from '@angular/common';
import { MatButtonToggle, MatButtonToggleGroup } from '@angular/material/button-toggle';
import { MatAccordion, MatExpansionPanel, MatExpansionPanelHeader, MatExpansionPanelTitle, MatExpansionPanelDescription } from '@angular/material/expansion';
import { MatButton } from '@angular/material/button';
import { MatIcon } from '@angular/material/icon';
import { MatDialog } from '@angular/material/dialog';
import { MatSnackBar } from '@angular/material/snack-bar';
import { LoadState } from '../../components/load-state/load-state';
import { AdminPageHeader } from '../shared/admin-page-header';
import { InboxService } from '../shared/inbox.service';
import { confirm } from '../shared/confirm-dialog';
import { ContactMessage, ContactStatus } from '../../models/contact';

@Component({
  selector: 'app-inbox',
  imports: [DatePipe, MatButtonToggleGroup, MatButtonToggle, MatAccordion, MatExpansionPanel, MatExpansionPanelHeader,
            MatExpansionPanelTitle, MatExpansionPanelDescription, MatButton, MatIcon, LoadState, AdminPageHeader],
  templateUrl: './inbox.html',
  styleUrl: './inbox.scss',
})
export class Inbox {
  protected readonly inbox = inject(InboxService);
  private readonly dialog = inject(MatDialog);
  private readonly snackBar = inject(MatSnackBar);

  protected readonly filters: { value: ContactStatus | null; label: string }[] = [
    { value: 'NEW', label: 'New' },
    { value: 'READ', label: 'Read' },
    { value: 'ARCHIVED', label: 'Archived' },
    { value: null, label: 'All' },
  ];

  protected async setStatus(message: ContactMessage, status: ContactStatus): Promise<void> {
    try {
      await this.inbox.setStatus(message.id, status);
      this.snackBar.open(status === 'ARCHIVED' ? 'Archived' : `Marked as ${status.toLowerCase()}`, undefined, { duration: 2000 });
    } catch {
      this.snackBar.open("Couldn't update the message. Please try again.", 'OK');
    }
  }

  protected async remove(message: ContactMessage): Promise<void> {
    const confirmed = await confirm(this.dialog, {
      title: 'Delete message?',
      message: `The message from ${message.name} will be deleted permanently.`,
    });
    if (!confirmed) {
      return;
    }
    try {
      await this.inbox.remove(message.id);
      this.snackBar.open('Message deleted', undefined, { duration: 2000 });
    } catch {
      this.snackBar.open("Couldn't delete the message. Please try again.", 'OK');
    }
  }

  protected replyLink(message: ContactMessage): string {
    const subject = encodeURIComponent(`Re: ${message.subject ?? 'Your message'}`);
    return `mailto:${message.email}?subject=${subject}`;
  }
}
