import { ComponentFixture, TestBed } from '@angular/core/testing';
import { HttpResponse, provideHttpClient } from '@angular/common/http';
import { FormBuilder } from '@angular/forms';
import { ActivatedRoute } from '@angular/router';
import { Subject, from, of } from 'rxjs';

import { JourOuvrableService } from '../service/jour-ouvrable.service';
import { IJourOuvrable } from '../jour-ouvrable.model';
import { JourOuvrableFormService } from './jour-ouvrable-form.service';

import { JourOuvrableUpdateComponent } from './jour-ouvrable-update.component';

describe('JourOuvrable Management Update Component', () => {
  let comp: JourOuvrableUpdateComponent;
  let fixture: ComponentFixture<JourOuvrableUpdateComponent>;
  let activatedRoute: ActivatedRoute;
  let jourOuvrableFormService: JourOuvrableFormService;
  let jourOuvrableService: JourOuvrableService;

  beforeEach(() => {
    TestBed.configureTestingModule({
      imports: [JourOuvrableUpdateComponent],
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
      .overrideTemplate(JourOuvrableUpdateComponent, '')
      .compileComponents();

    fixture = TestBed.createComponent(JourOuvrableUpdateComponent);
    activatedRoute = TestBed.inject(ActivatedRoute);
    jourOuvrableFormService = TestBed.inject(JourOuvrableFormService);
    jourOuvrableService = TestBed.inject(JourOuvrableService);

    comp = fixture.componentInstance;
  });

  describe('ngOnInit', () => {
    it('should update editForm', () => {
      const jourOuvrable: IJourOuvrable = { id: 18658 };

      activatedRoute.data = of({ jourOuvrable });
      comp.ngOnInit();

      expect(comp.jourOuvrable).toEqual(jourOuvrable);
    });
  });

  describe('save', () => {
    it('should call update service on save for existing entity', () => {
      // GIVEN
      const saveSubject = new Subject<HttpResponse<IJourOuvrable>>();
      const jourOuvrable = { id: 27359 };
      jest.spyOn(jourOuvrableFormService, 'getJourOuvrable').mockReturnValue(jourOuvrable);
      jest.spyOn(jourOuvrableService, 'update').mockReturnValue(saveSubject);
      jest.spyOn(comp, 'previousState');
      activatedRoute.data = of({ jourOuvrable });
      comp.ngOnInit();

      // WHEN
      comp.save();
      expect(comp.isSaving).toEqual(true);
      saveSubject.next(new HttpResponse({ body: jourOuvrable }));
      saveSubject.complete();

      // THEN
      expect(jourOuvrableFormService.getJourOuvrable).toHaveBeenCalled();
      expect(comp.previousState).toHaveBeenCalled();
      expect(jourOuvrableService.update).toHaveBeenCalledWith(expect.objectContaining(jourOuvrable));
      expect(comp.isSaving).toEqual(false);
    });

    it('should call create service on save for new entity', () => {
      // GIVEN
      const saveSubject = new Subject<HttpResponse<IJourOuvrable>>();
      const jourOuvrable = { id: 27359 };
      jest.spyOn(jourOuvrableFormService, 'getJourOuvrable').mockReturnValue({ id: null });
      jest.spyOn(jourOuvrableService, 'create').mockReturnValue(saveSubject);
      jest.spyOn(comp, 'previousState');
      activatedRoute.data = of({ jourOuvrable: null });
      comp.ngOnInit();

      // WHEN
      comp.save();
      expect(comp.isSaving).toEqual(true);
      saveSubject.next(new HttpResponse({ body: jourOuvrable }));
      saveSubject.complete();

      // THEN
      expect(jourOuvrableFormService.getJourOuvrable).toHaveBeenCalled();
      expect(jourOuvrableService.create).toHaveBeenCalled();
      expect(comp.isSaving).toEqual(false);
      expect(comp.previousState).toHaveBeenCalled();
    });

    it('should set isSaving to false on error', () => {
      // GIVEN
      const saveSubject = new Subject<HttpResponse<IJourOuvrable>>();
      const jourOuvrable = { id: 27359 };
      jest.spyOn(jourOuvrableService, 'update').mockReturnValue(saveSubject);
      jest.spyOn(comp, 'previousState');
      activatedRoute.data = of({ jourOuvrable });
      comp.ngOnInit();

      // WHEN
      comp.save();
      expect(comp.isSaving).toEqual(true);
      saveSubject.error('This is an error!');

      // THEN
      expect(jourOuvrableService.update).toHaveBeenCalled();
      expect(comp.isSaving).toEqual(false);
      expect(comp.previousState).not.toHaveBeenCalled();
    });
  });
});
