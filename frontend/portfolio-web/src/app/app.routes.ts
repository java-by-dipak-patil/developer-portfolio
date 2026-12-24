import { Routes } from '@angular/router';

export const routes: Routes = [
  { path: '', title: 'Home', loadComponent: () => import('./pages/home/home').then(m => m.Home) },
  { path: 'skills', title: 'Skills', loadComponent: () => import('./pages/skills/skills').then(m => m.Skills) },
  { path: 'experience', title: 'Experience', loadComponent: () => import('./pages/experience/experience').then(m => m.Experience) },
  { path: 'projects', title: 'Projects', loadComponent: () => import('./pages/projects/projects').then(m => m.Projects) },
  { path: 'education', title: 'Education', loadComponent: () => import('./pages/education/education').then(m => m.Education) },
  { path: 'certifications', title: 'Certifications', loadComponent: () => import('./pages/certifications/certifications').then(m => m.Certifications) },
  { path: 'contact', title: 'Contact', loadComponent: () => import('./pages/contact/contact').then(m => m.Contact) },
  { path: '**', title: 'Page not found', loadComponent: () => import('./pages/not-found/not-found').then(m => m.NotFound) }
];