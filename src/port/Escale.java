package port;

public class Escale {
    private final int id;
    private static int prochainId = 1;   // static : compteur partagé par toutes les escales
    private final Navire navire;
    private final int heureArrivee;
    private int heureDebut;
    private int duree;
    private Quai quai;
    private double tarifFinal;
    private Etat etat;

    public Escale(Navire navire, int heureArrivee) {
        this.id = prochainId++;          // prochainId++ : utilise la valeur puis l'augmente de 1
        this.navire = navire;
        this.heureArrivee = heureArrivee;
    }

    public Navire getNavire() { return navire; } // renvoie le vrai navire (avant : null)

    // Démarre l'escale sur le quai ; accueillir peut lancer une exception
    public void demarrer(Quai quai, int heure) throws portException {
        quai.accueillir(this); // accueillir : occupe le quai ou lance une exception
        this.quai = quai;
        this.heureDebut = heure;
    }

    public double calculerTarif() {
        return quai.getTarifHoraire() + navire.supplementTarif(); // getTarifHoraire : getter du quai (le champ est privé)
    }

    public int getHeureFin() { return heureDebut + duree; } // fin = début + durée

    public int getAttente() { return heureDebut - heureArrivee; }

    public double terminer(int heureFin) { return heureFin - heureDebut; }

    public static int getProchainId() { return prochainId; }
    public static void setProchainId(int p) { prochainId = p; }
    public int getId() { return id; }
    public int getHeureDebut() { return heureDebut; }
    public void setHeureDebut(int h) { this.heureDebut = h; }
    public int getDuree() { return duree; }
    public void setDuree(int d) { this.duree = d; }
    public Quai getQuai() { return quai; }
    public void setQuai(Quai q) { this.quai = q; }
    public double getTarifFinal() { return tarifFinal; }
    public void setTarifFinal(double t) { this.tarifFinal = t; }
    public Etat getEtat() { return etat; }
    public void setEtat(Etat e) { this.etat = e; }
}