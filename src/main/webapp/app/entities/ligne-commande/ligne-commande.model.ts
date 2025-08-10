import { ICommande } from 'app/entities/commande/commande.model';
import { IProduit } from 'app/entities/produit/produit.model';

export interface ILigneCommande {
  id: number;
  quantite?: number | null;
  prixUnitaire?: number | null;
  montantLigne?: number | null;
  commande?: Pick<ICommande, 'id' | 'numeroCommande'> | null;
  produit?: Pick<IProduit, 'id' | 'nom'> | null;
}

export type NewLigneCommande = Omit<ILigneCommande, 'id'> & { id: null };
