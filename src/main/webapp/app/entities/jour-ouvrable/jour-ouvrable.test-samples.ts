import dayjs from 'dayjs/esm';

import { IJourOuvrable, NewJourOuvrable } from './jour-ouvrable.model';

export const sampleWithRequiredData: IJourOuvrable = {
  id: 21420,
  mois: 10,
  annee: 29451,
  joursOuvrables: 'incorporer d’autant que dès que',
  date: dayjs('2025-07-17'),
};

export const sampleWithPartialData: IJourOuvrable = {
  id: 26070,
  mois: 3,
  annee: 5604,
  joursOuvrables: 'enfin',
  date: dayjs('2025-07-18'),
};

export const sampleWithFullData: IJourOuvrable = {
  id: 22573,
  mois: 7,
  annee: 24835,
  joursOuvrables: 'groin groin si bien que revêtir',
  date: dayjs('2025-07-18'),
};

export const sampleWithNewData: NewJourOuvrable = {
  mois: 11,
  annee: 6648,
  joursOuvrables: 'classer devoir du côté de',
  date: dayjs('2025-07-18'),
  id: null,
};

Object.freeze(sampleWithNewData);
Object.freeze(sampleWithRequiredData);
Object.freeze(sampleWithPartialData);
Object.freeze(sampleWithFullData);
