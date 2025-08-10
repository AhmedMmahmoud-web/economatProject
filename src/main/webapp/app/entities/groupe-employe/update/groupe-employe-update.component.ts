import { Component, OnInit, inject } from '@angular/core';
import { HttpResponse } from '@angular/common/http';
import { ActivatedRoute } from '@angular/router';
import { Observable } from 'rxjs';
import { finalize } from 'rxjs/operators';

import SharedModule from 'app/shared/shared.module';
import { FormsModule, ReactiveFormsModule } from '@angular/forms';

import { IGroupeEmploye } from '../groupe-employe.model';
import { GroupeEmployeService } from '../service/groupe-employe.service';
import { GroupeEmployeFormGroup, GroupeEmployeFormService } from './groupe-employe-form.service';

@Component({
  selector: 'jhi-groupe-employe-update',
  templateUrl: './groupe-employe-update.component.html',
  imports: [SharedModule, FormsModule, ReactiveFormsModule],
})
export class GroupeEmployeUpdateComponent implements OnInit {
  isSaving = false;
  groupeEmploye: IGroupeEmploye | null = null;

  protected groupeEmployeService = inject(GroupeEmployeService);
  protected groupeEmployeFormService = inject(GroupeEmployeFormService);
  protected activatedRoute = inject(ActivatedRoute);

  // eslint-disable-next-line @typescript-eslint/member-ordering
  editForm: GroupeEmployeFormGroup = this.groupeEmployeFormService.createGroupeEmployeFormGroup();

  ngOnInit(): void {
    this.activatedRoute.data.subscribe(({ groupeEmploye }) => {
      this.groupeEmploye = groupeEmploye;
      if (groupeEmploye) {
        this.updateForm(groupeEmploye);
      }
    });
  }

  previousState(): void {
    window.history.back();
  }

  save(): void {
    this.isSaving = true;
    const groupeEmploye = this.groupeEmployeFormService.getGroupeEmploye(this.editForm);
    if (groupeEmploye.id !== null) {
      this.subscribeToSaveResponse(this.groupeEmployeService.update(groupeEmploye));
    } else {
      this.subscribeToSaveResponse(this.groupeEmployeService.create(groupeEmploye));
    }
  }

  protected subscribeToSaveResponse(result: Observable<HttpResponse<IGroupeEmploye>>): void {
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

  protected updateForm(groupeEmploye: IGroupeEmploye): void {
    this.groupeEmploye = groupeEmploye;
    this.groupeEmployeFormService.resetForm(this.editForm, groupeEmploye);
  }
}
