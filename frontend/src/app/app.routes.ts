import { Routes } from '@angular/router';
import { CommunePage } from './pages/commune.page';
import { DashboardPage } from './pages/dashboard.page';
import { HomePage } from './pages/home.page';
import { JournalPage } from './pages/journal.page';
import { ProfilePage } from './pages/profile.page';

export const routes: Routes = [
  { path: '', component: HomePage, title: 'Pollen' },
  { path: 'tableau-de-bord', component: DashboardPage, title: 'Mon risque — Pollen' },
  { path: 'commune/:insee', component: CommunePage, title: 'Pollens de ma commune — Pollen' },
  { path: 'profil', component: ProfilePage, title: 'Mes allergies — Pollen' },
  { path: 'journal', component: JournalPage, title: 'Mon journal — Pollen' },
  // TODO: À implémenter par le développeur (POL-001) : page 404 personnalisée (route '**')
];
