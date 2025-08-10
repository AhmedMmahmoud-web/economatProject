import dayjs from 'dayjs/esm';

export interface IJourFerie {
  id: number;
  nom?: string | null;
  date?: dayjs.Dayjs | null;
  recurrent?: boolean | null;
}

export type NewJourFerie = Omit<IJourFerie, 'id'> & { id: null };
