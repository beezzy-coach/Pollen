package fr.pollen.domain;

/** Échelle de risque de 0 à 5, sur le modèle de l'échelle du RNSA. */
public enum RiskLevel {
    NUL(0, "Nul"),
    TRES_FAIBLE(1, "Très faible"),
    FAIBLE(2, "Faible"),
    MOYEN(3, "Moyen"),
    ELEVE(4, "Élevé"),
    TRES_ELEVE(5, "Très élevé");

    public static final int MAX = 5;

    private final int value;
    private final String label;

    RiskLevel(int value, String label) {
        this.value = value;
        this.label = label;
    }

    public int value() {
        return value;
    }

    public String label() {
        return label;
    }

    /** Niveau correspondant à une valeur, bornée entre 0 et 5. */
    public static RiskLevel of(int value) {
        int bounded = Math.max(0, Math.min(MAX, value));
        return values()[bounded];
    }
}
