package port;

import java.io.Serializable;

public class Escale implements Serializable {
    private static final long serialVersionUID = 1L;
    private static int prochainId = 1;   // static : compteur partagé par toutes les escales
    private final int id;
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
        this.etat = Etat.EN_ATTENTE;     // toute escale commence en attente
    }

    public Navire getNavire() { return navire; }

    // demarrer : occupe le quai, fixe début, durée, état et tarif
    public void demarrer(Quai quai, int heure) throws PortException {
        quai.accueillir(this);                      // accueillir : occupe le quai ou lance une exception
        this.quai = quai;
        this.heureDebut = heure;
        this.duree = navire.estimerDureeEscale();   // durée estimée selon le type de navire
        this.etat = Etat.EN_COURS;
        this.tarifFinal = calculerTarif();          // tarif provisoire (recalculé à la fin)
    }

    // calculerTarif : (tarif horaire × durée + supplément) × coefficient du risque
    public double calculerTarif() {
        if (quai == null) return 0; // pas encore de quai : rien à facturer
        double base = quai.getTarifHoraire() * duree + navire.supplementTarif(); // getTarifHoraire : getter du quai
        return base * navire.getRisque().getCoefficient(); // getCoefficient : valeur de l'énumération NiveauRisque
    }

    public int getHeureFin() { return heureDebut + duree; } // fin = début + durée

    public int getAttente() { return heureDebut - heureArrivee; }

    // terminer : fixe l'état et le tarif final ; heureFin gardée pour la signature (la durée facturée reste l'estimation)
    public double terminer(int heureFin) {
        this.etat = Etat.TERMINEE;
        this.tarifFinal = calculerTarif();
        return tarifFinal;
    }

    public int getHeureArrivee() { return heureArrivee; }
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

    // toString : texte pour les tests et le journal
    @Override
    public String toString() {
        return String.format("Escale #%d : %s [%s]%s", id, navire.getNom(), etat,
                quai == null ? "" : " au quai " + quai.getNumero()); // ?: choisit le texte selon que le quai existe
    }
}