import { IPopulation } from 'app/entities/population/population.model';
import { IGroupeEmploye } from 'app/entities/groupe-employe/groupe-employe.model';

export interface IEmployee {
  id: number;
  nom?: string | null;
  prenom?: string | null;
  email?: string | null;
  matricule?: number | null;
  tel?: number | null;
  magasin?: string | null;
  quotaMensuel?: number | null;
  population?: Pick<IPopulation, 'id' | 'nom' | 'quotaMensuel'> | null;
  groupe?: Pick<IGroupeEmploye, 'id' | 'nom'> | null;
}

export type NewEmployee = Omit<IEmployee, 'id'> & { id: null };
