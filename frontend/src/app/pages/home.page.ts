import { Component, inject, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { RouterLink } from '@angular/router';
import { ApiService } from '../core/api.service';
import { Commune } from '../core/models';

@Component({
  selector: 'app-home-page',
  standalone: true,
  imports: [FormsModule, RouterLink],
  template: `
    <section class="hero">
      <h1>Allergique aux pollens ?</h1>
      <p class="lead">Pollen croise les pollens, la pluie et l'ozone de votre commune avec <strong>vos</strong> allergies,
        et vous prévient avant que les symptômes n'arrivent.</p>
      <a class="button" routerLink="/tableau-de-bord">Voir mon risque du jour</a>
    </section>

    <section class="card">
      <h2>Les pollens dans ma commune</h2>
      <label for="search">Nom de la commune</label>
      <input id="search" type="search" [(ngModel)]="query" (ngModelChange)="search($event)"
             placeholder="ex. Lyon" autocomplete="off">
      <ul class="results">
        @for (c of results(); track c.insee) {
          <li><a [routerLink]="['/commune', c.insee]">{{ c.name }}</a> <span class="muted">({{ c.postalCode }})</span></li>
        } @empty {
          @if (query.trim().length >= 2) { <li class="muted">Aucune commune trouvée.</li> }
        }
      </ul>
    </section>
  `,
  styles: `
    .hero { text-align: center; padding: 1.5rem 0 2rem; }
    .lead { max-width: 620px; margin: 0 auto 1.5rem; color: var(--muted); font-size: 1.1rem; }
    label { display: block; font-weight: 500; margin-bottom: 0.3rem; }
    input { width: 100%; max-width: 360px; }
    .results { list-style: none; padding: 0; }
    .results li { padding: 0.4rem 0; }
  `,
})
export class HomePage {
  private readonly api = inject(ApiService);
  protected query = '';
  protected readonly results = signal<Commune[]>([]);

  protected search(value: string): void {
    // TODO: À implémenter par le développeur (POL-002)
    // Attendre 300 ms après la dernière frappe (debounce) et annuler la requête précédente.
    if (value.trim().length < 2) {
      this.results.set([]);
      return;
    }
    this.api.searchCommunes(value).subscribe((list) => this.results.set(list));
  }
}
