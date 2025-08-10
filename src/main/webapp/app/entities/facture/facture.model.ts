import dayjs from 'dayjs/esm';
import { ICommande } from 'app/entities/commande/commande.model';

export interface IFacture {
  id: number;
  numeroFacture?: string | null;
  dateFacture?: dayjs.Dayjs | null;
  montantHT?: number | null;
  montantTTC?: number | null;
  tauxTVA?: number | null;
  commande?: Pick<ICommande, 'id' | 'numeroCommande'> | null;
}

export type NewFacture = Omit<IFacture, 'id'> & { id: null };
