import { ComponentFixture, TestBed } from '@angular/core/testing';
import { HttpResponse, provideHttpClient } from '@angular/common/http';
import { FormBuilder } from '@angular/forms';
import { ActivatedRoute } from '@angular/router';
import { Subject, from, of } from 'rxjs';

import { GroupeEmployeService } from '../service/groupe-employe.service';
import { IGroupeEmploye } from '../groupe-employe.model';
import { GroupeEmployeFormService } from './groupe-employe-form.service';

import { GroupeEmployeUpdateComponent } from './groupe-employe-update.component';

describe('GroupeEmploye Management Update Component', () => {
  let comp: GroupeEmployeUpdateComponent;
  let fixture: ComponentFixture<GroupeEmployeUpdateComponent>;
  let activatedRoute: ActivatedRoute;
  let groupeEmployeFormService: GroupeEmployeFormService;
  let groupeEmployeService: GroupeEmployeService;

  beforeEach(() => {
    TestBed.configureTestingModule({
      imports: [GroupeEmployeUpdateComponent],
      providers: [
        provideHttpClient(),
        FormBuilder,
        {
          provide: ActivatedRoute,
          useValue: {
            params: from([{}]),
          },
        },
      ],
    })
      .overrideTemplate(GroupeEmployeUpdateComponent, '')
      .compileComponents();

    fixture = TestBed.createComponent(GroupeEmployeUpdateComponent);
    activatedRoute = TestBed.inject(ActivatedRoute);
    groupeEmployeFormService = TestBed.inject(GroupeEmployeFormService);
    groupeEmployeService = TestBed.inject(GroupeEmployeService);

    comp = fixture.componentInstance;
  });

  describe('ngOnInit', () => {
    it('should update editForm', () => {
      const groupeEmploye: IGroupeEmploye = { id: 21285 };

      activatedRoute.data = of({ groupeEmploye });
      comp.ngOnInit();

      expect(comp.groupeEmploye).toEqual(groupeEmploye);
    });
  });

  describe('save', () => {
    it('should call update service on save for existing entity', () => {
      // GIVEN
      const saveSubject = new Subject<HttpResponse<IGroupeEmploye>>();
      const groupeEmploye = { id: 14026 };
      jest.spyOn(groupeEmployeFormService, 'getGroupeEmploye').mockReturnValue(groupeEmploye);
      jest.spyOn(groupeEmployeService, 'update').mockReturnValue(saveSubject);
      jest.spyOn(comp, 'previousState');
      activatedRoute.data = of({ groupeEmploye });
      comp.ngOnInit();

      // WHEN
      comp.save();
      expect(comp.isSaving).toEqual(true);
      saveSubject.next(new HttpResponse({ body: groupeEmploye }));
      saveSubject.complete();

      // THEN
      expect(groupeEmployeFormService.getGroupeEmploye).toHaveBeenCalled();
      expect(comp.previousState).toHaveBeenCalled();
      expect(groupeEmployeService.update).toHaveBeenCalledWith(expect.objectContaining(groupeEmploye));
      expect(comp.isSaving).toEqual(false);
    });

    it('should call create service on save for new entity', () => {
      // GIVEN
      const saveSubject = new Subject<HttpResponse<IGroupeEmploye>>();
      const groupeEmploye = { id: 14026 };
      jest.spyOn(groupeEmployeFormService, 'getGroupeEmploye').mockReturnValue({ id: null });
      jest.spyOn(groupeEmployeService, 'create').mockReturnValue(saveSubject);
      jest.spyOn(comp, 'previousState');
      activatedRoute.data = of({ groupeEmploye: null });
      comp.ngOnInit();

      // WHEN
      comp.save();
      expect(comp.isSaving).toEqual(true);
      saveSubject.next(new HttpResponse({ body: groupeEmploye }));
      saveSubject.complete();

      // THEN
      expect(groupeEmployeFormService.getGroupeEmploye).toHaveBeenCalled();
      expect(groupeEmployeService.create).toHaveBeenCalled();
      expect(comp.isSaving).toEqual(false);
      expect(comp.previousState).toHaveBeenCalled();
    });

    it('should set isSaving to false on error', () => {
      // GIVEN
      const saveSubject = new Subject<HttpResponse<IGroupeEmploye>>();
      const groupeEmploye = { id: 14026 };
      jest.spyOn(groupeEmployeService, 'update').mockReturnValue(saveSubject);
      jest.spyOn(comp, 'previousState');
      activatedRoute.data = of({ groupeEmploye });
      comp.ngOnInit();

      // WHEN
      comp.save();
      expect(comp.isSaving).toEqual(true);
      saveSubject.error('This is an error!');

      // THEN
      expect(groupeEmployeService.update).toHaveBeenCalled();
      expect(comp.isSaving).toEqual(false);
      expect(comp.previousState).not.toHaveBeenCalled();
    });
  });
});
