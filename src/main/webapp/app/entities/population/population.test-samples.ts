import { IPopulation, NewPopulation } from './population.model';

export const sampleWithRequiredData: IPopulation = {
  id: 14696,
  nom: 'blême',
  quotaMensuel: 29353,
};

export const sampleWithPartialData: IPopulation = {
  id: 2404,
  nom: 'pour que',
  description: 'maintenant sous couleur de alors que',
  quotaMensuel: 32200,
};

export const sampleWithFullData: IPopulation = {
  id: 11357,
  nom: 'de façon à ce que',
  description: 'dans la mesure où',
  quotaMensuel: 25624,
};

export const sampleWithNewData: NewPopulation = {
  nom: 'au lieu de',
  quotaMensuel: 28097,
  id: null,
};

Object.freeze(sampleWithNewData);
Object.freeze(sampleWithRequiredData);
Object.freeze(sampleWithPartialData);
Object.freeze(sampleWithFullData);
