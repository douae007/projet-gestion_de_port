package port;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.EnumSet;
import java.util.Objects;
import java.util.Set;

public class Quai implements Serializable, Identifiable<Integer> {
    private static final long serialVersionUID = 1L;

    public static final double PIED_DE_PILOTE = 1.0;

    private final int numero;
    private final double longueurMax;
    private final double profondeur;
    private final Set<TypeNavire> typesAcceptes;
    private NiveauRisque risqueMax;
    private double tarifHoraire;
    private Escale escaleActuelle;

    public Quai(int numero, double longueurMax, double profondeur, double tarifHoraire,
                NiveauRisque risqueMax, TypeNavire premier, TypeNavire... autres)
            throws DonneeInvalideException {

        if (longueurMax <= 0) throw new DonneeInvalideException("longueurMax", "longueur invalide");
        if (profondeur <= 0)  throw new DonneeInvalideException("profondeur", "profondeur invalide");
        if (tarifHoraire < 0) throw new DonneeInvalideException("tarifHoraire", "tarif invalide");

        this.numero = numero;
        this.longueurMax = longueurMax;
        this.profondeur = profondeur;
        this.tarifHoraire = tarifHoraire;
        this.risqueMax = risqueMax;
        this.typesAcceptes = EnumSet.of(premier, autres);
    }

    @Override
    public Integer getId() { return numero; }

    public int getNumero() { return numero; }
    public double getLongueurMax() { return longueurMax; }
    public double getProfondeur() { return profondeur; }
    public Set<TypeNavire> getTypesAcceptes() { return typesAcceptes; }

    public double getTarifHoraire() { return tarifHoraire; }
    public void setTarifHoraire(double tarifHoraire) { this.tarifHoraire = tarifHoraire; }
    public NiveauRisque getRisqueMax() { return risqueMax; }
    public void setRisqueMax(NiveauRisque risqueMax) { this.risqueMax = risqueMax; }
    public Escale getEscaleActuelle() { return escaleActuelle; }
    public void setEscaleActuelle(Escale escaleActuelle) { this.escaleActuelle = escaleActuelle; }

    public boolean estLibre() {
        return escaleActuelle == null;
    }

    public ArrayList<String> raisonsIncompatibilite(Navire n) {
        ArrayList<String> raisons = new ArrayList<>();

        if (!typesAcceptes.contains(n.getType())) {
            raisons.add("type refusé");
        }
        if (n.getLongueur() > longueurMax) {
            raisons.add("trop long");
        }
        if (n.getTirantEau() + PIED_DE_PILOTE > profondeur) {
            raisons.add("tirant d'eau trop grand");
        }
        if (!risqueMax.couvre(n.getRisque())) {
            raisons.add("risque trop élevé");
        }
        return raisons;
    }

    public boolean estCompatible(Navire n) {
        return raisonsIncompatibilite(n).isEmpty();
    }

    public void accueillir(Escale e) throws QuaiIndisponibleException, NavireIncompatibleException {
        Navire n = e.getNavire();

        if (!estLibre()) {
            throw new QuaiIndisponibleException(n.getNom());
        }
        ArrayList<String> raisons = raisonsIncompatibilite(n);
        if (!raisons.isEmpty()) {
            throw new NavireIncompatibleException(raisons);
        }
        escaleActuelle = e;
    }

    public Escale liberer() {
        Escale partante = escaleActuelle;
        escaleActuelle = null;
        return partante;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Quai)) return false;
        return numero == ((Quai) o).numero;
    }

    @Override
    public int hashCode() {
        return Objects.hash(numero);
    }

    @Override
    public String toString() {
        return String.format("Quai %d (%s, max %.0f m, prof. %.1f m, %.0f/h, risque max %s, %s)",
                numero, typesAcceptes, longueurMax, profondeur, tarifHoraire, risqueMax,
                estLibre() ? "libre" : "occupé");
    }
}
