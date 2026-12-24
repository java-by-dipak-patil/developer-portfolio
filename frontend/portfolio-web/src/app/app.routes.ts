import { Routes } from '@angular/router';
import { PublicLayout } from './layout/public-layout/public-layout';

export const routes: Routes = [
  // Admin area: its own layout, lazy-loaded, so public visitors never download admin code.
  // Listed first: the public '**' route below would otherwise match /admin.
  { path: 'admin', loadChildren: () => import('./admin/admin.routes').then(m => m.ADMIN_ROUTES) },

  {
    path: '',
    component: PublicLayout,
    children: [
      { path: '', title: 'Home', loadComponent: () => import('./pages/home/home').then(m => m.Home) },
      { path: 'skills', title: 'Skills', loadComponent: () => import('./pages/skills/skills').then(m => m.Skills) },
      { path: 'experience', title: 'Experience', loadComponent: () => import('./pages/experience/experience').then(m => m.Experience) },
      { path: 'projects', title: 'Projects', loadComponent: () => import('./pages/projects/projects').then(m => m.Projects) },
      { path: 'education', title: 'Education', loadComponent: () => import('./pages/education/education').then(m => m.Education) },
      { path: 'certifications', title: 'Certifications', loadComponent: () => import('./pages/certifications/certifications').then(m => m.Certifications) },
      { path: 'contact', title: 'Contact', loadComponent: () => import('./pages/contact/contact').then(m => m.Contact) },
      { path: '**', title: 'Page not found', loadComponent: () => import('./pages/not-found/not-found').then(m => m.NotFound) },
    ],
  },
];
