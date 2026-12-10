// Formes des réponses JSON de l'API (voir la page Architecture du wiki).

export type Taxon = 'AULNE' | 'BOULEAU' | 'GRAMINEES' | 'ARMOISE' | 'OLIVIER' | 'AMBROISIE';
export type Sensitivity = 'FAIBLE' | 'MOYENNE' | 'FORTE';

export const TAXONS: { value: Taxon; label: string }[] = [
  { value: 'AULNE', label: 'Aulne' },
  { value: 'BOULEAU', label: 'Bouleau' },
  { value: 'GRAMINEES', label: 'Graminées' },
  { value: 'ARMOISE', label: 'Armoise' },
  { value: 'OLIVIER', label: 'Olivier' },
  { value: 'AMBROISIE', label: 'Ambroisie' },
];

export interface Commune {
  insee: string;
  name: string;
  postalCode: string;
  latitude: number;
  longitude: number;
}

export interface PollenLevel {
  taxon: Taxon;
  label: string;
  concentration: number;
  level: number;
}

export interface DayPollens {
  date: string;
  pollens: PollenLevel[];
}

export interface Allergy {
  taxon: Taxon;
  sensitivity: Sensitivity;
}

export interface Profile {
  displayName: string;
  email: string;
  commune: Commune | null;
  alertThreshold: number;
  allergies: Allergy[];
}

export interface Risk {
  date: string;
  level: number;
  label: string;
  mainTaxon: Taxon | null;
  mainTaxonLabel: string | null;
  reasons: string[];
}

/** Couleurs des niveaux 0 à 5 (règle R-06). */
export const LEVEL_COLORS = ['#e5e7eb', '#4ade80', '#a3e635', '#facc15', '#fb923c', '#ef4444'];
export const LEVEL_LABELS = ['Nul', 'Très faible', 'Faible', 'Moyen', 'Élevé', 'Très élevé'];
