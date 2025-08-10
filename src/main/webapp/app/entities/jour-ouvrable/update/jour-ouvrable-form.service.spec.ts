import { TestBed } from '@angular/core/testing';

import { sampleWithNewData, sampleWithRequiredData } from '../jour-ouvrable.test-samples';

import { JourOuvrableFormService } from './jour-ouvrable-form.service';

describe('JourOuvrable Form Service', () => {
  let service: JourOuvrableFormService;

  beforeEach(() => {
    TestBed.configureTestingModule({});
    service = TestBed.inject(JourOuvrableFormService);
  });

  describe('Service methods', () => {
    describe('createJourOuvrableFormGroup', () => {
      it('should create a new form with FormControl', () => {
        const formGroup = service.createJourOuvrableFormGroup();

        expect(formGroup.controls).toEqual(
          expect.objectContaining({
            id: expect.any(Object),
            mois: expect.any(Object),
            annee: expect.any(Object),
            joursOuvrables: expect.any(Object),
            date: expect.any(Object),
          }),
        );
      });

      it('passing IJourOuvrable should create a new form with FormGroup', () => {
        const formGroup = service.createJourOuvrableFormGroup(sampleWithRequiredData);

        expect(formGroup.controls).toEqual(
          expect.objectContaining({
            id: expect.any(Object),
            mois: expect.any(Object),
            annee: expect.any(Object),
            joursOuvrables: expect.any(Object),
            date: expect.any(Object),
          }),
        );
      });
    });

    describe('getJourOuvrable', () => {
      it('should return NewJourOuvrable for default JourOuvrable initial value', () => {
        const formGroup = service.createJourOuvrableFormGroup(sampleWithNewData);

        const jourOuvrable = service.getJourOuvrable(formGroup) as any;

        expect(jourOuvrable).toMatchObject(sampleWithNewData);
      });

      it('should return NewJourOuvrable for empty JourOuvrable initial value', () => {
        const formGroup = service.createJourOuvrableFormGroup();

        const jourOuvrable = service.getJourOuvrable(formGroup) as any;

        expect(jourOuvrable).toMatchObject({});
      });

      it('should return IJourOuvrable', () => {
        const formGroup = service.createJourOuvrableFormGroup(sampleWithRequiredData);

        const jourOuvrable = service.getJourOuvrable(formGroup) as any;

        expect(jourOuvrable).toMatchObject(sampleWithRequiredData);
      });
    });

    describe('resetForm', () => {
      it('passing IJourOuvrable should not enable id FormControl', () => {
        const formGroup = service.createJourOuvrableFormGroup();
        expect(formGroup.controls.id.disabled).toBe(true);

        service.resetForm(formGroup, sampleWithRequiredData);

        expect(formGroup.controls.id.disabled).toBe(true);
      });

      it('passing NewJourOuvrable should disable id FormControl', () => {
        const formGroup = service.createJourOuvrableFormGroup(sampleWithRequiredData);
        expect(formGroup.controls.id.disabled).toBe(true);

        service.resetForm(formGroup, { id: null });

        expect(formGroup.controls.id.disabled).toBe(true);
      });
    });
  });
});
