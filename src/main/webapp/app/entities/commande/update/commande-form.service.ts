import { Injectable } from '@angular/core';
import { HttpClient, HttpResponse } from '@angular/common/http';
import { Observable } from 'rxjs';
import { map } from 'rxjs/operators';
import dayjs from 'dayjs/esm';

import { ICommande, NewCommande } from '../commande.model';

export interface LigneCommande {
  id?: number;
  produit: string;
  prixUnitaire: number;
  quantite: number;
  montantLigne: number;
}

@Injectable({ providedIn: 'root' })
export class CommandeService {
  protected resourceUrl = 'api/commandes';

  constructor(protected http: HttpClient) {}

  create(commande: NewCommande): Observable<HttpResponse<ICommande>> {
    return this.http
      .post<ICommande>(this.resourceUrl, this.convertDateFromClient(commande), { observe: 'response' });
  }

  update(commande: ICommande): Observable<HttpResponse<ICommande>> {
    return this.http
      .put<ICommande>(`${this.resourceUrl}/${commande.id}`, this.convertDateFromClient(commande), { observe: 'response' });
  }

  find(id: number): Observable<HttpResponse<ICommande>> {
    return this.http
      .get<ICommande>(`${this.resourceUrl}/${id}`, { observe: 'response' })
      .pipe(map((res: HttpResponse<ICommande>) => this.convertDateFromServer(res)));
  }

  protected convertDateFromClient(commande: ICommande | NewCommande): any {
    return {
      ...commande,
      dateCommande: commande.dateCommande?.isValid() ? commande.dateCommande.toJSON() : undefined,
    };
  }

  protected convertDateFromServer(res: HttpResponse<ICommande>): HttpResponse<ICommande> {
    if (res.body) {
      res.body.dateCommande = res.body.dateCommande ? dayjs(res.body.dateCommande) : undefined;
    }
    return res;
  }
}
