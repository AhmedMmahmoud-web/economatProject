export interface IProduit {
  id: number;
  nom?: string | null;
  description?: string | null;
  prix?: number | null;
  stock?: number | null;
}

export type NewProduit = Omit<IProduit, 'id'> & { id: null };
