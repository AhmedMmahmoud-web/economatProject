import { Routes } from '@angular/router';

import { UserRouteAccessService } from 'app/core/auth/user-route-access.service';
import { ASC } from 'app/config/navigation.constants';
import JourFerieResolve from './route/jour-ferie-routing-resolve.service';

const jourFerieRoute: Routes = [
  {
    path: '',
    loadComponent: () => import('./list/jour-ferie.component').then(m => m.JourFerieComponent),
    data: {
      defaultSort: `id,${ASC}`,
    },
    canActivate: [UserRouteAccessService],
  },
  {
    path: ':id/view',
    loadComponent: () => import('./detail/jour-ferie-detail.component').then(m => m.JourFerieDetailComponent),
    resolve: {
      jourFerie: JourFerieResolve,
    },
    canActivate: [UserRouteAccessService],
  },
  {
    path: 'new',
    loadComponent: () => import('./update/jour-ferie-update.component').then(m => m.JourFerieUpdateComponent),
    resolve: {
      jourFerie: JourFerieResolve,
    },
    canActivate: [UserRouteAccessService],
  },
  {
    path: ':id/edit',
    loadComponent: () => import('./update/jour-ferie-update.component').then(m => m.JourFerieUpdateComponent),
    resolve: {
      jourFerie: JourFerieResolve,
    },
    canActivate: [UserRouteAccessService],
  },
];

export default jourFerieRoute;
