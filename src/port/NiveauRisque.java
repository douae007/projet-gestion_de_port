package port;

public enum NiveauRisque {
    FAIBLE(1.0), MOYEN(1.5), ELEVE(2.5);

    private final double coefficient; // coefficient : multiplie le tarif de l'escale

    // Constructeur d'enum : toujours privé, appelé une fois pour chaque valeur ci-dessus
    NiveauRisque(double coefficient) {
        this.coefficient = coefficient;
    }

    public double getCoefficient() {
        return coefficient;
    }

    public boolean couvre(NiveauRisque autre) {
        return this.compareTo(autre) >= 0; // compareTo : compare la position des deux valeurs dans l'enum
    }
}
