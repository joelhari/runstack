import { Routes } from '@angular/router';

export const routes: Routes = [
  {
    path: 'home',
    loadComponent: () => import('./pages/home/home.page').then((m) => m.HomePage),
  },
  {
    path: 'activities',
    loadComponent: () => import('./pages/activities/activities.page').then((m) => m.ActivitiesPage),
  },
  {
    path: 'activities/activity/:id',
    loadComponent: () => import('./pages/activity/activity.page').then((m) => m.ActivityPage),
  },
  {
    path: '**',
    redirectTo: 'home',
  }
];
