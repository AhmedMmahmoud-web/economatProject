import { ComponentFixture, TestBed } from '@angular/core/testing';
import { provideRouter, withComponentInputBinding } from '@angular/router';
import { RouterTestingHarness } from '@angular/router/testing';
import { of } from 'rxjs';

import { JourFerieDetailComponent } from './jour-ferie-detail.component';

describe('JourFerie Management Detail Component', () => {
  let comp: JourFerieDetailComponent;
  let fixture: ComponentFixture<JourFerieDetailComponent>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [JourFerieDetailComponent],
      providers: [
        provideRouter(
          [
            {
              path: '**',
              loadComponent: () => import('./jour-ferie-detail.component').then(m => m.JourFerieDetailComponent),
              resolve: { jourFerie: () => of({ id: 21177 }) },
            },
          ],
          withComponentInputBinding(),
        ),
      ],
    })
      .overrideTemplate(JourFerieDetailComponent, '')
      .compileComponents();
  });

  beforeEach(() => {
    fixture = TestBed.createComponent(JourFerieDetailComponent);
    comp = fixture.componentInstance;
  });

  describe('OnInit', () => {
    it('should load jourFerie on init', async () => {
      const harness = await RouterTestingHarness.create();
      const instance = await harness.navigateByUrl('/', JourFerieDetailComponent);

      // THEN
      expect(instance.jourFerie()).toEqual(expect.objectContaining({ id: 21177 }));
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
