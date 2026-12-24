import { Component, Resource, input } from '@angular/core';
import { MatIcon } from '@angular/material/icon';
import { MatProgressSpinner } from '@angular/material/progress-spinner';

/**
 * Shows a spinner while a resource loads and a message if it fails, so pages don't repeat
 * those blocks. Pages still render their own content with @if (resource.hasValue()).
 *
 * Usage: <app-load-state [resource]="skills" what="skills" />
 */
@Component({
  selector: 'app-load-state',
  imports: [MatIcon, MatProgressSpinner],
  templateUrl: './load-state.html',
  styleUrl: './load-state.scss',
})
export class LoadState {
  /** Any resource: httpResource, resource(), ... */
  readonly resource = input.required<Resource<unknown>>();

  /** Used in the error message: "Couldn't load {{ what }}." */
  readonly what = input('data');
}
