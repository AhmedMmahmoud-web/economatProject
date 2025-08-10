import { Injectable, inject } from '@angular/core';
import { HttpClient, HttpResponse } from '@angular/common/http';
import { Observable, asapScheduler, scheduled } from 'rxjs';

import { catchError } from 'rxjs/operators';

import { isPresent } from 'app/core/util/operators';
import { ApplicationConfigService } from 'app/core/config/application-config.service';
import { createRequestOption } from 'app/core/request/request-util';
import { SearchWithPagination } from 'app/core/request/request.model';
import { IGroupeEmploye, NewGroupeEmploye } from '../groupe-employe.model';

export type PartialUpdateGroupeEmploye = Partial<IGroupeEmploye> & Pick<IGroupeEmploye, 'id'>;

export type EntityResponseType = HttpResponse<IGroupeEmploye>;
export type EntityArrayResponseType = HttpResponse<IGroupeEmploye[]>;

@Injectable({ providedIn: 'root' })
export class GroupeEmployeService {
  protected readonly http = inject(HttpClient);
  protected readonly applicationConfigService = inject(ApplicationConfigService);

  protected resourceUrl = this.applicationConfigService.getEndpointFor('api/groupe-employes');
  protected resourceSearchUrl = this.applicationConfigService.getEndpointFor('api/groupe-employes/_search');

  create(groupeEmploye: NewGroupeEmploye): Observable<EntityResponseType> {
    return this.http.post<IGroupeEmploye>(this.resourceUrl, groupeEmploye, { observe: 'response' });
  }

  update(groupeEmploye: IGroupeEmploye): Observable<EntityResponseType> {
    return this.http.put<IGroupeEmploye>(`${this.resourceUrl}/${this.getGroupeEmployeIdentifier(groupeEmploye)}`, groupeEmploye, {
      observe: 'response',
    });
  }

  partialUpdate(groupeEmploye: PartialUpdateGroupeEmploye): Observable<EntityResponseType> {
    return this.http.patch<IGroupeEmploye>(`${this.resourceUrl}/${this.getGroupeEmployeIdentifier(groupeEmploye)}`, groupeEmploye, {
      observe: 'response',
    });
  }

  find(id: number): Observable<EntityResponseType> {
    return this.http.get<IGroupeEmploye>(`${this.resourceUrl}/${id}`, { observe: 'response' });
  }

  query(req?: any): Observable<EntityArrayResponseType> {
    const options = createRequestOption(req);
    return this.http.get<IGroupeEmploye[]>(this.resourceUrl, { params: options, observe: 'response' });
  }

  delete(id: number): Observable<HttpResponse<{}>> {
    return this.http.delete(`${this.resourceUrl}/${id}`, { observe: 'response' });
  }

  search(req: SearchWithPagination): Observable<EntityArrayResponseType> {
    const options = createRequestOption(req);
    return this.http
      .get<IGroupeEmploye[]>(this.resourceSearchUrl, { params: options, observe: 'response' })
      .pipe(catchError(() => scheduled([new HttpResponse<IGroupeEmploye[]>()], asapScheduler)));
  }

  getGroupeEmployeIdentifier(groupeEmploye: Pick<IGroupeEmploye, 'id'>): number {
    return groupeEmploye.id;
  }

  compareGroupeEmploye(o1: Pick<IGroupeEmploye, 'id'> | null, o2: Pick<IGroupeEmploye, 'id'> | null): boolean {
    return o1 && o2 ? this.getGroupeEmployeIdentifier(o1) === this.getGroupeEmployeIdentifier(o2) : o1 === o2;
  }

  addGroupeEmployeToCollectionIfMissing<Type extends Pick<IGroupeEmploye, 'id'>>(
    groupeEmployeCollection: Type[],
    ...groupeEmployesToCheck: (Type | null | undefined)[]
  ): Type[] {
    const groupeEmployes: Type[] = groupeEmployesToCheck.filter(isPresent);
    if (groupeEmployes.length > 0) {
      const groupeEmployeCollectionIdentifiers = groupeEmployeCollection.map(groupeEmployeItem =>
        this.getGroupeEmployeIdentifier(groupeEmployeItem),
      );
      const groupeEmployesToAdd = groupeEmployes.filter(groupeEmployeItem => {
        const groupeEmployeIdentifier = this.getGroupeEmployeIdentifier(groupeEmployeItem);
        if (groupeEmployeCollectionIdentifiers.includes(groupeEmployeIdentifier)) {
          return false;
        }
        groupeEmployeCollectionIdentifiers.push(groupeEmployeIdentifier);
        return true;
      });
      return [...groupeEmployesToAdd, ...groupeEmployeCollection];
    }
    return groupeEmployeCollection;
  }
}
