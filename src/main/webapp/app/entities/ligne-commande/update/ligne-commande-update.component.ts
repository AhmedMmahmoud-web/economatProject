import { Component, OnInit, inject, OnDestroy } from '@angular/core';
import { HttpResponse } from '@angular/common/http';
import { ActivatedRoute } from '@angular/router';
import { Observable, Subject, combineLatest, of } from 'rxjs';
import { finalize, map, takeUntil, switchMap, debounceTime, distinctUntilChanged } from 'rxjs/operators';

import SharedModule from 'app/shared/shared.module';
import { FormsModule, ReactiveFormsModule } from '@angular/forms';

import { ICommande } from 'app/entities/commande/commande.model';
import { CommandeService } from 'app/entities/commande/service/commande.service';
import { IProduit } from 'app/entities/produit/produit.model';
import { ProduitService } from 'app/entities/produit/service/produit.service';
import { LigneCommandeService } from '../service/ligne-commande.service';
import { ILigneCommande } from '../ligne-commande.model';
import { LigneCommandeFormGroup, LigneCommandeFormService } from './ligne-commande-form.service';
import { EmployeeService } from 'app/entities/employee/service/employee.service';
import { IEmployee } from 'app/entities/employee/employee.model';

@Component({
  selector: 'jhi-ligne-commande-update',
  templateUrl: './ligne-commande-update.component.html',
  imports: [SharedModule, FormsModule, ReactiveFormsModule],
})
export class LigneCommandeUpdateComponent implements OnInit, OnDestroy {
  isSaving = false;
  ligneCommande: ILigneCommande | null = null;
  private readonly destroy$ = new Subject<void>();

  commandesSharedCollection: ICommande[] = [];
  produitsSharedCollection: IProduit[] = [];
  
  // Propriétés pour le calcul du quota
  quotaRestant: number | null = null;
  quotaMensuel: number | null = null;
  depenseMensuelle: number = 0;
  employe: IEmployee | null = null;
  chargementEnCours = false;

  protected ligneCommandeService = inject(LigneCommandeService);
  protected ligneCommandeFormService = inject(LigneCommandeFormService);
  protected commandeService = inject(CommandeService);
  protected produitService = inject(ProduitService);
  protected employeeService = inject(EmployeeService);
  protected activatedRoute = inject(ActivatedRoute);

  // eslint-disable-next-line @typescript-eslint/member-ordering
  editForm: LigneCommandeFormGroup = this.ligneCommandeFormService.createLigneCommandeFormGroup();

  compareCommande = (o1: ICommande | null, o2: ICommande | null): boolean => this.commandeService.compareCommande(o1, o2);

  compareProduit = (o1: IProduit | null, o2: IProduit | null): boolean => this.produitService.compareProduit(o1, o2);

  ngOnInit(): void {
    this.activatedRoute.data.subscribe(({ ligneCommande }) => {
      this.ligneCommande = ligneCommande;
      if (ligneCommande) {
        this.updateForm(ligneCommande);
      }

      this.loadRelationshipsOptions();
      this.setupQuotaTracking();
    });
  }

  ngOnDestroy(): void {
    this.destroy$.next();
    this.destroy$.complete();
  }

  previousState(): void {
    window.history.back();
  }

  save(): void {
    this.isSaving = true;
    const ligneCommande = this.ligneCommandeFormService.getLigneCommande(this.editForm);
    if (ligneCommande.id !== null) {
      this.subscribeToSaveResponse(this.ligneCommandeService.update(ligneCommande));
    } else {
      this.subscribeToSaveResponse(this.ligneCommandeService.create(ligneCommande));
    }
  }

  protected subscribeToSaveResponse(result: Observable<HttpResponse<ILigneCommande>>): void {
    result.pipe(finalize(() => this.onSaveFinalize())).subscribe({
      next: () => this.onSaveSuccess(),
      error: () => this.onSaveError(),
    });
  }

  protected onSaveSuccess(): void {
    this.previousState();
  }

  protected onSaveError(): void {
    // Api for inheritance.
  }

  protected onSaveFinalize(): void {
    this.isSaving = false;
  }

  protected updateForm(ligneCommande: ILigneCommande): void {
    this.ligneCommande = ligneCommande;
    this.ligneCommandeFormService.resetForm(this.editForm, ligneCommande);

    this.commandesSharedCollection = this.commandeService.addCommandeToCollectionIfMissing<ICommande>(
      this.commandesSharedCollection,
      ligneCommande.commande,
    );
    this.produitsSharedCollection = this.produitService.addProduitToCollectionIfMissing<IProduit>(
      this.produitsSharedCollection,
      ligneCommande.produit,
    );
  }

  protected loadRelationshipsOptions(): void {
    this.commandeService
      .query()
      .pipe(
        map((res: HttpResponse<ICommande[]>) => res.body ?? []),
        map((commandes: ICommande[]) =>
          this.commandeService.addCommandeToCollectionIfMissing<ICommande>(commandes, this.ligneCommande?.commande),
        ),
        takeUntil(this.destroy$)
      )
      .subscribe((commandes: ICommande[]) => {
        this.commandesSharedCollection = commandes;
      });

    this.produitService
      .query()
      .pipe(
        map((res: HttpResponse<IProduit[]>) => res.body ?? []),
        map((produits: IProduit[]) => 
          this.produitService.addProduitToCollectionIfMissing<IProduit>(produits, this.ligneCommande?.produit)
        ),
        takeUntil(this.destroy$)
      )
      .subscribe((produits: IProduit[]) => {
        this.produitsSharedCollection = produits;
      });
  }

  private setupQuotaTracking(): void {
    // S'abonner aux changements de la commande pour récupérer l'employé
    const commandeControl = this.editForm.get('commande');
    if (commandeControl) {
      // Cast the valueChanges to the correct type
      (commandeControl.valueChanges as Observable<ICommande | null>).pipe(
        takeUntil(this.destroy$),
        distinctUntilChanged(),
        switchMap((commande: ICommande | null) => {
          if (commande?.employee?.id) {
            return this.employeeService.find(commande.employee.id);
          }
          return of(null);
        })
      ).subscribe({
        next: (response) => {
          if (response?.body) {
            this.employe = response.body;
            this.quotaMensuel = this.employe.population?.quotaMensuel ?? null;
            this.calculerQuotaRestant();
          } else {
            this.employe = null;
            this.quotaMensuel = null;
            this.quotaRestant = null;
          }
        }
      });
    }

    // S'abonner aux changements de quantité et de produit
    combineLatest([
      this.editForm.get('quantite')?.valueChanges.pipe(distinctUntilChanged()) || of(null),
      this.editForm.get('produit')?.valueChanges.pipe(distinctUntilChanged()) || of(null)
    ]).pipe(
      takeUntil(this.destroy$),
      debounceTime(300) // Éviter les calculs trop fréquents
    ).subscribe(() => {
      this.calculerQuotaRestant();
    });
  }

  private calculerQuotaRestant(): void {
    if (!this.quotaMensuel) {
      this.quotaRestant = null;
      return;
    }

    // Récupérer la quantité et le prix unitaire du formulaire
    const quantite = this.editForm.get('quantite')?.value || 0;
    const produit = this.editForm.get('produit')?.value as IProduit | null;
    const prixUnitaire = produit?.prix || 0;
    
    // Calculer le coût total de la ligne de commande actuelle
    const coutLigneCommande = quantite * prixUnitaire;
    
    // Calculer le quota restant (quota mensuel - dépense mensuelle - coût actuel)
    // Ici, vous devriez ajouter la logique pour récupérer les dépenses mensuelles de l'employé
    // Pour l'instant, on suppose que depenseMensuelle est déjà calculée
    
    this.quotaRestant = this.quotaMensuel - this.depenseMensuelle - coutLigneCommande;
  }
}
