import { Directive, inject } from '@angular/core';
import { HttpResourceRef } from '@angular/common/http';
import { ComponentType } from '@angular/cdk/portal';
import { MatDialog } from '@angular/material/dialog';
import { MatSnackBar } from '@angular/material/snack-bar';
import { firstValueFrom } from 'rxjs';
import { PagedResponse } from '../../models/paged-response';
import { confirm } from './confirm-dialog';

/**
 * Shared behaviour for admin sections that list entries and edit them in a dialog:
 * open the dialog (add / edit), reload after saving, confirm before deleting, show a snackbar.
 * Subclasses provide the resource, the API, the dialog and how to name an entry.
 */
@Directive()
export abstract class CrudAdminPage<T extends { id: number }> {
  protected readonly dialog = inject(MatDialog);
  private readonly snackBar = inject(MatSnackBar);

  protected abstract readonly resource: HttpResourceRef<PagedResponse<T> | undefined>;
  protected abstract readonly api: { remove(id: number): Promise<void> };
  /** Dialog opened with the entry to edit (or null to add); must close with true when saved. */
  protected abstract readonly dialogComponent: ComponentType<unknown>;
  /** Singular name for messages, e.g. "skill". */
  protected abstract readonly noun: string;
  /** Human-readable name of one entry, for the delete confirmation. */
  protected abstract describe(item: T): string;

  protected byId(id: number): T {
    return this.resource.value()!.content.find(item => item.id === id)!;
  }

  protected async open(item: T | null): Promise<void> {
    const saved = await firstValueFrom(
      this.dialog.open(this.dialogComponent, { data: item, width: '560px', maxWidth: '95vw', autoFocus: 'first-tabbable' }).afterClosed()
    );
    if (saved) {
      this.resource.reload(); // refreshes the admin list and the public pages (same shared resource)
      this.snackBar.open(`${capitalize(this.noun)} ${item ? 'updated' : 'added'}`, undefined, { duration: 2500 });
    }
  }

  protected async remove(item: T): Promise<void> {
    const confirmed = await confirm(this.dialog, {
      title: `Delete ${this.noun}?`,
      message: `"${this.describe(item)}" will be removed from your portfolio. This can't be undone.`,
    });
    if (!confirmed) {
      return;
    }
    try {
      await this.api.remove(item.id);
      this.resource.reload();
      this.snackBar.open(`${capitalize(this.noun)} deleted`, undefined, { duration: 2500 });
    } catch {
      this.snackBar.open(`Couldn't delete the ${this.noun}. Please try again.`, 'OK');
    }
  }
}

function capitalize(text: string): string {
  return text.charAt(0).toUpperCase() + text.slice(1);
}
