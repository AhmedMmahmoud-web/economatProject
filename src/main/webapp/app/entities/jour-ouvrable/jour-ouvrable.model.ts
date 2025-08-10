import dayjs from 'dayjs/esm';

export interface IJourOuvrable {
  id: number;
  mois?: number | null;
  annee?: number | null;
  joursOuvrables?: string | null;
  date?: dayjs.Dayjs | null;
}

export type NewJourOuvrable = Omit<IJourOuvrable, 'id'> & { id: null };
