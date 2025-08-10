import { IProduit, NewProduit } from './produit.model';

export const sampleWithRequiredData: IProduit = {
  id: 10819,
  nom: 'avoir agréable broum',
  prix: 7602.47,
  stock: 26257,
};

export const sampleWithPartialData: IProduit = {
  id: 15214,
  nom: 'résulter',
  description: 'hôte avare concentrer',
  prix: 1585.4,
  stock: 19436,
};

export const sampleWithFullData: IProduit = {
  id: 2644,
  nom: 'en plus de comme aïe',
  description: 'nonobstant impromptu mairie',
  prix: 24845.41,
  stock: 8354,
};

export const sampleWithNewData: NewProduit = {
  nom: 'agréable loufoque',
  prix: 11078.62,
  stock: 7047,
  id: null,
};

Object.freeze(sampleWithNewData);
Object.freeze(sampleWithRequiredData);
Object.freeze(sampleWithPartialData);
Object.freeze(sampleWithFullData);
