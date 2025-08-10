import { ComponentFixture, TestBed } from '@angular/core/testing';
import { HttpResponse, provideHttpClient } from '@angular/common/http';
import { FormBuilder } from '@angular/forms';
import { ActivatedRoute } from '@angular/router';
import { Subject, from, of } from 'rxjs';

import { ICommande } from 'app/entities/commande/commande.model';
import { CommandeService } from 'app/entities/commande/service/commande.service';
import { IProduit } from 'app/entities/produit/produit.model';
import { ProduitService } from 'app/entities/produit/service/produit.service';
import { ILigneCommande } from '../ligne-commande.model';
import { LigneCommandeService } from '../service/ligne-commande.service';
import { LigneCommandeFormService } from './ligne-commande-form.service';

import { LigneCommandeUpdateComponent } from './ligne-commande-update.component';

describe('LigneCommande Management Update Component', () => {
  let comp: LigneCommandeUpdateComponent;
  let fixture: ComponentFixture<LigneCommandeUpdateComponent>;
  let activatedRoute: ActivatedRoute;
  let ligneCommandeFormService: LigneCommandeFormService;
  let ligneCommandeService: LigneCommandeService;
  let commandeService: CommandeService;
  let produitService: ProduitService;

  beforeEach(() => {
    TestBed.configureTestingModule({
      imports: [LigneCommandeUpdateComponent],
      providers: [
        provideHttpClient(),
        FormBuilder,
        {
          provide: ActivatedRoute,
          useValue: {
            params: from([{}]),
          },
        },
      ],
    })
      .overrideTemplate(LigneCommandeUpdateComponent, '')
      .compileComponents();

    fixture = TestBed.createComponent(LigneCommandeUpdateComponent);
    activatedRoute = TestBed.inject(ActivatedRoute);
    ligneCommandeFormService = TestBed.inject(LigneCommandeFormService);
    ligneCommandeService = TestBed.inject(LigneCommandeService);
    commandeService = TestBed.inject(CommandeService);
    produitService = TestBed.inject(ProduitService);

    comp = fixture.componentInstance;
  });

  describe('ngOnInit', () => {
    it('should call Commande query and add missing value', () => {
      const ligneCommande: ILigneCommande = { id: 4281 };
      const commande: ICommande = { id: 10216 };
      ligneCommande.commande = commande;

      const commandeCollection: ICommande[] = [{ id: 10216 }];
      jest.spyOn(commandeService, 'query').mockReturnValue(of(new HttpResponse({ body: commandeCollection })));
      const additionalCommandes = [commande];
      const expectedCollection: ICommande[] = [...additionalCommandes, ...commandeCollection];
      jest.spyOn(commandeService, 'addCommandeToCollectionIfMissing').mockReturnValue(expectedCollection);

      activatedRoute.data = of({ ligneCommande });
      comp.ngOnInit();

      expect(commandeService.query).toHaveBeenCalled();
      expect(commandeService.addCommandeToCollectionIfMissing).toHaveBeenCalledWith(
        commandeCollection,
        ...additionalCommandes.map(expect.objectContaining),
      );
      expect(comp.commandesSharedCollection).toEqual(expectedCollection);
    });

    it('should call Produit query and add missing value', () => {
      const ligneCommande: ILigneCommande = { id: 4281 };
      const produit: IProduit = { id: 28529 };
      ligneCommande.produit = produit;

      const produitCollection: IProduit[] = [{ id: 28529 }];
      jest.spyOn(produitService, 'query').mockReturnValue(of(new HttpResponse({ body: produitCollection })));
      const additionalProduits = [produit];
      const expectedCollection: IProduit[] = [...additionalProduits, ...produitCollection];
      jest.spyOn(produitService, 'addProduitToCollectionIfMissing').mockReturnValue(expectedCollection);

      activatedRoute.data = of({ ligneCommande });
      comp.ngOnInit();

      expect(produitService.query).toHaveBeenCalled();
      expect(produitService.addProduitToCollectionIfMissing).toHaveBeenCalledWith(
        produitCollection,
        ...additionalProduits.map(expect.objectContaining),
      );
      expect(comp.produitsSharedCollection).toEqual(expectedCollection);
    });

    it('should update editForm', () => {
      const ligneCommande: ILigneCommande = { id: 4281 };
      const commande: ICommande = { id: 10216 };
      ligneCommande.commande = commande;
      const produit: IProduit = { id: 28529 };
      ligneCommande.produit = produit;

      activatedRoute.data = of({ ligneCommande });
      comp.ngOnInit();

      expect(comp.commandesSharedCollection).toContainEqual(commande);
      expect(comp.produitsSharedCollection).toContainEqual(produit);
      expect(comp.ligneCommande).toEqual(ligneCommande);
    });
  });

  describe('save', () => {
    it('should call update service on save for existing entity', () => {
      // GIVEN
      const saveSubject = new Subject<HttpResponse<ILigneCommande>>();
      const ligneCommande = { id: 21869 };
      jest.spyOn(ligneCommandeFormService, 'getLigneCommande').mockReturnValue(ligneCommande);
      jest.spyOn(ligneCommandeService, 'update').mockReturnValue(saveSubject);
      jest.spyOn(comp, 'previousState');
      activatedRoute.data = of({ ligneCommande });
      comp.ngOnInit();

      // WHEN
      comp.save();
      expect(comp.isSaving).toEqual(true);
      saveSubject.next(new HttpResponse({ body: ligneCommande }));
      saveSubject.complete();

      // THEN
      expect(ligneCommandeFormService.getLigneCommande).toHaveBeenCalled();
      expect(comp.previousState).toHaveBeenCalled();
      expect(ligneCommandeService.update).toHaveBeenCalledWith(expect.objectContaining(ligneCommande));
      expect(comp.isSaving).toEqual(false);
    });

    it('should call create service on save for new entity', () => {
      // GIVEN
      const saveSubject = new Subject<HttpResponse<ILigneCommande>>();
      const ligneCommande = { id: 21869 };
      jest.spyOn(ligneCommandeFormService, 'getLigneCommande').mockReturnValue({ id: null });
      jest.spyOn(ligneCommandeService, 'create').mockReturnValue(saveSubject);
      jest.spyOn(comp, 'previousState');
      activatedRoute.data = of({ ligneCommande: null });
      comp.ngOnInit();

      // WHEN
      comp.save();
      expect(comp.isSaving).toEqual(true);
      saveSubject.next(new HttpResponse({ body: ligneCommande }));
      saveSubject.complete();

      // THEN
      expect(ligneCommandeFormService.getLigneCommande).toHaveBeenCalled();
      expect(ligneCommandeService.create).toHaveBeenCalled();
      expect(comp.isSaving).toEqual(false);
      expect(comp.previousState).toHaveBeenCalled();
    });

    it('should set isSaving to false on error', () => {
      // GIVEN
      const saveSubject = new Subject<HttpResponse<ILigneCommande>>();
      const ligneCommande = { id: 21869 };
      jest.spyOn(ligneCommandeService, 'update').mockReturnValue(saveSubject);
      jest.spyOn(comp, 'previousState');
      activatedRoute.data = of({ ligneCommande });
      comp.ngOnInit();

      // WHEN
      comp.save();
      expect(comp.isSaving).toEqual(true);
      saveSubject.error('This is an error!');

      // THEN
      expect(ligneCommandeService.update).toHaveBeenCalled();
      expect(comp.isSaving).toEqual(false);
      expect(comp.previousState).not.toHaveBeenCalled();
    });
  });

  describe('Compare relationships', () => {
    describe('compareCommande', () => {
      it('should forward to commandeService', () => {
        const entity = { id: 10216 };
        const entity2 = { id: 15466 };
        jest.spyOn(commandeService, 'compareCommande');
        comp.compareCommande(entity, entity2);
        expect(commandeService.compareCommande).toHaveBeenCalledWith(entity, entity2);
      });
    });

    describe('compareProduit', () => {
      it('should forward to produitService', () => {
        const entity = { id: 28529 };
        const entity2 = { id: 21239 };
        jest.spyOn(produitService, 'compareProduit');
        comp.compareProduit(entity, entity2);
        expect(produitService.compareProduit).toHaveBeenCalledWith(entity, entity2);
      });
    });
  });
});
