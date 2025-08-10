import { inject } from '@angular/core';
import { HttpResponse } from '@angular/common/http';
import { ActivatedRouteSnapshot, Router } from '@angular/router';
import { EMPTY, Observable, of } from 'rxjs';
import { mergeMap } from 'rxjs/operators';

import { IGroupeEmploye } from '../groupe-employe.model';
import { GroupeEmployeService } from '../service/groupe-employe.service';

const groupeEmployeResolve = (route: ActivatedRouteSnapshot): Observable<null | IGroupeEmploye> => {
  const id = route.params.id;
  if (id) {
    return inject(GroupeEmployeService)
      .find(id)
      .pipe(
        mergeMap((groupeEmploye: HttpResponse<IGroupeEmploye>) => {
          if (groupeEmploye.body) {
            return of(groupeEmploye.body);
          }
          inject(Router).navigate(['404']);
          return EMPTY;
        }),
      );
  }
  return of(null);
};

export default groupeEmployeResolve;
