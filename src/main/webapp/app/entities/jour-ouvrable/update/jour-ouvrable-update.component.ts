import { Component, OnInit, inject } from '@angular/core';
import { HttpResponse } from '@angular/common/http';
import { ActivatedRoute } from '@angular/router';
import { Observable } from 'rxjs';
import { finalize } from 'rxjs/operators';

import SharedModule from 'app/shared/shared.module';
import { FormsModule, ReactiveFormsModule } from '@angular/forms';

import { IJourOuvrable } from '../jour-ouvrable.model';
import { JourOuvrableService } from '../service/jour-ouvrable.service';
import { JourOuvrableFormGroup, JourOuvrableFormService } from './jour-ouvrable-form.service';

@Component({
  selector: 'jhi-jour-ouvrable-update',
  templateUrl: './jour-ouvrable-update.component.html',
  imports: [SharedModule, FormsModule, ReactiveFormsModule],
})
export class JourOuvrableUpdateComponent implements OnInit {
  isSaving = false;
  jourOuvrable: IJourOuvrable | null = null;

  protected jourOuvrableService = inject(JourOuvrableService);
  protected jourOuvrableFormService = inject(JourOuvrableFormService);
  protected activatedRoute = inject(ActivatedRoute);

  // eslint-disable-next-line @typescript-eslint/member-ordering
  editForm: JourOuvrableFormGroup = this.jourOuvrableFormService.createJourOuvrableFormGroup();

  ngOnInit(): void {
    this.activatedRoute.data.subscribe(({ jourOuvrable }) => {
      this.jourOuvrable = jourOuvrable;
      if (jourOuvrable) {
        this.updateForm(jourOuvrable);
      }
    });
  }

  previousState(): void {
    window.history.back();
  }

  save(): void {
    this.isSaving = true;
    const jourOuvrable = this.jourOuvrableFormService.getJourOuvrable(this.editForm);
    if (jourOuvrable.id !== null) {
      this.subscribeToSaveResponse(this.jourOuvrableService.update(jourOuvrable));
    } else {
      this.subscribeToSaveResponse(this.jourOuvrableService.create(jourOuvrable));
    }
  }

  protected subscribeToSaveResponse(result: Observable<HttpResponse<IJourOuvrable>>): void {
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

  protected updateForm(jourOuvrable: IJourOuvrable): void {
    this.jourOuvrable = jourOuvrable;
    this.jourOuvrableFormService.resetForm(this.editForm, jourOuvrable);
  }
}
