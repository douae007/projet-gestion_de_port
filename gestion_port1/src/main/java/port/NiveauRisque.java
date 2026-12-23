package port;

public enum NiveauRisque {
    FAIBLE, MOYEN, ELEVE;

    public boolean couvre(NiveauRisque autre) {
        return this.compareTo(autre) >= 0; // compareTo : compare la position des deux valeurs dans l'enum
    }
}