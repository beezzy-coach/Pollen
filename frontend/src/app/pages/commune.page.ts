import { DatePipe, DecimalPipe } from '@angular/common';
import { Component, OnInit, inject, input, signal } from '@angular/core';
import { RiskBadgeComponent } from '../components/risk-badge.component';
import { ApiService } from '../core/api.service';
import { Commune, DayPollens, TAXONS } from '../core/models';

@Component({
  selector: 'app-commune-page',
  standalone: true,
  imports: [DatePipe, DecimalPipe, RiskBadgeComponent],
  template: `
    <h1>Pollens à {{ commune()?.name ?? '…' }}</h1>
    @if (days().length) {
      <div class="card">
        <table class="table">
          <thead>
            <tr>
              <th>Pollen</th>
              @for (d of days(); track d.date) { <th>{{ d.date | date: 'EEE d MMM' }}</th> }
            </tr>
          </thead>
          <tbody>
            @for (t of taxons; track t.value) {
              <tr>
                <td>{{ t.label }}</td>
                @for (d of days(); track d.date) {
                  <td>
                    <app-risk-badge [level]="levelOf(d, t.value)" />
                    <span class="muted"> {{ concentrationOf(d, t.value) | number: '1.0-0' }} g/m³</span>
                  </td>
                }
              </tr>
            }
          </tbody>
        </table>
      </div>
      <p class="muted">Niveaux de 0 (nul) à 5 (très élevé), pour une personne de sensibilité moyenne. g/m³ : grains de pollen par m³ d'air.</p>
      <!-- TODO: À implémenter par le développeur (POL-006) : légende de l'échelle 0 à 5 avec ses couleurs -->
    } @else {
      <p class="muted">Chargement…</p>
    }
  `,
})
export class CommunePage implements OnInit {
  private readonly api = inject(ApiService);
  /** Paramètre de route :insee (withComponentInputBinding). */
  readonly insee = input.required<string>();
  protected readonly taxons = TAXONS;
  protected readonly commune = signal<Commune | null>(null);
  protected readonly days = signal<DayPollens[]>([]);

  ngOnInit(): void {
    this.api.commune(this.insee()).subscribe((c) => this.commune.set(c));
    this.api.pollens(this.insee()).subscribe((d) => this.days.set(d));
  }

  protected levelOf(day: DayPollens, taxon: string): number {
    return day.pollens.find((p) => p.taxon === taxon)?.level ?? 0;
  }

  protected concentrationOf(day: DayPollens, taxon: string): number {
    return day.pollens.find((p) => p.taxon === taxon)?.concentration ?? 0;
  }
}
