import dayjs from 'dayjs/esm';

import { IJourFerie, NewJourFerie } from './jour-ferie.model';

export const sampleWithRequiredData: IJourFerie = {
  id: 2473,
  nom: 'touchant vroum',
  date: dayjs('2025-07-17'),
  recurrent: true,
};

export const sampleWithPartialData: IJourFerie = {
  id: 5154,
  nom: 'commis de cuisine athlète si bien que',
  date: dayjs('2025-07-17'),
  recurrent: false,
};

export const sampleWithFullData: IJourFerie = {
  id: 4932,
  nom: 'ding présidence vers',
  date: dayjs('2025-07-18'),
  recurrent: true,
};

export const sampleWithNewData: NewJourFerie = {
  nom: 'équipe de recherche durer',
  date: dayjs('2025-07-17'),
  recurrent: true,
  id: null,
};

Object.freeze(sampleWithNewData);
Object.freeze(sampleWithRequiredData);
Object.freeze(sampleWithPartialData);
Object.freeze(sampleWithFullData);
