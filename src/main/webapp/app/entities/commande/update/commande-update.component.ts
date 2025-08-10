import { Component, OnInit } from '@angular/core';

import { HttpResponse } from '@angular/common/http';
import { ActivatedRoute, Router } from '@angular/router';
import { Observable } from 'rxjs';
import { FormArray, FormBuilder, FormControl, FormGroup, Validators, FormsModule, ReactiveFormsModule } from '@angular/forms';
import { Subject } from 'rxjs';
import { debounceTime, distinctUntilChanged, switchMap, finalize, tap, map } from 'rxjs/operators';
import { faBan, faSave, faPlus, faTrash, faEdit, faUser, faList, faArrowLeft } from '@fortawesome/free-solid-svg-icons';
import dayjs from 'dayjs/esm';
import { NgSelectModule } from '@ng-select/ng-select';

import { ICommande, NewCommande } from '../commande.model';
import { CommandeService } from '../service/commande.service';
import { IEmployee } from 'app/entities/employee/employee.model';
import { EmployeeService } from 'app/entities/employee/service/employee.service';
import { IProduit } from 'app/entities/produit/produit.model';
import { ProduitService } from 'app/entities/produit/service/produit.service';
import { JourFerieService } from 'app/entities/jour-ferie/service/jour-ferie.service';

import SharedModule from 'app/shared/shared.module';
import { FontAwesomeModule } from '@fortawesome/angular-fontawesome';

interface LigneCommandeFormGroup extends FormGroup {
  controls: {
    id: FormControl<number | null>;
    produit: FormControl<IProduit | null>;
    prix: FormControl<number | null>;
    quantite: FormControl<number>;
    montant: FormControl<number>;
  };
}

interface CommandeFormGroup extends FormGroup {
  controls: {
    id: FormControl<number | null>;
    matricule: FormControl<string | null>;
    lignes: FormArray<LigneCommandeFormGroup>;
    montantTotal: FormControl<number>;
    quotaInitial: FormControl<number | null>;
  };
}

@Component({
  selector: 'jhi-commande-update',
  templateUrl: './commande-update.component.html',
  styleUrls: ['./commande-update.component.scss'],
  standalone: true,
  imports: [SharedModule, FormsModule, ReactiveFormsModule, FontAwesomeModule, NgSelectModule]
})
export class CommandeUpdateComponent implements OnInit {
  saveErrorMessage: string | null = null;
  isSaving = false;
  faEdit = faEdit;
  faUser = faUser;
  faList = faList;
  faArrowLeft = faArrowLeft;
  commandeForm: CommandeFormGroup;
  
  // Gestion du quota
  selectedEmployee: IEmployee | null = null;
  quotaRestant: number | null = null;
  
  // UI State
  loadingEmployees = false;
  employees: IEmployee[] = [];
  produits: IProduit[] = [];
  employeeInput$ = new Subject<string>();
  
  // État des jours fériés
  isJourFerie = false;
  isNew = true;
  
  // Icons
  faBan = faBan;
  faSave = faSave;
  faPlus = faPlus;
  faTrash = faTrash;

  // Méthodes utilitaires
  isQuotaPositive(): boolean {
    return this.quotaRestant !== null && this.quotaRestant >= 0;
  }

  isQuotaNegative(): boolean {
    return this.quotaRestant !== null && this.quotaRestant < 0;
  }

  getQuotaDepassement(): number | null {
    return this.quotaRestant !== null && this.quotaRestant < 0 ? -this.quotaRestant : null;
  }

  getMaxQuantite(prix: number): number | null {
    if (this.quotaRestant === null || prix <= 0) {
      return null;
    }
    return Math.floor(this.quotaRestant / prix);
  }

  constructor(
    protected commandeService: CommandeService,
    protected employeeService: EmployeeService,
    protected produitService: ProduitService,
    protected jourFerieService: JourFerieService,
    protected activatedRoute: ActivatedRoute,
    private fb: FormBuilder,
    private router: Router
  ) {
    // Souscrire aux changements du formulaire pour mettre à jour le quota
    this.commandeForm = this.fb.group({
      id: new FormControl<number | null>(null),
      matricule: new FormControl<string | null>('', Validators.required),
      lignes: this.fb.array<LigneCommandeFormGroup>([]),
      montantTotal: new FormControl<number>({ value: 0, disabled: true }),
      quotaInitial: new FormControl<number | null>(null)
    }) as CommandeFormGroup;
  }


  

  // Mettre à jour le montant d'une ligne avec validation du quota
  updateLigneMontant(index: number): void {
    const ligne = this.lignes.at(index);
    const quantite = ligne.get('quantite')?.value || 0;
    const prix = ligne.get('prix')?.value || 0;
    
    // Calculer le montant total de la ligne
    const montant = quantite * prix;
    
    // Vérifier si la quantité dépasse le quota restant
    if (this.quotaRestant !== null && montant > this.quotaRestant) {
      // Calculer la quantité maximale possible
      const maxQuantite = Math.floor(this.quotaRestant / prix);
      
      // Si le prix est trop élevé pour le quota restant
      if (maxQuantite === 0) {
        ligne.setErrors({ quotaExceeded: true });
        ligne.patchValue({
          quantite: 0,
          montant: 0
        }, { emitEvent: false });
      } else {
        // Réduire la quantité à la valeur maximale possible
        ligne.patchValue({
          quantite: maxQuantite,
          montant: maxQuantite * prix
        }, { emitEvent: false });
      }
    } else {
      // Réinitialiser l'erreur si elle existait
      ligne.setErrors(null);
      // Mettre à jour le montant de la ligne
      ligne.patchValue({
        montant: montant
      }, { emitEvent: false });
    }
    
    // Mettre à jour le montant total et le quota
    this.updateMontantTotal();
  }

  // Mettre à jour le montant total de la commande
  private updateMontantTotal(): void {
    const montantTotal = this.calculateMontantTotal();
    this.commandeForm.patchValue({ montantTotal }, { emitEvent: false });
    this.updateQuotaRestant();
  }

  // Calculer le montant total de la commande
  public calculateMontantTotal(): number {
    return this.lignes.controls.reduce((total: number, ligne) => {
      const quantite = ligne.get('quantite')?.value || 0;
      const prix = ligne.get('prix')?.value || 0;
      const montant = quantite * prix;
      
      // Mettre à jour le montant de la ligne si nécessaire
      if (ligne.get('montant')?.value !== montant) {
        ligne.get('montant')?.setValue(montant, { emitEvent: false });
      }
      
      return total + montant;
    }, 0);
  }
  
  // Mettre à jour le quota restant en fonction de la commande en cours
  updateQuotaRestant(): void {
    if (!this.selectedEmployee?.quotaMensuel) {
      this.quotaRestant = null;
      this.commandeForm.patchValue({ quotaInitial: null }, { emitEvent: false });
      return;
    }
    
    // Récupérer le montant total de la commande
    const montantCommande = this.calculateMontantTotal();
    
    // Calculer le quota restant
    this.quotaRestant = this.selectedEmployee.quotaMensuel - montantCommande;
    
    // Mettre à jour le quota initial si nécessaire
    if (this.commandeForm.get('quotaInitial')?.value !== this.selectedEmployee.quotaMensuel) {
      this.commandeForm.patchValue({ quotaInitial: this.selectedEmployee.quotaMensuel }, { emitEvent: false });
    }
  }

  // Lorsqu'un employé est sélectionné
  onEmployeeSelect(employee: IEmployee): void {
    this.selectedEmployee = employee;
    this.updateQuotaRestant();
    
    // Mettre à jour le quota initial
    this.commandeForm.patchValue({ quotaInitial: employee.quotaMensuel }, { emitEvent: false });
  }

  ngOnInit(): void {
    // Vérifier si c'est une nouvelle commande ou une édition
    this.activatedRoute.params.subscribe(params => {
      const id = params['id'];
      this.isNew = !id;
      
      if (id) {
        // Charger la commande existante
        this.load(parseInt(id, 10));
      } else {
        // Initialiser une nouvelle commande
        this.initializeNewCommande();
        // Vérifier si aujourd'hui est un jour férié
        this.checkIfTodayIsHoliday();
      }
    });
    
    // Charger les employés et les produits
    this.loadEmployees();
    this.setupEmployeeSearch();
    this.loadProduits();
  }
  
  /**
   * Charge une commande existante
   * @param id ID de la commande à charger
   */
  private load(id: number): void {
    this.commandeService.find(id).subscribe({
      next: (res: HttpResponse<ICommande>) => {
        this.updateForm(res.body);
      },
      error: (error) => {
        console.error('Erreur lors du chargement de la commande:', error);
        this.saveErrorMessage = 'Erreur lors du chargement de la commande. Veuillez réessayer.';
      }
    });
  }
  
  /**
   * Initialise une nouvelle commande
   */
  private initializeNewCommande(): void {
    this.commandeForm.reset({
      id: null,
      matricule: '',
      montantTotal: 0,
      quotaInitial: null
    });
    
    // Vider les lignes existantes et en ajouter une nouvelle
    while (this.lignes.length) {
      this.lignes.removeAt(0);
    }
    this.addLigne();
  }
  
  /**
   * Vérifie si aujourd'hui est un jour férié
   */
  private checkIfTodayIsHoliday(): void {
    this.jourFerieService.isTodayHoliday().subscribe({
      next: (isHoliday: boolean) => {
        this.isJourFerie = isHoliday;
        if (isHoliday) {
          this.saveErrorMessage = '🚫 Aujourd\'hui est un jour férié. La création de commande est désactivée.';
          // Désactiver le formulaire si c'est un jour férié
          this.commandeForm.disable();
        } else {
          // Réactiver le formulaire si ce n'est pas un jour férié
          this.commandeForm.enable();
          this.saveErrorMessage = null;
        }
      },
      error: (error) => {
        console.error('Erreur lors de la vérification des jours fériés:', error);
        // En cas d'erreur, on laisse la possibilité de créer une commande
        this.isJourFerie = false;
        this.commandeForm.enable();
        this.saveErrorMessage = null;
      }
    });
  }

  /**
   * Charge les employés avec possibilité de recherche
   */

  loadEmployees(search?: string): void {
    this.loadingEmployees = true;
    const req = search 
      ? this.employeeService.search({ 
          query: search, 
          page: 0, 
          size: 20, 
          sort: ['id,asc'] 
        })
      : this.employeeService.query();
      
    req.pipe(finalize(() => this.loadingEmployees = false))
      .subscribe({
        next: (res: HttpResponse<IEmployee[]>) => {
          this.employees = res.body ?? [];
        },
        error: () => {
          this.employees = [];
        },
      });
  }
  
  setupEmployeeSearch(): void {
    this.employeeInput$
      .pipe(
        debounceTime(300),
        distinctUntilChanged(),
        tap(() => (this.loadingEmployees = true)),
        switchMap(term => this.employeeService.search({ query: term, page: 0, size: 10, sort: ['id,asc'] }).pipe(
          map((res: HttpResponse<IEmployee[]>) => res.body || []),
          finalize(() => (this.loadingEmployees = false))
        ))
      )
      .subscribe(employees => {
        this.employees = employees;
      });
      
    // Mettre à jour le quota quand l'employé change
    this.commandeForm.get('matricule')?.valueChanges.subscribe(matricule => {
      if (matricule) {
        this.employeeService.query({
          'matricule.equals': matricule,
          size: 1
        }).subscribe({
          next: (res: HttpResponse<IEmployee[]>) => {
            this.selectedEmployee = res.body?.[0] || null;
            if (this.selectedEmployee) {
              this.updateQuotaRestant();
            }
          },
          error: () => {
            this.selectedEmployee = null;
            this.quotaRestant = null;
          }
        });
      } else {
        this.selectedEmployee = null;
        this.quotaRestant = null;
      }
    });
  }

  onEmployeeSearch(event: { term: string; items: any[] }): void {
    // Emit the search term to the subject to trigger the search
    this.employeeInput$.next(event.term);
  }

  loadProduits(): void {
    this.produitService.query().subscribe({
      next: (res: HttpResponse<IProduit[]>) => {
        this.produits = res.body || [];
      },
      error: () => {
        this.produits = [];
      }
    });
  }

  get lignes(): FormArray<LigneCommandeFormGroup> {
    return this.commandeForm.get('lignes') as FormArray<LigneCommandeFormGroup>;
  }

  /**
   * Ajoute une nouvelle ligne de commande
   */
  addLigne(ligneData: any = {}): void {
    const ligne = this.fb.group({
      id: new FormControl<number | null>(ligneData.id || null),
      produit: new FormControl<IProduit | null>(ligneData.produit || null, Validators.required),
      prix: new FormControl<number | null>(ligneData.prix || 0, [Validators.required, Validators.min(0.01)]),
      quantite: new FormControl<number>(ligneData.quantite || 1, [Validators.required, Validators.min(1)]),
      montant: new FormControl<number>({ value: ligneData.montant || 0, disabled: true })
    }) as unknown as LigneCommandeFormGroup;

    // S'abonner aux changements de valeur pour mettre à jour les montants
    ligne.valueChanges.subscribe(() => this.updateMontants());
    
    // Ajouter la nouvelle ligne au tableau
    this.lignes.push(ligne);
    
    // Mettre à jour les montants après l'ajout de la nouvelle ligne
    this.updateMontants();
    
    // Mettre à jour le quota quand une nouvelle ligne est ajoutée
    this.updateQuotaRestant();
  }

  removeLigne(index: number): void {
    if (this.lignes.length > 1) {
      this.lignes.removeAt(index);
      this.updateMontants();
    } else {
      // If it's the last line, just reset it instead of removing
      this.lignes.at(0).reset({
        produit: null,
        prix: 0,
        quantite: 1,
        montant: 0
      });
      this.updateMontants();
    }
  }

  /**
   * Met à jour les montants des lignes et le montant total
   */
  updateMontants(): void {
    // Mettre à jour le montant de chaque ligne
    this.lignes.controls.forEach(ligne => {
      const prix = ligne.get('prix')?.value || 0;
      const quantite = ligne.get('quantite')?.value || 0;
      const montant = Math.round((prix * quantite + Number.EPSILON) * 100) / 100; // Arrondi à 2 décimales
      
      // Mettre à jour le montant de la ligne sans déclencher d'événement pour éviter les boucles infinies
      ligne.get('montant')?.setValue(montant, { emitEvent: false });
    });
    
    // Mettre à jour le montant total du formulaire
    const total = this.calculateMontantTotal();
    const montantTotalControl = this.commandeForm.get('montantTotal');
    if (montantTotalControl) {
      montantTotalControl.setValue(total, { emitEvent: false });
    }
  }

  previousState(): void {
    window.history.back();
  }

  save(): void {
    if (this.isJourFerie && this.isNew) {
      this.saveErrorMessage = '🚫 Aujourd\'hui est un jour férié. La création de commande est désactivée.';
      return;
    }
    
    if (this.commandeForm.invalid) {
      // Mark all form controls as touched to show validation messages
      Object.values(this.commandeForm.controls).forEach(control => {
        control.markAsTouched();
      });
      
      // Also mark all line items as touched
      this.lignes.controls.forEach(control => {
        Object.values(control.controls).forEach(ctrl => {
          ctrl.markAsTouched();
        });
      });
      return;
    }

    // Vérifier le quota avant de sauvegarder
    if (this.quotaRestant !== null && this.quotaRestant < 0) {
      const confirmMessage = `Attention ! Le quota mensuel sera dépassé de ${-this.quotaRestant} MRO.\n\n` +
                         `Voulez-vous tout de même enregistrer cette commande ?`;
      
      if (!confirm(confirmMessage)) {
        return;
      }
    }

    // Check if at least one line has a product selected
    const hasValidLines = this.lignes.controls.some(line => 
      line.get('produit')?.value && line.get('quantite')?.value > 0
    );

    if (!hasValidLines) {
      // Show error or alert
      alert('Veuillez ajouter au moins un produit à la commande');
      return;
    }

    this.isSaving = true;
    const commande = this.createFromForm();
    
    if (commande.id !== undefined && commande.id !== null) {
      this.subscribeToSaveResponse(this.commandeService.update(commande));
    } else {
      this.subscribeToSaveResponse(this.commandeService.create(commande));
    }
  }

  protected subscribeToSaveResponse(result: Observable<HttpResponse<ICommande>>): void {
    result.pipe(finalize(() => this.onSaveFinalize())).subscribe({
      next: () => this.onSaveSuccess(),
      error: (err) => this.onSaveError(err)
    });
  }

  protected onSaveSuccess(): void {
    this.previousState();
  }

  protected onSaveError(error: any): void {
    // Log the complete error object for debugging
    console.group('Error saving commande');
    console.error('Error object:', error);
    console.error('HTTP Status:', error.status, error.statusText);
    console.error('URL:', error.url);
    
    let errorMessage = "Une erreur est survenue lors de l'enregistrement de la commande.";
    let isJourFerie = false;
    
    if (error.error) {
      console.error('Error response body:', JSON.stringify(error.error, null, 2));
      
      // Handle validation errors (400 Bad Request)
      if (error.status === 400) {
        // Handle Spring Validation Errors
        if (error.error.type === 'https://www.jhipster.tech/problem/constraint-violation') {
          const violations = error.error.violations || [];
          if (violations.length > 0) {
            const errorMessages = violations.map((v: any) => 
              `- ${v.field}: ${v.message}`
            );
            errorMessage = 'Erreurs de validation :\n' + errorMessages.join('\n');
          }
        } 
        // Handle field errors from Spring
        else if (error.error.fieldErrors) {
          const fieldErrors = error.error.fieldErrors;
          const errorMessages = [];
          
          for (const field in fieldErrors) {
            if (fieldErrors.hasOwnProperty(field)) {
              const fieldError = fieldErrors[field];
              errorMessages.push(`- ${field}: ${fieldError}`);
            }
          }
          
          if (errorMessages.length > 0) {
            errorMessage = 'Erreurs de validation :\n' + errorMessages.join('\n');
          }
        } 
        // Handle other error messages
        else if (error.error.detail) {
          errorMessage = error.error.detail;
        } else if (error.error.message) {
          errorMessage = error.error.message;
        } else if (error.error.title) {
          errorMessage = error.error.title;
        } else {
          errorMessage = 'Données invalides. Veuillez vérifier les informations saisies.';
        }
      }
      
      // Handle public holiday errors
      if (error.error.errorKey === 'jourferie' ||
          (error.error.detail && (error.error.detail.includes('jour férié') || error.error.detail.includes('désactivée')))) {
        isJourFerie = true;
        errorMessage = '🚫 Aujourd’hui est un jour férié. La création de commande est désactivée.';
      } else if (error.error.title && !isJourFerie) {
        errorMessage = error.error.title;
      }
    }
    
    // Handle HTTP status codes
    if (!isJourFerie) {
      if (error.status === 400 && errorMessage === "Une erreur est survenue lors de l'enregistrement de la commande.") {
        errorMessage = 'Données invalides. Veuillez vérifier que tous les champs requis sont remplis correctement.';
      } else if (error.status === 409) {
        errorMessage = 'Un conflit est survenu. Cette commande a peut-être été modifiée par quelqu\'un d\'autre.';
      } else if (error.status === 0) {
        errorMessage = 'Impossible de se connecter au serveur. Veuillez vérifier votre connexion internet.';
      } else if (error.status === 500) {
        errorMessage = 'Une erreur interne du serveur est survenue. Veuillez réessayer plus tard.';
      }
    }
    
    // Ensure error message is not too long
    if (errorMessage.length > 500) {
      errorMessage = errorMessage.substring(0, 500) + '...';
    }
    
    console.error('Final error message:', errorMessage);
    console.groupEnd();
    
    // Assign the error message to the component property to display it in the template
    this.saveErrorMessage = errorMessage;
    
    this.saveErrorMessage = errorMessage;
  }

  protected onSaveFinalize(): void {
    this.isSaving = false;
  }

  protected updateForm(commande: ICommande | null): void {
    if (!commande) {
      // If no commande is provided, initialize with default values
      this.commandeForm.patchValue({
        id: null,
        matricule: '',
        montantTotal: 0
      });
      // Add a default empty line for new commande
      this.addLigne();
    } else {
      this.commandeForm.patchValue({
        id: commande.id,
        matricule: commande.employee?.id || '',
        montantTotal: commande.montantTotal || 0
      });
      
      // Charger les informations complètes de l'employé pour le quota
      if (commande.employee?.id) {
        this.employeeService.find(commande.employee.id).subscribe({
          next: (res: HttpResponse<IEmployee>) => {
            this.selectedEmployee = res.body;
            this.updateQuotaRestant();
          },
          error: () => {
            this.selectedEmployee = null;
            this.quotaRestant = null;
          }
        });
      }
      
      // Clear existing lines
      while (this.lignes.length) {
        this.lignes.removeAt(0);
      }
      
      // Add lines from commande if they exist
      const commandeWithLines = commande as any; // Temporary type assertion
      if (commandeWithLines.ligneCommandes && commandeWithLines.ligneCommandes.length > 0) {
        commandeWithLines.ligneCommandes.forEach((ligne: any) => this.addLigne(ligne));
      } else {
        // Add a default empty line
        this.addLigne();
      }
    }
  }

  protected createFromForm(): ICommande | NewCommande {
    const lignes = this.lignes.controls.map(ligne => ({
      id: ligne.get('id')?.value || null,
      produitId: ligne.get('produit')?.value?.id || null,
      produit: ligne.get('produit')?.value ? { id: ligne.get('produit')?.value.id } : null,
      prixUnitaire: ligne.get('prix')?.value || 0,
      quantite: ligne.get('quantite')?.value || 1,
      montantLigne: ligne.get('montant')?.value || 0
    }));

    const montantTotal = this.calculateMontantTotal();
    
    // Get the selected employee
    const employeeId = parseInt(this.commandeForm.get('matricule')?.value || '0', 10);
    
    const commandeValue: any = {
      id: this.commandeForm.get('id')?.value,
      employee: this.selectedEmployee || { id: employeeId },
      montantTotal,
      dateCommande: dayjs(),
      numeroCommande: 'CMD-' + new Date().getTime(),
      lignes
    };

    return commandeValue.id ? commandeValue : { ...commandeValue, id: null };
  }

  /**
   * Compare function for product objects in the select dropdown
   */
  compareProduits(p1: IProduit | null, p2: IProduit | null): boolean {
    return p1 && p2 ? p1.id === p2.id : p1 === p2;
  }



  /**
   * Gère la sélection d'un produit dans une ligne de commande
   */
  onProduitSelect(selectedProduit: IProduit | null, index: number): void {
    if (selectedProduit) {
      const ligne = this.lignes.at(index);
      // Mettre à jour le prix unitaire avec le prix du produit sélectionné
      ligne.patchValue({
        prix: selectedProduit.prix || 0,
        quantite: 1 // Réinitialiser la quantité à 1 lors du changement de produit
      }, { emitEvent: false });
      
      // Mettre à jour les montants
      this.updateMontants();
    }
  }
}
