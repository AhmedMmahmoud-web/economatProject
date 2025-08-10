import { Component, inject } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { NgbActiveModal } from '@ng-bootstrap/ng-bootstrap';

import SharedModule from 'app/shared/shared.module';
import { ITEM_DELETED_EVENT } from 'app/config/navigation.constants';
import { IJourOuvrable } from '../jour-ouvrable.model';
import { JourOuvrableService } from '../service/jour-ouvrable.service';

@Component({
  templateUrl: './jour-ouvrable-delete-dialog.component.html',
  imports: [SharedModule, FormsModule],
})
export class JourOuvrableDeleteDialogComponent {
  jourOuvrable?: IJourOuvrable;

  protected jourOuvrableService = inject(JourOuvrableService);
  protected activeModal = inject(NgbActiveModal);

  cancel(): void {
    this.activeModal.dismiss();
  }

  confirmDelete(id: number): void {
    this.jourOuvrableService.delete(id).subscribe(() => {
      this.activeModal.close(ITEM_DELETED_EVENT);
    });
  }
}
