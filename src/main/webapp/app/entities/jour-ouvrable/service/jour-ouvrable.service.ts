import { Injectable, inject } from '@angular/core';
import { HttpClient, HttpResponse } from '@angular/common/http';
import { Observable, asapScheduler, map, scheduled } from 'rxjs';

import { catchError } from 'rxjs/operators';

import dayjs from 'dayjs/esm';

import { isPresent } from 'app/core/util/operators';
import { DATE_FORMAT } from 'app/config/input.constants';
import { ApplicationConfigService } from 'app/core/config/application-config.service';
import { createRequestOption } from 'app/core/request/request-util';
import { SearchWithPagination } from 'app/core/request/request.model';
import { IJourOuvrable, NewJourOuvrable } from '../jour-ouvrable.model';

export type PartialUpdateJourOuvrable = Partial<IJourOuvrable> & Pick<IJourOuvrable, 'id'>;

type RestOf<T extends IJourOuvrable | NewJourOuvrable> = Omit<T, 'date'> & {
  date?: string | null;
};

export type RestJourOuvrable = RestOf<IJourOuvrable>;

export type NewRestJourOuvrable = RestOf<NewJourOuvrable>;

export type PartialUpdateRestJourOuvrable = RestOf<PartialUpdateJourOuvrable>;

export type EntityResponseType = HttpResponse<IJourOuvrable>;
export type EntityArrayResponseType = HttpResponse<IJourOuvrable[]>;

@Injectable({ providedIn: 'root' })
export class JourOuvrableService {
  protected readonly http = inject(HttpClient);
  protected readonly applicationConfigService = inject(ApplicationConfigService);

  protected resourceUrl = this.applicationConfigService.getEndpointFor('api/jour-ouvrables');
  protected resourceSearchUrl = this.applicationConfigService.getEndpointFor('api/jour-ouvrables/_search');

  create(jourOuvrable: NewJourOuvrable): Observable<EntityResponseType> {
    const copy = this.convertDateFromClient(jourOuvrable);
    return this.http
      .post<RestJourOuvrable>(this.resourceUrl, copy, { observe: 'response' })
      .pipe(map(res => this.convertResponseFromServer(res)));
  }

  update(jourOuvrable: IJourOuvrable): Observable<EntityResponseType> {
    const copy = this.convertDateFromClient(jourOuvrable);
    return this.http
      .put<RestJourOuvrable>(`${this.resourceUrl}/${this.getJourOuvrableIdentifier(jourOuvrable)}`, copy, { observe: 'response' })
      .pipe(map(res => this.convertResponseFromServer(res)));
  }

  partialUpdate(jourOuvrable: PartialUpdateJourOuvrable): Observable<EntityResponseType> {
    const copy = this.convertDateFromClient(jourOuvrable);
    return this.http
      .patch<RestJourOuvrable>(`${this.resourceUrl}/${this.getJourOuvrableIdentifier(jourOuvrable)}`, copy, { observe: 'response' })
      .pipe(map(res => this.convertResponseFromServer(res)));
  }

  find(id: number): Observable<EntityResponseType> {
    return this.http
      .get<RestJourOuvrable>(`${this.resourceUrl}/${id}`, { observe: 'response' })
      .pipe(map(res => this.convertResponseFromServer(res)));
  }

  query(req?: any): Observable<EntityArrayResponseType> {
    const options = createRequestOption(req);
    return this.http
      .get<RestJourOuvrable[]>(this.resourceUrl, { params: options, observe: 'response' })
      .pipe(map(res => this.convertResponseArrayFromServer(res)));
  }

  delete(id: number): Observable<HttpResponse<{}>> {
    return this.http.delete(`${this.resourceUrl}/${id}`, { observe: 'response' });
  }

  search(req: SearchWithPagination): Observable<EntityArrayResponseType> {
    const options = createRequestOption(req);
    return this.http.get<RestJourOuvrable[]>(this.resourceSearchUrl, { params: options, observe: 'response' }).pipe(
      map(res => this.convertResponseArrayFromServer(res)),

      catchError(() => scheduled([new HttpResponse<IJourOuvrable[]>()], asapScheduler)),
    );
  }

  getJourOuvrableIdentifier(jourOuvrable: Pick<IJourOuvrable, 'id'>): number {
    return jourOuvrable.id;
  }

  compareJourOuvrable(o1: Pick<IJourOuvrable, 'id'> | null, o2: Pick<IJourOuvrable, 'id'> | null): boolean {
    return o1 && o2 ? this.getJourOuvrableIdentifier(o1) === this.getJourOuvrableIdentifier(o2) : o1 === o2;
  }

  addJourOuvrableToCollectionIfMissing<Type extends Pick<IJourOuvrable, 'id'>>(
    jourOuvrableCollection: Type[],
    ...jourOuvrablesToCheck: (Type | null | undefined)[]
  ): Type[] {
    const jourOuvrables: Type[] = jourOuvrablesToCheck.filter(isPresent);
    if (jourOuvrables.length > 0) {
      const jourOuvrableCollectionIdentifiers = jourOuvrableCollection.map(jourOuvrableItem =>
        this.getJourOuvrableIdentifier(jourOuvrableItem),
      );
      const jourOuvrablesToAdd = jourOuvrables.filter(jourOuvrableItem => {
        const jourOuvrableIdentifier = this.getJourOuvrableIdentifier(jourOuvrableItem);
        if (jourOuvrableCollectionIdentifiers.includes(jourOuvrableIdentifier)) {
          return false;
        }
        jourOuvrableCollectionIdentifiers.push(jourOuvrableIdentifier);
        return true;
      });
      return [...jourOuvrablesToAdd, ...jourOuvrableCollection];
    }
    return jourOuvrableCollection;
  }

  protected convertDateFromClient<T extends IJourOuvrable | NewJourOuvrable | PartialUpdateJourOuvrable>(jourOuvrable: T): RestOf<T> {
    return {
      ...jourOuvrable,
      date: jourOuvrable.date?.format(DATE_FORMAT) ?? null,
    };
  }

  protected convertDateFromServer(restJourOuvrable: RestJourOuvrable): IJourOuvrable {
    return {
      ...restJourOuvrable,
      date: restJourOuvrable.date ? dayjs(restJourOuvrable.date) : undefined,
    };
  }

  protected convertResponseFromServer(res: HttpResponse<RestJourOuvrable>): HttpResponse<IJourOuvrable> {
    return res.clone({
      body: res.body ? this.convertDateFromServer(res.body) : null,
    });
  }

  protected convertResponseArrayFromServer(res: HttpResponse<RestJourOuvrable[]>): HttpResponse<IJourOuvrable[]> {
    return res.clone({
      body: res.body ? res.body.map(item => this.convertDateFromServer(item)) : null,
    });
  }
}
