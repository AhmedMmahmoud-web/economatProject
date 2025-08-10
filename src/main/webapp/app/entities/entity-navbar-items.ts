import NavbarItem from 'app/layouts/navbar/navbar-item.model';

export const EntityNavbarItems: NavbarItem[] = [
  {
    name: 'Employee',
    route: '/employee',
    translationKey: 'global.menu.entities.employee',
  },
  {
    name: 'Population',
    route: '/population',
    translationKey: 'global.menu.entities.population',
  },
  {
    name: 'GroupeEmploye',
    route: '/groupe-employe',
    translationKey: 'global.menu.entities.groupeEmploye',
  },
  {
    name: 'Produit',
    route: '/produit',
    translationKey: 'global.menu.entities.produit',
  },
  {
    name: 'JourOuvrable',
    route: '/jour-ouvrable',
    translationKey: 'global.menu.entities.jourOuvrable',
  },
  {
    name: 'JourFerie',
    route: '/jour-ferie',
    translationKey: 'global.menu.entities.jourFerie',
  },
  {
    name: 'Commande',
    route: '/commande',
    translationKey: 'global.menu.entities.commande',
  },
  {
    name: 'LigneCommande',
    route: '/ligne-commande',
    translationKey: 'global.menu.entities.ligneCommande',
  },
  {
    name: 'Facture',
    route: '/facture',
    translationKey: 'global.menu.entities.facture',
  },
];
