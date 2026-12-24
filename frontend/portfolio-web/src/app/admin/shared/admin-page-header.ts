import { Component, input, output } from '@angular/core';
import { MatButton } from '@angular/material/button';
import { MatIcon } from '@angular/material/icon';

/** Title, description and an optional "Add" button for admin pages. */
@Component({
  selector: 'app-admin-page-header',
  imports: [MatButton, MatIcon],
  template: `
    <header class="head">
      <div>
        <h1>{{ title() }}</h1>
        @if (description()) { <p>{{ description() }}</p> }
      </div>
      @if (addLabel()) {
        <button mat-flat-button (click)="add.emit()"><mat-icon>add</mat-icon> {{ addLabel() }}</button>
      }
    </header>
  `,
  styles: `
    .head { display: flex; flex-wrap: wrap; align-items: flex-end; justify-content: space-between; gap: 16px; margin-bottom: 24px; }
    h1 { margin: 0; font-size: 1.9rem; }
    p { margin: 6px 0 0; color: var(--mat-sys-on-surface-variant); }
  `,
})
export class AdminPageHeader {
  readonly title = input.required<string>();
  readonly description = input<string>();
  readonly addLabel = input<string>();
  readonly add = output<void>();
}
