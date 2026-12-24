import { Component, input } from '@angular/core';

/** Consistent title + subtitle at the top of every page: <app-page-header title="Skills" subtitle="..." /> */
@Component({
  selector: 'app-page-header',
  templateUrl: './page-header.html',
  styleUrl: './page-header.scss',
})
export class PageHeader {
  readonly title = input.required<string>();
  readonly subtitle = input<string>();
}
