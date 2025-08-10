import dayjs from 'dayjs/esm';

import { ICommande, NewCommande } from './commande.model';

export const sampleWithRequiredData: ICommande = {
  id: 3263,
  numeroCommande: 'population du Québec hors bien que',
  dateCommande: dayjs('2025-07-17'),
  montantTotal: 27186.25,
};

export const sampleWithPartialData: ICommande = {
  id: 6427,
  numeroCommande: 'outre guide',
  dateCommande: dayjs('2025-07-17'),
  montantTotal: 28691.84,
};

export const sampleWithFullData: ICommande = {
  id: 32566,
  numeroCommande: 'plouf souhaiter',
  dateCommande: dayjs('2025-07-17'),
  montantTotal: 5527.55,
};

export const sampleWithNewData: NewCommande = {
  numeroCommande: 'camarade tant que',
  dateCommande: dayjs('2025-07-18'),
  montantTotal: 6779.04,
  id: null,
};

Object.freeze(sampleWithNewData);
Object.freeze(sampleWithRequiredData);
Object.freeze(sampleWithPartialData);
Object.freeze(sampleWithFullData);
