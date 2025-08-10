import { Routes } from '@angular/router';

import { UserRouteAccessService } from 'app/core/auth/user-route-access.service';
import { ASC } from 'app/config/navigation.constants';
import GroupeEmployeResolve from './route/groupe-employe-routing-resolve.service';

const groupeEmployeRoute: Routes = [
  {
    path: '',
    loadComponent: () => import('./list/groupe-employe.component').then(m => m.GroupeEmployeComponent),
    data: {
      defaultSort: `id,${ASC}`,
    },
    canActivate: [UserRouteAccessService],
  },
  {
    path: ':id/view',
    loadComponent: () => import('./detail/groupe-employe-detail.component').then(m => m.GroupeEmployeDetailComponent),
    resolve: {
      groupeEmploye: GroupeEmployeResolve,
    },
    canActivate: [UserRouteAccessService],
  },
  {
    path: 'new',
    loadComponent: () => import('./update/groupe-employe-update.component').then(m => m.GroupeEmployeUpdateComponent),
    resolve: {
      groupeEmploye: GroupeEmployeResolve,
    },
    canActivate: [UserRouteAccessService],
  },
  {
    path: ':id/edit',
    loadComponent: () => import('./update/groupe-employe-update.component').then(m => m.GroupeEmployeUpdateComponent),
    resolve: {
      groupeEmploye: GroupeEmployeResolve,
    },
    canActivate: [UserRouteAccessService],
  },
];

export default groupeEmployeRoute;
