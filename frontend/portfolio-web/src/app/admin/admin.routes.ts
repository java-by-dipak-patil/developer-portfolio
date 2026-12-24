import { Routes } from '@angular/router';
import { authGuard } from '../core/auth/auth.guard';
import { AdminLayout } from './layout/admin-layout';

/** Everything under /admin. Loaded only when someone visits /admin. */
export const ADMIN_ROUTES: Routes = [
  { path: 'login', title: 'Admin · Log in', loadComponent: () => import('./login/login').then(m => m.Login) },
  {
    path: '',
    component: AdminLayout,
    canActivate: [authGuard],
    children: [
      { path: '', title: 'Admin · Dashboard', loadComponent: () => import('./dashboard/dashboard').then(m => m.Dashboard) },
      { path: 'profile', title: 'Admin · Profile', loadComponent: () => import('./profile/profile-editor').then(m => m.ProfileEditor) },
      { path: 'skills', title: 'Admin · Skills', loadComponent: () => import('./skills/skills-admin').then(m => m.SkillsAdmin) },
      { path: 'experience', title: 'Admin · Experience', loadComponent: () => import('./experience/experience-admin').then(m => m.ExperienceAdmin) },
      { path: 'projects', title: 'Admin · Projects', loadComponent: () => import('./projects/projects-admin').then(m => m.ProjectsAdmin) },
      { path: 'education', title: 'Admin · Education', loadComponent: () => import('./education/education-admin').then(m => m.EducationAdmin) },
      { path: 'certifications', title: 'Admin · Certifications', loadComponent: () => import('./certifications/certifications-admin').then(m => m.CertificationsAdmin) },
      { path: 'inbox', title: 'Admin · Inbox', loadComponent: () => import('./inbox/inbox').then(m => m.Inbox) },
    ],
  },
];
