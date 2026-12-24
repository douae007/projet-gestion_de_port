package port;

import java.io.Serializable;

public class Escale implements Serializable {
    private static final long serialVersionUID = 1L;
    private static int prochainId = 1;
    private final int id;
    private final Navire navire;
    private final int heureArrivee;
    private int heureDebut;
    private int duree;
    private Quai quai;
    private double tarifFinal;
    private Etat etat;

    public Escale(Navire navire, int heureArrivee) {
        this.id = prochainId++;
        this.navire = navire;
        this.heureArrivee = heureArrivee;
        this.etat = Etat.EN_ATTENTE;
    }

    public Navire getNavire() { return navire; }

    public void demarrer(Quai quai, int heure) throws PortException {
        quai.accueillir(this);
        this.quai = quai;
        this.heureDebut = heure;
        this.duree = navire.estimerDureeEscale();
        this.etat = Etat.EN_COURS;
        this.tarifFinal = calculerTarif();
    }

    public double calculerTarif() {
        if (quai == null) return 0;
        double base = quai.getTarifHoraire() * duree + navire.supplementTarif();
        return base * navire.getRisque().getCoefficient();
    }

    public int getHeureFin() { return heureDebut + duree; }

    public int getAttente() { return heureDebut - heureArrivee; }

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

    @Override
    public String toString() {
        return String.format("Escale #%d : %s [%s]%s", id, navire.getNom(), etat,
                quai == null ? "" : " au quai " + quai.getNumero());
    }
}
