import dayjs from 'dayjs/esm';

import { IFacture, NewFacture } from './facture.model';

export const sampleWithRequiredData: IFacture = {
  id: 28182,
  numeroFacture: 'entre-temps',
  dateFacture: dayjs('2025-07-18'),
  montantHT: 23648.22,
  montantTTC: 8655.09,
  tauxTVA: 15540.95,
};

export const sampleWithPartialData: IFacture = {
  id: 23416,
  numeroFacture: 'personnel professionnel',
  dateFacture: dayjs('2025-07-17'),
  montantHT: 17271.11,
  montantTTC: 21322.42,
  tauxTVA: 24406.4,
};

export const sampleWithFullData: IFacture = {
  id: 4844,
  numeroFacture: 'lorsque dedans membre de l’équipe',
  dateFacture: dayjs('2025-07-18'),
  montantHT: 361.23,
  montantTTC: 28830.39,
  tauxTVA: 20275.48,
};

export const sampleWithNewData: NewFacture = {
  numeroFacture: 'clac sitôt que altruiste',
  dateFacture: dayjs('2025-07-18'),
  montantHT: 7693.41,
  montantTTC: 11044.01,
  tauxTVA: 8637.64,
  id: null,
};

Object.freeze(sampleWithNewData);
Object.freeze(sampleWithRequiredData);
Object.freeze(sampleWithPartialData);
Object.freeze(sampleWithFullData);
