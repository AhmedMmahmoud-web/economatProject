import { Injectable } from '@angular/core';
import { FormControl, FormGroup, Validators } from '@angular/forms';

import { IGroupeEmploye, NewGroupeEmploye } from '../groupe-employe.model';

/**
 * A partial Type with required key is used as form input.
 */
type PartialWithRequiredKeyOf<T extends { id: unknown }> = Partial<Omit<T, 'id'>> & { id: T['id'] };

/**
 * Type for createFormGroup and resetForm argument.
 * It accepts IGroupeEmploye for edit and NewGroupeEmployeFormGroupInput for create.
 */
type GroupeEmployeFormGroupInput = IGroupeEmploye | PartialWithRequiredKeyOf<NewGroupeEmploye>;

type GroupeEmployeFormDefaults = Pick<NewGroupeEmploye, 'id'>;

type GroupeEmployeFormGroupContent = {
  id: FormControl<IGroupeEmploye['id'] | NewGroupeEmploye['id']>;
  nom: FormControl<IGroupeEmploye['nom']>;
  description: FormControl<IGroupeEmploye['description']>;
  ordreDistribution: FormControl<IGroupeEmploye['ordreDistribution']>;
};

export type GroupeEmployeFormGroup = FormGroup<GroupeEmployeFormGroupContent>;

@Injectable({ providedIn: 'root' })
export class GroupeEmployeFormService {
  createGroupeEmployeFormGroup(groupeEmploye: GroupeEmployeFormGroupInput = { id: null }): GroupeEmployeFormGroup {
    const groupeEmployeRawValue = {
      ...this.getFormDefaults(),
      ...groupeEmploye,
    };
    return new FormGroup<GroupeEmployeFormGroupContent>({
      id: new FormControl(
        { value: groupeEmployeRawValue.id, disabled: true },
        {
          nonNullable: true,
          validators: [Validators.required],
        },
      ),
      nom: new FormControl(groupeEmployeRawValue.nom, {
        validators: [Validators.required],
      }),
      description: new FormControl(groupeEmployeRawValue.description),
      ordreDistribution: new FormControl(groupeEmployeRawValue.ordreDistribution, {
        validators: [Validators.required, Validators.min(1)],
      }),
    });
  }

  getGroupeEmploye(form: GroupeEmployeFormGroup): IGroupeEmploye | NewGroupeEmploye {
    return form.getRawValue() as IGroupeEmploye | NewGroupeEmploye;
  }

  resetForm(form: GroupeEmployeFormGroup, groupeEmploye: GroupeEmployeFormGroupInput): void {
    const groupeEmployeRawValue = { ...this.getFormDefaults(), ...groupeEmploye };
    form.reset(
      {
        ...groupeEmployeRawValue,
        id: { value: groupeEmployeRawValue.id, disabled: true },
      } as any /* cast to workaround https://github.com/angular/angular/issues/46458 */,
    );
  }

  private getFormDefaults(): GroupeEmployeFormDefaults {
    return {
      id: null,
    };
  }
}
