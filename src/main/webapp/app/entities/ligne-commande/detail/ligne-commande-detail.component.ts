import { Component, input } from '@angular/core';
import { RouterModule } from '@angular/router';

import SharedModule from 'app/shared/shared.module';
import { ILigneCommande } from '../ligne-commande.model';

@Component({
  selector: 'jhi-ligne-commande-detail',
  templateUrl: './ligne-commande-detail.component.html',
  imports: [SharedModule, RouterModule],
})
export class LigneCommandeDetailComponent {
  ligneCommande = input<ILigneCommande | null>(null);

  previousState(): void {
    window.history.back();
  }
}
