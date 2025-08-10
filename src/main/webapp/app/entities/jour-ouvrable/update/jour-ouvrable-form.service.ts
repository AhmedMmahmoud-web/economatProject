import { Injectable } from '@angular/core';
import { FormControl, FormGroup, Validators } from '@angular/forms';

import { IJourOuvrable, NewJourOuvrable } from '../jour-ouvrable.model';

/**
 * A partial Type with required key is used as form input.
 */
type PartialWithRequiredKeyOf<T extends { id: unknown }> = Partial<Omit<T, 'id'>> & { id: T['id'] };

/**
 * Type for createFormGroup and resetForm argument.
 * It accepts IJourOuvrable for edit and NewJourOuvrableFormGroupInput for create.
 */
type JourOuvrableFormGroupInput = IJourOuvrable | PartialWithRequiredKeyOf<NewJourOuvrable>;

type JourOuvrableFormDefaults = Pick<NewJourOuvrable, 'id'>;

type JourOuvrableFormGroupContent = {
  id: FormControl<IJourOuvrable['id'] | NewJourOuvrable['id']>;
  mois: FormControl<IJourOuvrable['mois']>;
  annee: FormControl<IJourOuvrable['annee']>;
  joursOuvrables: FormControl<IJourOuvrable['joursOuvrables']>;
  date: FormControl<IJourOuvrable['date']>;
};

export type JourOuvrableFormGroup = FormGroup<JourOuvrableFormGroupContent>;

@Injectable({ providedIn: 'root' })
export class JourOuvrableFormService {
  createJourOuvrableFormGroup(jourOuvrable: JourOuvrableFormGroupInput = { id: null }): JourOuvrableFormGroup {
    const jourOuvrableRawValue = {
      ...this.getFormDefaults(),
      ...jourOuvrable,
    };
    return new FormGroup<JourOuvrableFormGroupContent>({
      id: new FormControl(
        { value: jourOuvrableRawValue.id, disabled: true },
        {
          nonNullable: true,
          validators: [Validators.required],
        },
      ),
      mois: new FormControl(jourOuvrableRawValue.mois, {
        validators: [Validators.required, Validators.min(1), Validators.max(12)],
      }),
      annee: new FormControl(jourOuvrableRawValue.annee, {
        validators: [Validators.required, Validators.min(2020)],
      }),
      joursOuvrables: new FormControl(jourOuvrableRawValue.joursOuvrables, {
        validators: [Validators.required],
      }),
      date: new FormControl(jourOuvrableRawValue.date, {
        validators: [Validators.required],
      }),
    });
  }

  getJourOuvrable(form: JourOuvrableFormGroup): IJourOuvrable | NewJourOuvrable {
    return form.getRawValue() as IJourOuvrable | NewJourOuvrable;
  }

  resetForm(form: JourOuvrableFormGroup, jourOuvrable: JourOuvrableFormGroupInput): void {
    const jourOuvrableRawValue = { ...this.getFormDefaults(), ...jourOuvrable };
    form.reset(
      {
        ...jourOuvrableRawValue,
        id: { value: jourOuvrableRawValue.id, disabled: true },
      } as any /* cast to workaround https://github.com/angular/angular/issues/46458 */,
    );
  }

  private getFormDefaults(): JourOuvrableFormDefaults {
    return {
      id: null,
    };
  }
}
