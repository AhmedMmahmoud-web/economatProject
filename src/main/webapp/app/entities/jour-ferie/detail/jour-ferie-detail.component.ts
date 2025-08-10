import { Component, input } from '@angular/core';
import { RouterModule } from '@angular/router';

import SharedModule from 'app/shared/shared.module';
import { FormatMediumDatePipe } from 'app/shared/date';
import { IJourFerie } from '../jour-ferie.model';

@Component({
  selector: 'jhi-jour-ferie-detail',
  templateUrl: './jour-ferie-detail.component.html',
  imports: [SharedModule, RouterModule, FormatMediumDatePipe],
})
export class JourFerieDetailComponent {
  jourFerie = input<IJourFerie | null>(null);

  previousState(): void {
    window.history.back();
  }
}
