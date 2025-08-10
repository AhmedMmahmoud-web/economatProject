export interface IGroupeEmploye {
  id: number;
  nom?: string | null;
  description?: string | null;
  ordreDistribution?: number | null;
}

export type NewGroupeEmploye = Omit<IGroupeEmploye, 'id'> & { id: null };
