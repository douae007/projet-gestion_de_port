<<<<<<< HEAD
package port;

import java.util.Objects;

public abstract class Navire {
    private static int nombreNavires = 0;
    private final String imo;
    private String nom;
    private final double longueur;
    private final double tirantEau;

    protected Navire(String imo, String nom, double longueur, double tirantEau)
            throws DonneeInvalideException {
        if (!estImoValide(imo)) {
            throw new DonneeInvalideException("imo",
                    "le numéro OMI doit contenir exactement 7 chiffres");
        }
        if (nom == null || nom.trim().isEmpty()) {
            throw new DonneeInvalideException("nom", "le nom ne peut pas être vide");
        }
        if (longueur <= 0) {
            throw new DonneeInvalideException("longueur", "la longueur doit être > 0");
        }
        if (tirantEau <= 0) {
            throw new DonneeInvalideException("tirantEau", "le tirant d'eau doit être > 0");
        }
        this.imo = imo;
        this.nom = nom.trim();
        this.longueur = longueur;
        this.tirantEau = tirantEau;
        nombreNavires++;
    }

    public static boolean estImoValide(String imo) {
        if (imo == null || imo.length() != 7) {
            return false;
        }
        for (int i = 0; i < imo.length(); i++) {
            char c = imo.charAt(i);
            if (c < '0' || c > '9') {
                return false;
            }
        }
        return true;
    }

    public abstract TypeNavire getType();

    public abstract int estimerDureeEscale();

    public abstract double supplementTarif();

    public NiveauRisque getRisque() {
        return NiveauRisque.FAIBLE;
    }

    public int getPriorite() {
        return 0;
    }

    public String getImo() {
        return imo;
    }

    public String getNom() {
        return nom;
    }

    public double getLongueur() {
        return longueur;
    }

    public double getTirantEau() {
        return tirantEau;
    }

    public static int getNombreNavires() {
        return nombreNavires;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Navire)) return false;
        Navire autre = (Navire) o;
        return imo.equals(autre.imo);
    }

    @Override
    public int hashCode() {
        return Objects.hash(imo);
    }

    @Override
    public String toString() {
        return String.format("%s %s (OMI %s) - %.1f m, tirant %.1f m, risque %s",
                getType(), nom, imo, longueur, tirantEau, getRisque());
    }
}
=======
package port;

import java.io.Serializable;
import java.util.Objects;


// Comparable : ordre naturel des navires ; Serializable : peut être écrit dans un fichier
public abstract class Navire implements Comparable<Navire>, Serializable {
    private static final long serialVersionUID = 1L; // numéro de version de la classe pour la sérialisation

    private static int nombreNavires = 0;
    private final String imo; 
    private String nom;
    private final double longueur;
    private final double tirantEau; 

    protected Navire(String imo, String nom, double longueur, double tirantEau)
            throws DonneeInvalideException {
        if (!estImoValide(imo)) {
            throw new DonneeInvalideException("imo",
                    "le numéro OMI doit contenir exactement 7 chiffres");
        }
        if (nom == null || nom.trim().isEmpty()) {
            throw new DonneeInvalideException("nom", "le nom ne peut pas être vide");
        }
        if (longueur <= 0) {
            throw new DonneeInvalideException("longueur", "la longueur doit être > 0");
        }
        if (tirantEau <= 0) {
            throw new DonneeInvalideException("tirantEau", "le tirant d'eau doit être > 0");
        }
        this.imo = imo;
        this.nom = nom.trim();
        this.longueur = longueur;
        this.tirantEau = tirantEau;
        nombreNavires++;
    }
    
    public static boolean estImoValide(String imo) {
        if (imo == null || imo.length() != 7) {
            return false;
        }
        for (int i = 0; i < imo.length(); i++) {
            char c = imo.charAt(i);
            if (c < '0' || c > '9') {
                return false;
            }
        }
        return true;
    }
    public abstract TypeNavire getType();

    public abstract int estimerDureeEscale();

    public abstract double supplementTarif();

    public NiveauRisque getRisque() {
        return NiveauRisque.FAIBLE;
    }

    public int getPriorite() {
        return 0;
    }

    public String getImo() {
        return imo;
    }

    // getId : identifiant unique du navire, son numéro OMI
    public String getId() {
        return imo;
    }

    public String getNom() {
        return nom;
    }

    public double getLongueur() {
        return longueur;
    }

    public double getTirantEau() {
        return tirantEau;
    }

    public static int getNombreNavires() {
        return nombreNavires;
    }
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Navire)) return false;
        Navire autre = (Navire) o;
        return imo.equals(autre.imo);
    }

    @Override
    public int hashCode() {
        return Objects.hash(imo);
    }

    // compareTo : ordre par OMI, cohérent avec equals (0 seulement si même OMI)
    @Override
    public int compareTo(Navire autre) {
        return imo.compareTo(autre.imo);
    }

    @Override
    public String toString() {
        return String.format("%s %s (OMI %s) - %.1f m, tirant %.1f m, risque %s",
                getType(), nom, imo, longueur, tirantEau, getRisque());
    }
}
>>>>>>> branch 'main' of https://github.com/douae007/projet-gestion_de_port.git
