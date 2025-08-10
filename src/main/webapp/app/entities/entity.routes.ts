import { Routes } from '@angular/router';

const routes: Routes = [
  {
    path: 'authority',
    data: { pageTitle: 'economatApp.adminAuthority.home.title' },
    loadChildren: () => import('./admin/authority/authority.routes'),
  },
  {
    path: 'employee',
    data: { pageTitle: 'economatApp.employee.home.title' },
    loadChildren: () => import('./employee/employee.routes'),
  },
  {
    path: 'population',
    data: { pageTitle: 'economatApp.population.home.title' },
    loadChildren: () => import('./population/population.routes'),
  },
  {
    path: 'groupe-employe',
    data: { pageTitle: 'economatApp.groupeEmploye.home.title' },
    loadChildren: () => import('./groupe-employe/groupe-employe.routes'),
  },
  {
    path: 'produit',
    data: { pageTitle: 'economatApp.produit.home.title' },
    loadChildren: () => import('./produit/produit.routes'),
  },
  {
    path: 'jour-ouvrable',
    data: { pageTitle: 'economatApp.jourOuvrable.home.title' },
    loadChildren: () => import('./jour-ouvrable/jour-ouvrable.routes'),
  },
  {
    path: 'jour-ferie',
    data: { pageTitle: 'economatApp.jourFerie.home.title' },
    loadChildren: () => import('./jour-ferie/jour-ferie.routes'),
  },
  {
    path: 'commande',
    data: { pageTitle: 'economatApp.commande.home.title' },
    loadChildren: () => import('./commande/commande.routes'),
  },
  {
    path: 'ligne-commande',
    data: { pageTitle: 'economatApp.ligneCommande.home.title' },
    loadChildren: () => import('./ligne-commande/ligne-commande.routes'),
  },
  {
    path: 'facture',
    data: { pageTitle: 'economatApp.facture.home.title' },
    loadChildren: () => import('./facture/facture.routes'),
  },
  /* jhipster-needle-add-entity-route - JHipster will add entity modules routes here */
];

export default routes;
