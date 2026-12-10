package fr.pollen.domain;

/** Sensibilité déclarée par la personne pour un pollen (règle R-02). */
public enum Sensitivity {
    FAIBLE(-1),
    MOYENNE(0),
    FORTE(1);

    private final int adjustment;

    Sensitivity(int adjustment) {
        this.adjustment = adjustment;
    }

    /** Ajustement appliqué au niveau du pollen, uniquement quand ce niveau est supérieur à 0. */
    public int adjustment() {
        return adjustment;
    }
}
