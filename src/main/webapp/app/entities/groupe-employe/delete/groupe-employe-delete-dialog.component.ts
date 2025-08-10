import { Component, inject } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { NgbActiveModal } from '@ng-bootstrap/ng-bootstrap';

import SharedModule from 'app/shared/shared.module';
import { ITEM_DELETED_EVENT } from 'app/config/navigation.constants';
import { IGroupeEmploye } from '../groupe-employe.model';
import { GroupeEmployeService } from '../service/groupe-employe.service';

@Component({
  templateUrl: './groupe-employe-delete-dialog.component.html',
  imports: [SharedModule, FormsModule],
})
export class GroupeEmployeDeleteDialogComponent {
  groupeEmploye?: IGroupeEmploye;

  protected groupeEmployeService = inject(GroupeEmployeService);
  protected activeModal = inject(NgbActiveModal);

  cancel(): void {
    this.activeModal.dismiss();
  }

  confirmDelete(id: number): void {
    this.groupeEmployeService.delete(id).subscribe(() => {
      this.activeModal.close(ITEM_DELETED_EVENT);
    });
  }
}
