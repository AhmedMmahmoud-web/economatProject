import { TestBed } from '@angular/core/testing';

import { sampleWithNewData, sampleWithRequiredData } from '../groupe-employe.test-samples';

import { GroupeEmployeFormService } from './groupe-employe-form.service';

describe('GroupeEmploye Form Service', () => {
  let service: GroupeEmployeFormService;

  beforeEach(() => {
    TestBed.configureTestingModule({});
    service = TestBed.inject(GroupeEmployeFormService);
  });

  describe('Service methods', () => {
    describe('createGroupeEmployeFormGroup', () => {
      it('should create a new form with FormControl', () => {
        const formGroup = service.createGroupeEmployeFormGroup();

        expect(formGroup.controls).toEqual(
          expect.objectContaining({
            id: expect.any(Object),
            nom: expect.any(Object),
            description: expect.any(Object),
            ordreDistribution: expect.any(Object),
          }),
        );
      });

      it('passing IGroupeEmploye should create a new form with FormGroup', () => {
        const formGroup = service.createGroupeEmployeFormGroup(sampleWithRequiredData);

        expect(formGroup.controls).toEqual(
          expect.objectContaining({
            id: expect.any(Object),
            nom: expect.any(Object),
            description: expect.any(Object),
            ordreDistribution: expect.any(Object),
          }),
        );
      });
    });

    describe('getGroupeEmploye', () => {
      it('should return NewGroupeEmploye for default GroupeEmploye initial value', () => {
        const formGroup = service.createGroupeEmployeFormGroup(sampleWithNewData);

        const groupeEmploye = service.getGroupeEmploye(formGroup) as any;

        expect(groupeEmploye).toMatchObject(sampleWithNewData);
      });

      it('should return NewGroupeEmploye for empty GroupeEmploye initial value', () => {
        const formGroup = service.createGroupeEmployeFormGroup();

        const groupeEmploye = service.getGroupeEmploye(formGroup) as any;

        expect(groupeEmploye).toMatchObject({});
      });

      it('should return IGroupeEmploye', () => {
        const formGroup = service.createGroupeEmployeFormGroup(sampleWithRequiredData);

        const groupeEmploye = service.getGroupeEmploye(formGroup) as any;

        expect(groupeEmploye).toMatchObject(sampleWithRequiredData);
      });
    });

    describe('resetForm', () => {
      it('passing IGroupeEmploye should not enable id FormControl', () => {
        const formGroup = service.createGroupeEmployeFormGroup();
        expect(formGroup.controls.id.disabled).toBe(true);

        service.resetForm(formGroup, sampleWithRequiredData);

        expect(formGroup.controls.id.disabled).toBe(true);
      });

      it('passing NewGroupeEmploye should disable id FormControl', () => {
        const formGroup = service.createGroupeEmployeFormGroup(sampleWithRequiredData);
        expect(formGroup.controls.id.disabled).toBe(true);

        service.resetForm(formGroup, { id: null });

        expect(formGroup.controls.id.disabled).toBe(true);
      });
    });
  });
});
