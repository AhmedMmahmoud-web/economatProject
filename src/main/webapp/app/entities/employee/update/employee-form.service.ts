import { Injectable } from '@angular/core';
import { FormControl, FormGroup, Validators } from '@angular/forms';

import { IEmployee, NewEmployee } from '../employee.model';

/**
 * A partial Type with required key is used as form input.
 */
type PartialWithRequiredKeyOf<T extends { id: unknown }> = Partial<Omit<T, 'id'>> & { id: T['id'] };

/**
 * Type for createFormGroup and resetForm argument.
 * It accepts IEmployee for edit and NewEmployeeFormGroupInput for create.
 */
type EmployeeFormGroupInput = IEmployee | PartialWithRequiredKeyOf<NewEmployee>;

type EmployeeFormDefaults = Pick<NewEmployee, 'id'>;

type EmployeeFormGroupContent = {
  id: FormControl<IEmployee['id'] | NewEmployee['id']>;
  nom: FormControl<IEmployee['nom']>;
  prenom: FormControl<IEmployee['prenom']>;
  email: FormControl<IEmployee['email']>;
  matricule: FormControl<IEmployee['matricule']>;
  tel: FormControl<IEmployee['tel']>;
  magasin: FormControl<IEmployee['magasin']>;
  population: FormControl<IEmployee['population']>;
  groupe: FormControl<IEmployee['groupe']>;
};

export type EmployeeFormGroup = FormGroup<EmployeeFormGroupContent>;

@Injectable({ providedIn: 'root' })
export class EmployeeFormService {
  createEmployeeFormGroup(employee: EmployeeFormGroupInput = { id: null }): EmployeeFormGroup {
    const employeeRawValue = {
      ...this.getFormDefaults(),
      ...employee,
    };
    return new FormGroup<EmployeeFormGroupContent>({
      id: new FormControl(
        { value: employeeRawValue.id, disabled: true },
        {
          nonNullable: true,
          validators: [Validators.required],
        },
      ),
      nom: new FormControl(employeeRawValue.nom, {
        validators: [Validators.required],
      }),
      prenom: new FormControl(employeeRawValue.prenom, {
        validators: [Validators.required],
      }),
      email: new FormControl(employeeRawValue.email, {
        validators: [Validators.required],
      }),
      matricule: new FormControl(employeeRawValue.matricule, {
        validators: [Validators.required],
      }),
      tel: new FormControl(employeeRawValue.tel, {
        validators: [Validators.required],
      }),
      magasin: new FormControl(employeeRawValue.magasin, {
        validators: [Validators.required],
      }),
      population: new FormControl(employeeRawValue.population),
      groupe: new FormControl(employeeRawValue.groupe),
    });
  }

  getEmployee(form: EmployeeFormGroup): IEmployee | NewEmployee {
    return form.getRawValue() as IEmployee | NewEmployee;
  }

  resetForm(form: EmployeeFormGroup, employee: EmployeeFormGroupInput): void {
    const employeeRawValue = { ...this.getFormDefaults(), ...employee };
    form.reset(
      {
        ...employeeRawValue,
        id: { value: employeeRawValue.id, disabled: true },
      } as any /* cast to workaround https://github.com/angular/angular/issues/46458 */,
    );
  }

  private getFormDefaults(): EmployeeFormDefaults {
    return {
      id: null,
    };
  }
}
