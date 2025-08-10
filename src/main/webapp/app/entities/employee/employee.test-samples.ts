import { IEmployee, NewEmployee } from './employee.model';

export const sampleWithRequiredData: IEmployee = {
  id: 8899,
  nom: 'antique garantir',
  prenom: 'corps enseignant jeune enfant fidèle',
  email: 'Severin41@hotmail.fr',
  matricule: 25930,
  tel: 3056,
};

export const sampleWithPartialData: IEmployee = {
  id: 15019,
  nom: 'généraliser',
  prenom: 'camarade insuffisamment inspirer',
  email: 'Estelle24@yahoo.fr',
  matricule: 31320,
  tel: 9647,
};

export const sampleWithFullData: IEmployee = {
  id: 19019,
  nom: 'alentour lors au-dessus',
  prenom: 'main-d’œuvre maigre',
  email: 'Megane.Meyer46@gmail.com',
  matricule: 16249,
  tel: 31978,
};

export const sampleWithNewData: NewEmployee = {
  nom: 'trop',
  prenom: 'comment lorsque bang',
  email: 'Solange.Vasseur41@yahoo.fr',
  matricule: 24847,
  tel: 27800,
  id: null,
};

Object.freeze(sampleWithNewData);
Object.freeze(sampleWithRequiredData);
Object.freeze(sampleWithPartialData);
Object.freeze(sampleWithFullData);
