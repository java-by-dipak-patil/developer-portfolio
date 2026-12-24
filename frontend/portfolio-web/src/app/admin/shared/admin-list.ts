import { Component, input, output } from '@angular/core';
import { MatIconButton } from '@angular/material/button';
import { MatIcon } from '@angular/material/icon';
import { MatTooltip } from '@angular/material/tooltip';

export interface AdminListRow {
  id: number;
  title: string;
  subtitle?: string | null;
  /** Small text on the right, e.g. a date range or "5/5". */
  meta?: string | null;
  /** Optional badge next to the title, e.g. "Current". */
  badge?: string | null;
}

/** A list of entries with edit / delete buttons, shared by every admin section. */
@Component({
  selector: 'app-admin-list',
  imports: [MatIconButton, MatIcon, MatTooltip],
  template: `
    @if (rows().length === 0) {
      <p class="empty">{{ emptyText() }}</p>
    } @else {
      <ul class="list">
        @for (row of rows(); track row.id) {
          <li class="row">
            <div class="text">
              <span class="title">
                {{ row.title }}
                @if (row.badge) { <span class="badge">{{ row.badge }}</span> }
              </span>
              @if (row.subtitle) { <span class="subtitle">{{ row.subtitle }}</span> }
            </div>
            @if (row.meta) { <span class="meta">{{ row.meta }}</span> }
            <button mat-icon-button (click)="edit.emit(row.id)" matTooltip="Edit" [attr.aria-label]="'Edit ' + row.title">
              <mat-icon>edit</mat-icon>
            </button>
            <button mat-icon-button class="delete" (click)="remove.emit(row.id)" matTooltip="Delete" [attr.aria-label]="'Delete ' + row.title">
              <mat-icon>delete</mat-icon>
            </button>
          </li>
        }
      </ul>
    }
  `,
  styles: `
    .list {
      margin: 0;
      padding: 0;
      list-style: none;
      border: 1px solid var(--mat-sys-outline-variant);
      border-radius: var(--app-radius);
      overflow: hidden;
    }
    .row {
      display: flex;
      align-items: center;
      gap: 8px;
      padding: 10px 8px 10px 20px;
      background: var(--mat-sys-surface-container-low);
      & + .row { border-top: 1px solid var(--mat-sys-outline-variant); }
      &:hover { background: var(--mat-sys-surface-container); }
    }
    .text { display: flex; flex-direction: column; gap: 2px; flex: 1; min-width: 0; }
    .title { font: var(--mat-sys-title-small); display: flex; align-items: center; gap: 8px; }
    .subtitle {
      font: var(--mat-sys-body-small);
      color: var(--mat-sys-on-surface-variant);
      white-space: nowrap; overflow: hidden; text-overflow: ellipsis;
    }
    .meta { font: var(--mat-sys-label-medium); color: var(--mat-sys-on-surface-variant); white-space: nowrap; }
    .badge {
      padding: 1px 8px; border-radius: 999px; font: var(--mat-sys-label-small);
      color: var(--mat-sys-on-primary-container); background: var(--mat-sys-primary-container);
    }
    .delete { color: var(--mat-sys-error); }
    .empty {
      padding: 32px; text-align: center; border-radius: var(--app-radius);
      color: var(--mat-sys-on-surface-variant); background: var(--mat-sys-surface-container-low);
    }
    @media (max-width: 600px) { .meta { display: none; } }
  `,
})
export class AdminList {
  readonly rows = input.required<AdminListRow[]>();
  readonly emptyText = input('Nothing here yet.');
  readonly edit = output<number>();
  readonly remove = output<number>();
}
