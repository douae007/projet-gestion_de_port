package port;

public enum NiveauRisque {
    FAIBLE(1.0), MOYEN(1.5), ELEVE(2.5);

    private final double coefficient;

    NiveauRisque(double coefficient) {
        this.coefficient = coefficient;
    }

    public double getCoefficient() {
        return coefficient;
    }

    public boolean couvre(NiveauRisque autre) {
        return this.compareTo(autre) >= 0;
    }
}
