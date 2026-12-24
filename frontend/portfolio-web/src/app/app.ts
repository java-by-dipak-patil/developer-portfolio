import { Component, inject } from '@angular/core';
import { RouterOutlet } from '@angular/router';
import { MatIconRegistry } from '@angular/material/icon';

@Component({
  selector: 'app-root',
  imports: [RouterOutlet],
  templateUrl: './app.html',
  styleUrl: './app.scss',
})
export class App {
  constructor() {
    // index.html loads the "Material Symbols" icon font; make <mat-icon> use it
    inject(MatIconRegistry).setDefaultFontSetClass('material-symbols-outlined');
  }
}
