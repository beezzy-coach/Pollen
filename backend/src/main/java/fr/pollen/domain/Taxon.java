package fr.pollen.domain;

/**
 * Les pollens suivis par Pollen : ceux que publie le service européen Copernicus (CAMS)
 * via l'API Open-Meteo.
 *
 * <p>Les seuils (grains/m³, moyenne journalière) marquent le début des niveaux 1 à 5 du risque
 * allergique. Ils sont indicatifs et documentés dans la règle R-01 du cahier des charges (wiki).
 */
public enum Taxon {
    AULNE("Aulne", "alder_pollen", new double[] {1, 10, 30, 60, 150}),
    BOULEAU("Bouleau", "birch_pollen", new double[] {1, 10, 40, 80, 200}),
    GRAMINEES("Graminées", "grass_pollen", new double[] {1, 10, 30, 50, 100}),
    ARMOISE("Armoise", "mugwort_pollen", new double[] {1, 5, 10, 20, 40}),
    OLIVIER("Olivier", "olive_pollen", new double[] {1, 10, 50, 100, 200}),
    AMBROISIE("Ambroisie", "ragweed_pollen", new double[] {1, 5, 10, 20, 40});

    private final String label;
    private final String openMeteoField;
    private final double[] thresholds;

    Taxon(String label, String openMeteoField, double[] thresholds) {
        this.label = label;
        this.openMeteoField = openMeteoField;
        this.thresholds = thresholds;
    }

    public String label() {
        return label;
    }

    /** Nom du champ dans la réponse de l'API Open-Meteo « air-quality ». */
    public String openMeteoField() {
        return openMeteoField;
    }

    /**
     * Niveau de risque (0 à 5) pour une concentration en grains/m³.
     * Une concentration négative ou inconnue donne 0.
     */
    public int levelFor(double grainsPerCubicMeter) {
        int level = 0;
        for (double threshold : thresholds) {
            if (grainsPerCubicMeter >= threshold) {
                level++;
            }
        }
        return level;
    }
}
