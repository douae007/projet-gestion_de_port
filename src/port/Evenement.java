package port;

import java.io.Serializable;

// Un fait qui s'est produit dans le port. Tous les champs sont final : un événement ne change jamais.
public class Evenement implements Serializable {
    private static final long serialVersionUID = 1L;

    private final TypeEvenement type;
    private final int heure; // heure du port (Port.heureCourante), en heures entières
    private final String message;

    public Evenement(TypeEvenement type, int heure, String message) {
        this.type = type;
        this.heure = heure;
        this.message = message;
    }

    public TypeEvenement getType() { return type; }
    public int getHeure() { return heure; }
    public String getMessage() { return message; }

    @Override
    public String toString() {
        return "[" + heure + " h] " + type + " : " + message;
    }
}
