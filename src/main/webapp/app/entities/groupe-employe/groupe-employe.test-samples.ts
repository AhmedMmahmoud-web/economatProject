import { IGroupeEmploye, NewGroupeEmploye } from './groupe-employe.model';

export const sampleWithRequiredData: IGroupeEmploye = {
  id: 12860,
  nom: 'de la part de',
  ordreDistribution: 26751,
};

export const sampleWithPartialData: IGroupeEmploye = {
  id: 24403,
  nom: 'alors que',
  description: 'chez',
  ordreDistribution: 8367,
};

export const sampleWithFullData: IGroupeEmploye = {
  id: 10534,
  nom: 'résister géométrique hors de',
  description: 'autrefois',
  ordreDistribution: 16681,
};

export const sampleWithNewData: NewGroupeEmploye = {
  nom: 'commis de cuisine énorme plic',
  ordreDistribution: 28929,
  id: null,
};

Object.freeze(sampleWithNewData);
Object.freeze(sampleWithRequiredData);
Object.freeze(sampleWithPartialData);
Object.freeze(sampleWithFullData);
