import { inject } from '@angular/core';
import { HttpResponse } from '@angular/common/http';
import { ActivatedRouteSnapshot, Router } from '@angular/router';
import { EMPTY, Observable, of } from 'rxjs';
import { mergeMap } from 'rxjs/operators';

import { IJourOuvrable } from '../jour-ouvrable.model';
import { JourOuvrableService } from '../service/jour-ouvrable.service';

const jourOuvrableResolve = (route: ActivatedRouteSnapshot): Observable<null | IJourOuvrable> => {
  const id = route.params.id;
  if (id) {
    return inject(JourOuvrableService)
      .find(id)
      .pipe(
        mergeMap((jourOuvrable: HttpResponse<IJourOuvrable>) => {
          if (jourOuvrable.body) {
            return of(jourOuvrable.body);
          }
          inject(Router).navigate(['404']);
          return EMPTY;
        }),
      );
  }
  return of(null);
};

export default jourOuvrableResolve;
