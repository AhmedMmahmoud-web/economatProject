import { Component, OnInit, input } from '@angular/core';
import { RouterModule } from '@angular/router';
import { Observable } from 'rxjs';
import { map } from 'rxjs/operators';

import SharedModule from 'app/shared/shared.module';
import { FormatMediumDatePipe } from 'app/shared/date';
import { ICommande } from '../commande.model';
import { ILigneCommande } from '../../ligne-commande/ligne-commande.model';
import { LigneCommandeService, EntityArrayResponseType } from '../../ligne-commande/service/ligne-commande.service';

@Component({
  selector: 'jhi-commande-detail',
  templateUrl: './commande-detail.component.html',
  imports: [SharedModule, RouterModule, FormatMediumDatePipe],
})
export class CommandeDetailComponent implements OnInit {
  commande = input<ICommande | null>(null);
  lignesCommande$: Observable<ILigneCommande[]> | undefined;
  montantTotal = 0;

  constructor(private ligneCommandeService: LigneCommandeService) {}

  ngOnInit(): void {
    const commandeId = this.commande()?.id;
    if (commandeId) {
      this.lignesCommande$ = this.ligneCommandeService
        .query({
          'commandeId.equals': commandeId,
        })
        .pipe(
          map((response: EntityArrayResponseType) => response.body || [])
        );
      
      this.lignesCommande$.subscribe({
        next: (lignes: ILigneCommande[]) => {
          this.montantTotal = lignes.reduce((total, ligne) => total + (ligne.montantLigne || 0), 0);
        },
        error: () => {
          this.montantTotal = 0;
        }
      });
    }
  }

  previousState(): void {
    window.history.back();
  }
}
