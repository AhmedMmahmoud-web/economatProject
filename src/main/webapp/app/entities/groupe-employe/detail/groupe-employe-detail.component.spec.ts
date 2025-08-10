import { ComponentFixture, TestBed } from '@angular/core/testing';
import { provideRouter, withComponentInputBinding } from '@angular/router';
import { RouterTestingHarness } from '@angular/router/testing';
import { of } from 'rxjs';

import { GroupeEmployeDetailComponent } from './groupe-employe-detail.component';

describe('GroupeEmploye Management Detail Component', () => {
  let comp: GroupeEmployeDetailComponent;
  let fixture: ComponentFixture<GroupeEmployeDetailComponent>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [GroupeEmployeDetailComponent],
      providers: [
        provideRouter(
          [
            {
              path: '**',
              loadComponent: () => import('./groupe-employe-detail.component').then(m => m.GroupeEmployeDetailComponent),
              resolve: { groupeEmploye: () => of({ id: 14026 }) },
            },
          ],
          withComponentInputBinding(),
        ),
      ],
    })
      .overrideTemplate(GroupeEmployeDetailComponent, '')
      .compileComponents();
  });

  beforeEach(() => {
    fixture = TestBed.createComponent(GroupeEmployeDetailComponent);
    comp = fixture.componentInstance;
  });

  describe('OnInit', () => {
    it('should load groupeEmploye on init', async () => {
      const harness = await RouterTestingHarness.create();
      const instance = await harness.navigateByUrl('/', GroupeEmployeDetailComponent);

      // THEN
      expect(instance.groupeEmploye()).toEqual(expect.objectContaining({ id: 14026 }));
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
