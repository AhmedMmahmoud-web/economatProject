import { Component, OnInit, inject } from '@angular/core';
import { HttpResponse } from '@angular/common/http';
import { ActivatedRoute } from '@angular/router';
import { Observable } from 'rxjs';
import { finalize, map } from 'rxjs/operators';

import SharedModule from 'app/shared/shared.module';
import { FormsModule, ReactiveFormsModule } from '@angular/forms';

import { IPopulation } from 'app/entities/population/population.model';
import { PopulationService } from 'app/entities/population/service/population.service';
import { IGroupeEmploye } from 'app/entities/groupe-employe/groupe-employe.model';
import { GroupeEmployeService } from 'app/entities/groupe-employe/service/groupe-employe.service';
import { EmployeeService } from '../service/employee.service';
import { IEmployee } from '../employee.model';
import { EmployeeFormGroup, EmployeeFormService } from './employee-form.service';

@Component({
  selector: 'jhi-employee-update',
  templateUrl: './employee-update.component.html',
  imports: [SharedModule, FormsModule, ReactiveFormsModule],
})
export class EmployeeUpdateComponent implements OnInit {
  isSaving = false;
  employee: IEmployee | null = null;

  populationsSharedCollection: IPopulation[] = [];
  groupeEmployesSharedCollection: IGroupeEmploye[] = [];

  protected employeeService = inject(EmployeeService);
  protected employeeFormService = inject(EmployeeFormService);
  protected populationService = inject(PopulationService);
  protected groupeEmployeService = inject(GroupeEmployeService);
  protected activatedRoute = inject(ActivatedRoute);

  // eslint-disable-next-line @typescript-eslint/member-ordering
  editForm: EmployeeFormGroup = this.employeeFormService.createEmployeeFormGroup();

  comparePopulation = (o1: IPopulation | null, o2: IPopulation | null): boolean => this.populationService.comparePopulation(o1, o2);

  compareGroupeEmploye = (o1: IGroupeEmploye | null, o2: IGroupeEmploye | null): boolean =>
    this.groupeEmployeService.compareGroupeEmploye(o1, o2);

  ngOnInit(): void {
    this.activatedRoute.data.subscribe(({ employee }) => {
      this.employee = employee;
      if (employee) {
        this.updateForm(employee);
      }

      this.loadRelationshipsOptions();
    });
  }

  previousState(): void {
    window.history.back();
  }

  save(): void {
    this.isSaving = true;
    const employee = this.employeeFormService.getEmployee(this.editForm);
    if (employee.id !== null) {
      this.subscribeToSaveResponse(this.employeeService.update(employee));
    } else {
      this.subscribeToSaveResponse(this.employeeService.create(employee));
    }
  }

  protected subscribeToSaveResponse(result: Observable<HttpResponse<IEmployee>>): void {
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

  protected updateForm(employee: IEmployee): void {
    this.employee = employee;
    this.employeeFormService.resetForm(this.editForm, employee);

    this.populationsSharedCollection = this.populationService.addPopulationToCollectionIfMissing<IPopulation>(
      this.populationsSharedCollection,
      employee.population,
    );
    this.groupeEmployesSharedCollection = this.groupeEmployeService.addGroupeEmployeToCollectionIfMissing<IGroupeEmploye>(
      this.groupeEmployesSharedCollection,
      employee.groupe,
    );
  }

  protected loadRelationshipsOptions(): void {
    this.populationService
      .query()
      .pipe(map((res: HttpResponse<IPopulation[]>) => res.body ?? []))
      .pipe(
        map((populations: IPopulation[]) =>
          this.populationService.addPopulationToCollectionIfMissing<IPopulation>(populations, this.employee?.population),
        ),
      )
      .subscribe((populations: IPopulation[]) => (this.populationsSharedCollection = populations));

    this.groupeEmployeService
      .query()
      .pipe(map((res: HttpResponse<IGroupeEmploye[]>) => res.body ?? []))
      .pipe(
        map((groupeEmployes: IGroupeEmploye[]) =>
          this.groupeEmployeService.addGroupeEmployeToCollectionIfMissing<IGroupeEmploye>(groupeEmployes, this.employee?.groupe),
        ),
      )
      .subscribe((groupeEmployes: IGroupeEmploye[]) => (this.groupeEmployesSharedCollection = groupeEmployes));
  }
}
