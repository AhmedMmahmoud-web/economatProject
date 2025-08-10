import dayjs from 'dayjs/esm';
import { IEmployee } from 'app/entities/employee/employee.model';

export interface ICommande {
  id: number;
  numeroCommande?: string | null;
  dateCommande?: dayjs.Dayjs | null;
  montantTotal?: number | null;
  employee?: Pick<IEmployee, 'id' | 'matricule'> | null;
}

export type NewCommande = Omit<ICommande, 'id'> & { id: null };
