import { ComponentFixture, TestBed } from '@angular/core/testing';
import { provideRouter, withComponentInputBinding } from '@angular/router';
import { RouterTestingHarness } from '@angular/router/testing';
import { of } from 'rxjs';

import { JourOuvrableDetailComponent } from './jour-ouvrable-detail.component';

describe('JourOuvrable Management Detail Component', () => {
  let comp: JourOuvrableDetailComponent;
  let fixture: ComponentFixture<JourOuvrableDetailComponent>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [JourOuvrableDetailComponent],
      providers: [
        provideRouter(
          [
            {
              path: '**',
              loadComponent: () => import('./jour-ouvrable-detail.component').then(m => m.JourOuvrableDetailComponent),
              resolve: { jourOuvrable: () => of({ id: 27359 }) },
            },
          ],
          withComponentInputBinding(),
        ),
      ],
    })
      .overrideTemplate(JourOuvrableDetailComponent, '')
      .compileComponents();
  });

  beforeEach(() => {
    fixture = TestBed.createComponent(JourOuvrableDetailComponent);
    comp = fixture.componentInstance;
  });

  describe('OnInit', () => {
    it('should load jourOuvrable on init', async () => {
      const harness = await RouterTestingHarness.create();
      const instance = await harness.navigateByUrl('/', JourOuvrableDetailComponent);

      // THEN
      expect(instance.jourOuvrable()).toEqual(expect.objectContaining({ id: 27359 }));
    });
  });

  describe('PreviousState', () => {
    it('should navigate to previous state', () => {
      jest.spyOn(window.history, 'back');
      comp.previousState();
      expect(window.history.back).toHaveBeenCalled();
    });
  });
});
