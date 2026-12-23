package port;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.EnumSet;
import java.util.Objects;
import java.util.Set;

// implements : Quai peut être sauvegardé (Serializable) et possède un identifiant entier (Identifiable<Integer>)
public class Quai implements Serializable, Identifiable<Integer> {
    private static final long serialVersionUID = 1L; // version de la classe pour la sérialisation

    // static final : constante partagée par tous les quais (marge sous la quille)
    public static final double PIED_DE_PILOTE = 1.0;

    private final int numero;
    private final double longueurMax;
    private final double profondeur;
    private final Set<TypeNavire> typesAcceptes;
    private NiveauRisque risqueMax;
    private double tarifHoraire;
    private Escale escaleActuelle; // null = quai libre

    // Constructeur : vérifie les valeurs, puis remplit les champs
    public Quai(int numero, double longueurMax, double profondeur, double tarifHoraire,
                NiveauRisque risqueMax, TypeNavire premier, TypeNavire... autres)
            throws DonneeInvalideException {

        // throw new : lance l'exception (ordre des paramètres : champ, message)
        if (longueurMax <= 0) throw new DonneeInvalideException("longueurMax", "longueur invalide");
        if (profondeur <= 0)  throw new DonneeInvalideException("profondeur", "profondeur invalide");
        if (tarifHoraire < 0) throw new DonneeInvalideException("tarifHoraire", "tarif invalide");

        this.numero = numero;
        this.longueurMax = longueurMax;
        this.profondeur = profondeur;
        this.tarifHoraire = tarifHoraire;
        this.risqueMax = risqueMax;
        this.typesAcceptes = EnumSet.of(premier, autres); // EnumSet.of : crée un Set de types (premier garantit au moins un type)
    }

    // getId : identifiant du quai = son numéro (autoboxing int -> Integer)
    @Override
    public Integer getId() { return numero; }

    // Getters (pas de setters pour numero, longueurMax, profondeur : ils sont final)
    public int getNumero() { return numero; }
    public double getLongueurMax() { return longueurMax; }
    public double getProfondeur() { return profondeur; }
    public Set<TypeNavire> getTypesAcceptes() { return typesAcceptes; }

    // Getters et setters des champs modifiables
    public double getTarifHoraire() { return tarifHoraire; }
    public void setTarifHoraire(double tarifHoraire) { this.tarifHoraire = tarifHoraire; }
    public NiveauRisque getRisqueMax() { return risqueMax; }
    public void setRisqueMax(NiveauRisque risqueMax) { this.risqueMax = risqueMax; }
    public Escale getEscaleActuelle() { return escaleActuelle; }
    public void setEscaleActuelle(Escale escaleActuelle) { this.escaleActuelle = escaleActuelle; }

    // estLibre : vrai si aucune escale n'occupe le quai
    public boolean estLibre() {
        return escaleActuelle == null;
    }

    // raisonsIncompatibilite : renvoie les raisons du refus (liste vide = compatible)
    public ArrayList<String> raisonsIncompatibilite(Navire n) {
        ArrayList<String> raisons = new ArrayList<>(); // crée la liste des raisons vide

        if (!typesAcceptes.contains(n.getType())) { // contains : vrai si le Set contient ce type
            raisons.add("type refusé");             // add : ajoute une raison à la liste
        }
        if (n.getLongueur() > longueurMax) {
            raisons.add("trop long");
        }
        if (n.getTirantEau() + PIED_DE_PILOTE > profondeur) { // tirant d'eau + marge sous la quille
            raisons.add("tirant d'eau trop grand");
        }
        if (!risqueMax.couvre(n.getRisque())) { // couvre : vrai si risqueMax est égal ou supérieur au risque du navire
            raisons.add("risque trop élevé");
        }
        return raisons;
    }

    // estCompatible : compatible si la liste des raisons est vide
    public boolean estCompatible(Navire n) {
        return raisonsIncompatibilite(n).isEmpty(); // isEmpty : vrai si la liste ne contient aucun élément
    }

    // accueillir : place l'escale sur le quai, ou lance une exception si impossible
    public void accueillir(Escale e) throws QuaiIndisponibleException, NavireIncompatibleException {
        Navire n = e.getNavire(); // getNavire : le navire de l'escale

        if (!estLibre()) {
            throw new QuaiIndisponibleException(n.getNom()); // getNom : nom du navire
        }
        ArrayList<String> raisons = raisonsIncompatibilite(n);
        if (!raisons.isEmpty()) {
            throw new NavireIncompatibleException(raisons);
        }
        escaleActuelle = e; // le quai est maintenant occupé
    }

    // liberer : vide le quai et renvoie l'escale qui part
    public Escale liberer() {
        Escale partante = escaleActuelle; // on garde l'escale avant de vider
        escaleActuelle = null;            // le quai redevient libre
        return partante;
    }

    // equals : deux quais sont égaux s'ils ont le même numéro
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;                  // même objet en mémoire
        if (!(o instanceof Quai)) return false;      // instanceof : vérifie que o est un Quai
        return numero == ((Quai) o).numero;          // (Quai) o : convertit o en Quai pour lire son numéro
    }

    // hashCode : doit être cohérent avec equals (même champ : numero)
    @Override
    public int hashCode() {
        return Objects.hash(numero); // Objects.hash : calcule un code à partir du numéro
    }

    // toString : texte affiché dans l'interface et les tests
    @Override
    public String toString() {
        return String.format("Quai %d (%s, max %.0f m, prof. %.1f m, %.0f/h, risque max %s, %s)",
                numero, typesAcceptes, longueurMax, profondeur, tarifHoraire, risqueMax,
                estLibre() ? "libre" : "occupé"); // String.format : formate le texte ; ?: choisit "libre" ou "occupé"
    }
}