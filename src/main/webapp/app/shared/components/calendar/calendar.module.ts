import { NgModule } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { NgbDatepickerModule } from '@ng-bootstrap/ng-bootstrap';
import { FontAwesomeModule } from '@fortawesome/angular-fontawesome';

import { CalendarComponent } from './calendar.component';

// Ce module est maintenant obsolète car nous utilisons des composants autonomes
// Nous le gardons pour la rétrocompatibilité

@NgModule({
  imports: [
    CommonModule,
    FormsModule,
    NgbDatepickerModule,
    FontAwesomeModule,
    // Importation du composant autonome
    CalendarComponent
  ],
  exports: [CalendarComponent]
})
export class CalendarModule { }
