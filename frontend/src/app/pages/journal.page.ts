import { Component } from '@angular/core';

@Component({
  selector: 'app-journal-page',
  standalone: true,
  template: `
    <h1>Mon journal</h1>
    <div class="card">
      <p>Bientôt : notez chaque jour vos symptômes (nez, yeux, souffle) et comparez-les aux pollens de la journée.</p>
      <p class="muted">Vos données de santé ne seront jamais partagées ni utilisées à d'autres fins.</p>
    </div>
    <!-- TODO: À implémenter par le développeur (POL-016) : saisie quotidienne des symptômes -->
  `,
})
export class JournalPage {}
