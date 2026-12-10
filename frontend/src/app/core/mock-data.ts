import { Commune, DayPollens, Profile, Risk, Taxon } from './models';

// Données factices utilisées quand l'API ne répond pas (ou en version de démonstration).

const today = new Date();
const day = (offset: number) => {
  const d = new Date(today);
  d.setDate(d.getDate() + offset);
  return d.toISOString().slice(0, 10);
};

export const MOCK_COMMUNES: Commune[] = [
  { insee: '69123', name: 'Lyon', postalCode: '69001', latitude: 45.764, longitude: 4.8357 },
  { insee: '38185', name: 'Grenoble', postalCode: '38000', latitude: 45.1885, longitude: 5.7245 },
  { insee: '34172', name: 'Montpellier', postalCode: '34000', latitude: 43.6108, longitude: 3.8767 },
  { insee: '75056', name: 'Paris', postalCode: '75001', latitude: 48.8566, longitude: 2.3522 },
];

const LEVELS: Record<Taxon, [string, number[]]> = {
  AULNE: ['Aulne', [0, 0, 0, 0]],
  BOULEAU: ['Bouleau', [12, 8, 3, 9]],
  GRAMINEES: ['Graminées', [42, 55, 18, 47]],
  ARMOISE: ['Armoise', [0, 0, 0, 0]],
  OLIVIER: ['Olivier', [0, 0, 0, 0]],
  AMBROISIE: ['Ambroisie', [0, 0, 0, 0]],
};
const THRESHOLDS: Record<Taxon, number[]> = {
  AULNE: [1, 10, 30, 60, 150],
  BOULEAU: [1, 10, 40, 80, 200],
  GRAMINEES: [1, 10, 30, 50, 100],
  ARMOISE: [1, 5, 10, 20, 40],
  OLIVIER: [1, 10, 50, 100, 200],
  AMBROISIE: [1, 5, 10, 20, 40],
};

export const MOCK_POLLENS: DayPollens[] = [0, 1, 2, 3].map((i) => ({
  date: day(i),
  pollens: (Object.keys(LEVELS) as Taxon[]).map((taxon) => {
    const concentration = LEVELS[taxon][1][i];
    return {
      taxon,
      label: LEVELS[taxon][0],
      concentration,
      level: THRESHOLDS[taxon].filter((t) => concentration >= t).length,
    };
  }),
}));

export const MOCK_PROFILE: Profile = {
  displayName: 'Inès',
  email: 'demo@pollen.dev',
  commune: MOCK_COMMUNES[0],
  alertThreshold: 3,
  allergies: [
    { taxon: 'GRAMINEES', sensitivity: 'FORTE' },
    { taxon: 'BOULEAU', sensitivity: 'MOYENNE' },
  ],
};

export const MOCK_RISK: Risk[] = [
  { level: 4, reasons: ['Graminées : 42 grains/m³, niveau 4 compte tenu de votre sensibilité.'] },
  { level: 5, reasons: ['Graminées : 55 grains/m³, niveau 5 compte tenu de votre sensibilité.'] },
  { level: 3, reasons: ['Graminées : 18 grains/m³, niveau 3 compte tenu de votre sensibilité.'] },
  { level: 4, reasons: ['Graminées : 47 grains/m³, niveau 4 compte tenu de votre sensibilité.'] },
].map((r, i) => ({
  date: day(i),
  level: r.level,
  label: ['Nul', 'Très faible', 'Faible', 'Moyen', 'Élevé', 'Très élevé'][r.level],
  mainTaxon: 'GRAMINEES',
  mainTaxonLabel: 'Graminées',
  reasons: r.reasons,
}));
