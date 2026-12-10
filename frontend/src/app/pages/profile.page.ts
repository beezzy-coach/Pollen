import { Component, OnInit, inject, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { ApiService } from '../core/api.service';
import { Allergy, Profile, Sensitivity, TAXONS, Taxon } from '../core/models';

interface Row {
  taxon: Taxon;
  label: string;
  selected: boolean;
  sensitivity: Sensitivity;
}

@Component({
  selector: 'app-profile-page',
  standalone: true,
  imports: [FormsModule],
  template: `
    <h1>Mes allergies</h1>
    @if (profile(); as p) {
      <p class="muted">Commune : <strong>{{ p.commune?.name ?? 'non choisie' }}</strong></p>
      <!-- TODO: À implémenter par le développeur (POL-007) : changer de commune depuis cette page -->
      <form class="card" (ngSubmit)="save()">
        <p>Cochez les pollens auxquels vous êtes allergique et indiquez votre sensibilité.</p>
        @for (row of rows; track row.taxon) {
          <div class="row">
            <label><input type="checkbox" [(ngModel)]="row.selected" [name]="'sel-' + row.taxon"> {{ row.label }}</label>
            <select [(ngModel)]="row.sensitivity" [name]="'sens-' + row.taxon" [disabled]="!row.selected"
                    [attr.aria-label]="'Sensibilité ' + row.label">
              <option value="FAIBLE">Faible</option>
              <option value="MOYENNE">Moyenne</option>
              <option value="FORTE">Forte</option>
            </select>
          </div>
        }
        <button class="button" type="submit" [disabled]="saving()">Enregistrer</button>
        @if (message()) { <p role="status">{{ message() }}</p> }
      </form>
    }
  `,
  styles: `
    .row { display: flex; justify-content: space-between; align-items: center; max-width: 420px; padding: 0.4rem 0; border-bottom: 1px solid var(--line); }
    form .button { margin-top: 1rem; }
  `,
})
export class ProfilePage implements OnInit {
  private readonly api = inject(ApiService);
  protected readonly profile = signal<Profile | null>(null);
  protected readonly saving = signal(false);
  protected readonly message = signal('');
  protected rows: Row[] = [];

  ngOnInit(): void {
    this.api.profile().subscribe((p) => {
      this.profile.set(p);
      this.rows = TAXONS.map((t) => {
        const existing = p.allergies.find((a) => a.taxon === t.value);
        return { taxon: t.value, label: t.label, selected: !!existing, sensitivity: existing?.sensitivity ?? 'MOYENNE' };
      });
    });
  }

  protected save(): void {
    const allergies: Allergy[] = this.rows.filter((r) => r.selected).map((r) => ({ taxon: r.taxon, sensitivity: r.sensitivity }));
    this.saving.set(true);
    this.api.saveAllergies(allergies).subscribe({
      next: (p) => {
        this.profile.set(p);
        this.message.set('Vos allergies sont enregistrées.');
        this.saving.set(false);
      },
      error: () => {
        this.message.set("L'enregistrement a échoué, réessayez.");
        this.saving.set(false);
      },
    });
  }
}
