import { Routes } from '@angular/router';

import { UserRouteAccessService } from 'app/core/auth/user-route-access.service';
import { ASC } from 'app/config/navigation.constants';
import LigneCommandeResolve from './route/ligne-commande-routing-resolve.service';

const ligneCommandeRoute: Routes = [
  {
    path: '',
    loadComponent: () => import('./list/ligne-commande.component').then(m => m.LigneCommandeComponent),
    data: {
      defaultSort: `id,${ASC}`,
    },
    canActivate: [UserRouteAccessService],
  },
  {
    path: ':id/view',
    loadComponent: () => import('./detail/ligne-commande-detail.component').then(m => m.LigneCommandeDetailComponent),
    resolve: {
      ligneCommande: LigneCommandeResolve,
    },
    canActivate: [UserRouteAccessService],
  },
  {
    path: 'new',
    loadComponent: () => import('./update/ligne-commande-update.component').then(m => m.LigneCommandeUpdateComponent),
    resolve: {
      ligneCommande: LigneCommandeResolve,
    },
    canActivate: [UserRouteAccessService],
  },
  {
    path: ':id/edit',
    loadComponent: () => import('./update/ligne-commande-update.component').then(m => m.LigneCommandeUpdateComponent),
    resolve: {
      ligneCommande: LigneCommandeResolve,
    },
    canActivate: [UserRouteAccessService],
  },
];

export default ligneCommandeRoute;
