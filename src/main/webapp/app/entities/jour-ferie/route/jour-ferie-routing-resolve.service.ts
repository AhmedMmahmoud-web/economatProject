import { inject } from '@angular/core';
import { HttpResponse } from '@angular/common/http';
import { ActivatedRouteSnapshot, Router } from '@angular/router';
import { EMPTY, Observable, of } from 'rxjs';
import { mergeMap } from 'rxjs/operators';

import { IJourFerie } from '../jour-ferie.model';
import { JourFerieService } from '../service/jour-ferie.service';

const jourFerieResolve = (route: ActivatedRouteSnapshot): Observable<null | IJourFerie> => {
  const id = route.params.id;
  if (id) {
    return inject(JourFerieService)
      .find(id)
      .pipe(
        mergeMap((jourFerie: HttpResponse<IJourFerie>) => {
          if (jourFerie.body) {
            return of(jourFerie.body);
          }
          inject(Router).navigate(['404']);
          return EMPTY;
        }),
      );
  }
  return of(null);
};

export default jourFerieResolve;
