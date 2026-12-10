import { Routes } from '@angular/router';
import { DashboardComponent } from './features/dashboard/components/dashboard/dashboard.component';

export const routes: Routes = [
  {
    path: '',
    component: DashboardComponent
  },
  {
    path: 'students/:studentId',
    component: DashboardComponent
  },
  {
    path: '**',
    redirectTo: ''
  }
];
