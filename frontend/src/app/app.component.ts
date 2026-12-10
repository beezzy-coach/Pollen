import { Component, inject } from '@angular/core';
import { RouterLink, RouterLinkActive, RouterOutlet } from '@angular/router';
import { ApiService } from './core/api.service';

@Component({
  selector: 'app-root',
  standalone: true,
  imports: [RouterOutlet, RouterLink, RouterLinkActive],
  template: `
    <header class="header">
      <a routerLink="/" class="brand">🌼 Pollen</a>
      <nav>
        <a routerLink="/tableau-de-bord" routerLinkActive="active">Mon risque</a>
        <a routerLink="/profil" routerLinkActive="active">Mes allergies</a>
        <a routerLink="/journal" routerLinkActive="active">Mon journal</a>
      </nav>
    </header>
    @if (api.usingMock()) {
      <div class="notice">⚠️ API injoignable : vous voyez des <strong>données de démonstration</strong>.</div>
    }
    <main><router-outlet /></main>
    <footer class="footer">
      Pollen donne une information, pas un avis médical. En cas de symptômes, consultez votre médecin.
      Données pollens : Copernicus Atmosphere Monitoring Service, via Open-Meteo.
    </footer>
  `,
  styles: `
    .header { display: flex; align-items: center; justify-content: space-between; gap: 1rem; padding: 0.8rem 1.5rem; background: var(--surface); border-bottom: 1px solid var(--line); }
    .brand { font-weight: 700; font-size: 1.2rem; color: var(--ink); text-decoration: none; }
    nav { display: flex; gap: 1rem; }
    nav a { color: var(--muted); text-decoration: none; }
    nav a.active { color: var(--accent); font-weight: 600; }
    .footer { max-width: 980px; margin: 2rem auto; padding: 0 1.5rem; font-size: 0.8rem; color: var(--muted); }
  `,
})
export class AppComponent {
  protected readonly api = inject(ApiService);
}
