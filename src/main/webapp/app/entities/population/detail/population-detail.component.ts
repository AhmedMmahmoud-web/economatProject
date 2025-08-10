import { Component, input } from '@angular/core';
import { RouterModule } from '@angular/router';

import SharedModule from 'app/shared/shared.module';
import { IPopulation } from '../population.model';

@Component({
  selector: 'jhi-population-detail',
  templateUrl: './population-detail.component.html',
  imports: [SharedModule, RouterModule],
})
export class PopulationDetailComponent {
  population = input<IPopulation | null>(null);

  previousState(): void {
    window.history.back();
  }
}
