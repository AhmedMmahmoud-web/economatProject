import { Injectable } from '@angular/core';
import { FormControl, FormGroup, Validators } from '@angular/forms';

import { IFacture, NewFacture } from '../facture.model';

/**
 * A partial Type with required key is used as form input.
 */
type PartialWithRequiredKeyOf<T extends { id: unknown }> = Partial<Omit<T, 'id'>> & { id: T['id'] };

/**
 * Type for createFormGroup and resetForm argument.
 * It accepts IFacture for edit and NewFactureFormGroupInput for create.
 */
type FactureFormGroupInput = IFacture | PartialWithRequiredKeyOf<NewFacture>;

type FactureFormDefaults = Pick<NewFacture, 'id'>;

type FactureFormGroupContent = {
  id: FormControl<IFacture['id'] | NewFacture['id']>;
  numeroFacture: FormControl<IFacture['numeroFacture']>;
  dateFacture: FormControl<IFacture['dateFacture']>;
  montantHT: FormControl<IFacture['montantHT']>;
  montantTTC: FormControl<IFacture['montantTTC']>;
  tauxTVA: FormControl<IFacture['tauxTVA']>;
  commande: FormControl<IFacture['commande']>;
};

export type FactureFormGroup = FormGroup<FactureFormGroupContent>;

@Injectable({ providedIn: 'root' })
export class FactureFormService {
  createFactureFormGroup(facture: FactureFormGroupInput = { id: null }): FactureFormGroup {
    const factureRawValue = {
      ...this.getFormDefaults(),
      ...facture,
    };
    return new FormGroup<FactureFormGroupContent>({
      id: new FormControl(
        { value: factureRawValue.id, disabled: true },
        {
          nonNullable: true,
          validators: [Validators.required],
        },
      ),
      numeroFacture: new FormControl(factureRawValue.numeroFacture, {
        validators: [Validators.required],
      }),
      dateFacture: new FormControl(factureRawValue.dateFacture, {
        validators: [Validators.required],
      }),
      montantHT: new FormControl(factureRawValue.montantHT, {
        validators: [Validators.required, Validators.min(0)],
      }),
      montantTTC: new FormControl(factureRawValue.montantTTC, {
        validators: [Validators.required, Validators.min(0)],
      }),
      tauxTVA: new FormControl(factureRawValue.tauxTVA, {
        validators: [Validators.required, Validators.min(0)],
      }),
      commande: new FormControl(factureRawValue.commande),
    });
  }

  getFacture(form: FactureFormGroup): IFacture | NewFacture {
    return form.getRawValue() as IFacture | NewFacture;
  }

  resetForm(form: FactureFormGroup, facture: FactureFormGroupInput): void {
    const factureRawValue = { ...this.getFormDefaults(), ...facture };
    form.reset(
      {
        ...factureRawValue,
        id: { value: factureRawValue.id, disabled: true },
      } as any /* cast to workaround https://github.com/angular/angular/issues/46458 */,
    );
  }

  private getFormDefaults(): FactureFormDefaults {
    return {
      id: null,
    };
  }
}
