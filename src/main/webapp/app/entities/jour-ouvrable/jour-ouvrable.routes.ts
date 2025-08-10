import { Routes } from '@angular/router';

import { UserRouteAccessService } from 'app/core/auth/user-route-access.service';
import { ASC } from 'app/config/navigation.constants';
import JourOuvrableResolve from './route/jour-ouvrable-routing-resolve.service';

const jourOuvrableRoute: Routes = [
  {
    path: '',
    loadComponent: () => import('./list/jour-ouvrable.component').then(m => m.JourOuvrableComponent),
    data: {
      defaultSort: `id,${ASC}`,
    },
    canActivate: [UserRouteAccessService],
  },
  {
    path: ':id/view',
    loadComponent: () => import('./detail/jour-ouvrable-detail.component').then(m => m.JourOuvrableDetailComponent),
    resolve: {
      jourOuvrable: JourOuvrableResolve,
    },
    canActivate: [UserRouteAccessService],
  },
  {
    path: 'new',
    loadComponent: () => import('./update/jour-ouvrable-update.component').then(m => m.JourOuvrableUpdateComponent),
    resolve: {
      jourOuvrable: JourOuvrableResolve,
    },
    canActivate: [UserRouteAccessService],
  },
  {
    path: ':id/edit',
    loadComponent: () => import('./update/jour-ouvrable-update.component').then(m => m.JourOuvrableUpdateComponent),
    resolve: {
      jourOuvrable: JourOuvrableResolve,
    },
    canActivate: [UserRouteAccessService],
  },
];

export default jourOuvrableRoute;
