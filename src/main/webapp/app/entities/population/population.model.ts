export interface IPopulation {
  id: number;
  nom?: string | null;
  description?: string | null;
  quotaMensuel?: number | null;
}

export type NewPopulation = Omit<IPopulation, 'id'> & { id: null };
