import { DatePipe } from '@angular/common';
import { Component, OnInit, inject, signal } from '@angular/core';
import { RouterLink } from '@angular/router';
import { RiskBadgeComponent } from '../components/risk-badge.component';
import { ApiService } from '../core/api.service';
import { Profile, Risk } from '../core/models';

@Component({
  selector: 'app-dashboard-page',
  standalone: true,
  imports: [DatePipe, RouterLink, RiskBadgeComponent],
  template: `
    <h1>Bonjour {{ profile()?.displayName }} 👋</h1>
    @if (profile(); as p) {
      @if (!p.commune) {
        <p class="card">Choisissez d'abord votre commune dans <a routerLink="/profil">Mes allergies</a>.</p>
      } @else if (risks().length) {
        <section class="card today">
          <p class="muted">Aujourd'hui à {{ p.commune?.name }}</p>
          <app-risk-badge [level]="risks()[0].level" [large]="true" />
          <ul>
            @for (reason of risks()[0].reasons; track reason) { <li>{{ reason }}</li> }
          </ul>
        </section>

        <h2>Les prochains jours</h2>
        <div class="grid">
          @for (r of risks().slice(1); track r.date) {
            <div class="card">
              <p class="muted">{{ r.date | date: 'EEEE d MMMM' }}</p>
              <app-risk-badge [level]="r.level" />
              @if (r.mainTaxonLabel) { <p>{{ r.mainTaxonLabel }}</p> }
            </div>
          }
        </div>
        <!-- TODO: À implémenter par le développeur (POL-009) : conseils pratiques selon le niveau (aérer, sport, lessive…) -->
      }
    }
  `,
  styles: `
    .today { text-align: center; }
    .today ul { text-align: left; max-width: 560px; margin: 1rem auto 0; }
  `,
})
export class DashboardPage implements OnInit {
  private readonly api = inject(ApiService);
  protected readonly profile = signal<Profile | null>(null);
  protected readonly risks = signal<Risk[]>([]);

  ngOnInit(): void {
    this.api.profile().subscribe((p) => this.profile.set(p));
    this.api.risk(4).subscribe((r) => this.risks.set(r));
  }
}
