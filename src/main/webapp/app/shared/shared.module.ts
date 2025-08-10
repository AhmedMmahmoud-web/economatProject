import { NgModule } from '@angular/core';
import { CommonModule } from '@angular/common';
import { NgbModule } from '@ng-bootstrap/ng-bootstrap';
import { FontAwesomeModule, FaIconLibrary } from '@fortawesome/angular-fontawesome';
import { TranslateModule } from '@ngx-translate/core';
import { faFilePdf } from '@fortawesome/free-solid-svg-icons';

import FindLanguageFromKeyPipe from './language/find-language-from-key.pipe';
import TranslateDirective from './language/translate.directive';
import { AlertComponent } from './alert/alert.component';
import { AlertErrorComponent } from './alert/alert-error.component';
import { CalendarModule } from './components/calendar/calendar.module';

/**
 * Application wide Module
 */
@NgModule({
  imports: [
    CommonModule,
    NgbModule,
    FontAwesomeModule,
    TranslateModule,
    AlertComponent, 
    AlertErrorComponent, 
    FindLanguageFromKeyPipe, 
    TranslateDirective,
    CalendarModule
  ],
  exports: [
    CommonModule,
    NgbModule,
    FontAwesomeModule,
    TranslateModule,
    AlertComponent,
    AlertErrorComponent,
    FindLanguageFromKeyPipe,
    TranslateDirective,
    CalendarModule
  ],
})
export default class SharedModule {
  constructor(library: FaIconLibrary) {
    // Add the icons you want to use in your application here
    library.addIcons(faFilePdf);
  }
}
