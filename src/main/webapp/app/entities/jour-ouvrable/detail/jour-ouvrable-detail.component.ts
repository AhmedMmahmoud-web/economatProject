import { Component, input } from '@angular/core';
import { RouterModule } from '@angular/router';

import SharedModule from 'app/shared/shared.module';
import { FormatMediumDatePipe } from 'app/shared/date';
import { IJourOuvrable } from '../jour-ouvrable.model';

@Component({
  selector: 'jhi-jour-ouvrable-detail',
  templateUrl: './jour-ouvrable-detail.component.html',
  imports: [SharedModule, RouterModule, FormatMediumDatePipe],
})
export class JourOuvrableDetailComponent {
  jourOuvrable = input<IJourOuvrable | null>(null);

  previousState(): void {
    window.history.back();
  }
}
