import { Component, input } from '@angular/core';
import { RouterModule } from '@angular/router';

import SharedModule from 'app/shared/shared.module';
import { FormatMediumDatePipe } from 'app/shared/date';
import { IFacture } from '../facture.model';

@Component({
  selector: 'jhi-facture-detail',
  templateUrl: './facture-detail.component.html',
  imports: [SharedModule, RouterModule, FormatMediumDatePipe],
})
export class FactureDetailComponent {
  facture = input<IFacture | null>(null);

  previousState(): void {
    window.history.back();
  }
}
