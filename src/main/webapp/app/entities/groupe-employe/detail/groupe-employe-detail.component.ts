import { Component, input } from '@angular/core';
import { RouterModule } from '@angular/router';

import SharedModule from 'app/shared/shared.module';
import { IGroupeEmploye } from '../groupe-employe.model';

@Component({
  selector: 'jhi-groupe-employe-detail',
  templateUrl: './groupe-employe-detail.component.html',
  imports: [SharedModule, RouterModule],
})
export class GroupeEmployeDetailComponent {
  groupeEmploye = input<IGroupeEmploye | null>(null);

  previousState(): void {
    window.history.back();
  }
}
