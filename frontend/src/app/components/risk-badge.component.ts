import { Component, computed, input } from '@angular/core';
import { LEVEL_COLORS, LEVEL_LABELS } from '../core/models';

/** Pastille de niveau de risque (0 à 5) : couleur + libellé, jamais la couleur seule. */
@Component({
  selector: 'app-risk-badge',
  standalone: true,
  template: `<span class="badge" [class.large]="large()" [style.background]="color()" [style.color]="textColor()">
    {{ level() }} · {{ label() }}</span>`,
  styles: `
    .badge { display: inline-block; padding: 0.15rem 0.6rem; border-radius: 999px; font-weight: 600; font-size: 0.85rem; white-space: nowrap; }
    .large { font-size: 1.4rem; padding: 0.4rem 1rem; }
  `,
})
export class RiskBadgeComponent {
  readonly level = input.required<number>();
  readonly large = input(false);
  protected readonly color = computed(() => LEVEL_COLORS[this.level()] ?? LEVEL_COLORS[0]);
  protected readonly label = computed(() => LEVEL_LABELS[this.level()] ?? '?');
  protected readonly textColor = computed(() => (this.level() >= 5 ? '#ffffff' : '#1f2933'));
}
