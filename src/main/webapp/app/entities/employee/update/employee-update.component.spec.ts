import { ComponentFixture, TestBed } from '@angular/core/testing';
import { HttpResponse, provideHttpClient } from '@angular/common/http';
import { FormBuilder } from '@angular/forms';
import { ActivatedRoute } from '@angular/router';
import { Subject, from, of } from 'rxjs';

import { IPopulation } from 'app/entities/population/population.model';
import { PopulationService } from 'app/entities/population/service/population.service';
import { IGroupeEmploye } from 'app/entities/groupe-employe/groupe-employe.model';
import { GroupeEmployeService } from 'app/entities/groupe-employe/service/groupe-employe.service';
import { IEmployee } from '../employee.model';
import { EmployeeService } from '../service/employee.service';
import { EmployeeFormService } from './employee-form.service';

import { EmployeeUpdateComponent } from './employee-update.component';

describe('Employee Management Update Component', () => {
  let comp: EmployeeUpdateComponent;
  let fixture: ComponentFixture<EmployeeUpdateComponent>;
  let activatedRoute: ActivatedRoute;
  let employeeFormService: EmployeeFormService;
  let employeeService: EmployeeService;
  let populationService: PopulationService;
  let groupeEmployeService: GroupeEmployeService;

  beforeEach(() => {
    TestBed.configureTestingModule({
      imports: [EmployeeUpdateComponent],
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
      .overrideTemplate(EmployeeUpdateComponent, '')
      .compileComponents();

    fixture = TestBed.createComponent(EmployeeUpdateComponent);
    activatedRoute = TestBed.inject(ActivatedRoute);
    employeeFormService = TestBed.inject(EmployeeFormService);
    employeeService = TestBed.inject(EmployeeService);
    populationService = TestBed.inject(PopulationService);
    groupeEmployeService = TestBed.inject(GroupeEmployeService);

    comp = fixture.componentInstance;
  });

  describe('ngOnInit', () => {
    it('should call Population query and add missing value', () => {
      const employee: IEmployee = { id: 1545 };
      const population: IPopulation = { id: 26941 };
      employee.population = population;

      const populationCollection: IPopulation[] = [{ id: 26941 }];
      jest.spyOn(populationService, 'query').mockReturnValue(of(new HttpResponse({ body: populationCollection })));
      const additionalPopulations = [population];
      const expectedCollection: IPopulation[] = [...additionalPopulations, ...populationCollection];
      jest.spyOn(populationService, 'addPopulationToCollectionIfMissing').mockReturnValue(expectedCollection);

      activatedRoute.data = of({ employee });
      comp.ngOnInit();

      expect(populationService.query).toHaveBeenCalled();
      expect(populationService.addPopulationToCollectionIfMissing).toHaveBeenCalledWith(
        populationCollection,
        ...additionalPopulations.map(expect.objectContaining),
      );
      expect(comp.populationsSharedCollection).toEqual(expectedCollection);
    });

    it('should call GroupeEmploye query and add missing value', () => {
      const employee: IEmployee = { id: 1545 };
      const groupe: IGroupeEmploye = { id: 14026 };
      employee.groupe = groupe;

      const groupeEmployeCollection: IGroupeEmploye[] = [{ id: 14026 }];
      jest.spyOn(groupeEmployeService, 'query').mockReturnValue(of(new HttpResponse({ body: groupeEmployeCollection })));
      const additionalGroupeEmployes = [groupe];
      const expectedCollection: IGroupeEmploye[] = [...additionalGroupeEmployes, ...groupeEmployeCollection];
      jest.spyOn(groupeEmployeService, 'addGroupeEmployeToCollectionIfMissing').mockReturnValue(expectedCollection);

      activatedRoute.data = of({ employee });
      comp.ngOnInit();

      expect(groupeEmployeService.query).toHaveBeenCalled();
      expect(groupeEmployeService.addGroupeEmployeToCollectionIfMissing).toHaveBeenCalledWith(
        groupeEmployeCollection,
        ...additionalGroupeEmployes.map(expect.objectContaining),
      );
      expect(comp.groupeEmployesSharedCollection).toEqual(expectedCollection);
    });

    it('should update editForm', () => {
      const employee: IEmployee = { id: 1545 };
      const population: IPopulation = { id: 26941 };
      employee.population = population;
      const groupe: IGroupeEmploye = { id: 14026 };
      employee.groupe = groupe;

      activatedRoute.data = of({ employee });
      comp.ngOnInit();

      expect(comp.populationsSharedCollection).toContainEqual(population);
      expect(comp.groupeEmployesSharedCollection).toContainEqual(groupe);
      expect(comp.employee).toEqual(employee);
    });
  });

  describe('save', () => {
    it('should call update service on save for existing entity', () => {
      // GIVEN
      const saveSubject = new Subject<HttpResponse<IEmployee>>();
      const employee = { id: 1749 };
      jest.spyOn(employeeFormService, 'getEmployee').mockReturnValue(employee);
      jest.spyOn(employeeService, 'update').mockReturnValue(saveSubject);
      jest.spyOn(comp, 'previousState');
      activatedRoute.data = of({ employee });
      comp.ngOnInit();

      // WHEN
      comp.save();
      expect(comp.isSaving).toEqual(true);
      saveSubject.next(new HttpResponse({ body: employee }));
      saveSubject.complete();

      // THEN
      expect(employeeFormService.getEmployee).toHaveBeenCalled();
      expect(comp.previousState).toHaveBeenCalled();
      expect(employeeService.update).toHaveBeenCalledWith(expect.objectContaining(employee));
      expect(comp.isSaving).toEqual(false);
    });

    it('should call create service on save for new entity', () => {
      // GIVEN
      const saveSubject = new Subject<HttpResponse<IEmployee>>();
      const employee = { id: 1749 };
      jest.spyOn(employeeFormService, 'getEmployee').mockReturnValue({ id: null });
      jest.spyOn(employeeService, 'create').mockReturnValue(saveSubject);
      jest.spyOn(comp, 'previousState');
      activatedRoute.data = of({ employee: null });
      comp.ngOnInit();

      // WHEN
      comp.save();
      expect(comp.isSaving).toEqual(true);
      saveSubject.next(new HttpResponse({ body: employee }));
      saveSubject.complete();

      // THEN
      expect(employeeFormService.getEmployee).toHaveBeenCalled();
      expect(employeeService.create).toHaveBeenCalled();
      expect(comp.isSaving).toEqual(false);
      expect(comp.previousState).toHaveBeenCalled();
    });

    it('should set isSaving to false on error', () => {
      // GIVEN
      const saveSubject = new Subject<HttpResponse<IEmployee>>();
      const employee = { id: 1749 };
      jest.spyOn(employeeService, 'update').mockReturnValue(saveSubject);
      jest.spyOn(comp, 'previousState');
      activatedRoute.data = of({ employee });
      comp.ngOnInit();

      // WHEN
      comp.save();
      expect(comp.isSaving).toEqual(true);
      saveSubject.error('This is an error!');

      // THEN
      expect(employeeService.update).toHaveBeenCalled();
      expect(comp.isSaving).toEqual(false);
      expect(comp.previousState).not.toHaveBeenCalled();
    });
  });

  describe('Compare relationships', () => {
    describe('comparePopulation', () => {
      it('should forward to populationService', () => {
        const entity = { id: 26941 };
        const entity2 = { id: 23394 };
        jest.spyOn(populationService, 'comparePopulation');
        comp.comparePopulation(entity, entity2);
        expect(populationService.comparePopulation).toHaveBeenCalledWith(entity, entity2);
      });
    });

    describe('compareGroupeEmploye', () => {
      it('should forward to groupeEmployeService', () => {
        const entity = { id: 14026 };
        const entity2 = { id: 21285 };
        jest.spyOn(groupeEmployeService, 'compareGroupeEmploye');
        comp.compareGroupeEmploye(entity, entity2);
        expect(groupeEmployeService.compareGroupeEmploye).toHaveBeenCalledWith(entity, entity2);
      });
    });
  });
});
