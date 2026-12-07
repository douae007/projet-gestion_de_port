package port;

import java.util.ArrayList;
import java.util.EnumSet;
import java.util.Set;

public class Quai {
    // static final : constante partagée par tous les quais (marge sous la quille)
    public static final double PIED_DE_PILOTE = 1.0;

    private final int numero;
    private final double longueurMax;
    private final double profondeur;
    private final Set<TypeNavire> typesAcceptes;
    private NiveauRisque risqueMax;
    private double tarifHoraire;
    private Escale escaleActuelle; // null = quai libre

    // Constructeur : TypeNavire... autres = zéro, un ou plusieurs types supplémentaires
    public Quai(int numero, double longueurMax, double profondeur, double tarifHoraire,
                NiveauRisque risqueMax, TypeNavire premier, TypeNavire... autres)
            throws DonneeInvalideException {

        // vérifications : valeurs ≤ 0 interdites
        if (longueurMax <= 0) throw new DonneeInvalideException("longueur invalide", "longueurMax");
        if (profondeur <= 0)  throw new DonneeInvalideException("profondeur invalide", "profondeur");
        if (tarifHoraire < 0) throw new DonneeInvalideException("tarif invalide", "tarifHoraire");

        this.numero = numero;
        this.longueurMax = longueurMax;
        this.profondeur = profondeur;
        this.tarifHoraire = tarifHoraire;
        this.risqueMax = risqueMax;

        // EnumSet.of : crée un Set de types (premier garantit au moins un type)
        this.typesAcceptes = EnumSet.of(premier, autres);
    }
	// getter & setter
	public double getTarifHoraire() {
		return tarifHoraire;
	}
	public void setTarifHoraire(double tarifHoraire) {
		this.tarifHoraire = tarifHoraire;
	}
	public double getProfondeur() {
		return Profondeur;
	}
	public void setProfondeur(double profondeur) {
		Profondeur = profondeur;
	}
	public double getLongueurMax() {
		return longueurMax;
	}
	public void setLongueurMax(double longueurMax) {
		this.longueurMax = longueurMax;
	}
	public int getNumero() {
		return numero;
	}
	public void setNumero(int numero) {
		this.numero = numero;
	}
	public Set<TypeNavire> getTypesAcceptes() {
		return typesAcceptes;
	}
	public NiveauRisque getRisqueMax() {
		return risqueMax;
	}
	public void setRisqueMax(NiveauRisque risqueMax) {
		this.risqueMax = risqueMax;
	}
	public Escale getEscaleActuelle() {
		return escaleActuelle;
	}
	public void setEscaleActuelle(Escale escaleActuelle) {
		this.escaleActuelle = escaleActuelle;
	}
    // Methodes :
	// estLibre : vrai si aucune escale n'occupe le quai
	public boolean estLibre() {
	    return escaleActuelle == null;
	}

	// raisonsIncompatibilite : renvoie les raisons du refus (liste vide = compatible)
	public ArrayList<String> raisonsIncompatibilite(Navire n) {
	    ArrayList<String> raisons = new ArrayList<>();

	    // contains : vrai si le Set typesAcceptes contient ce type
	    if (!typesAcceptes.contains(n.getType())) {
	        raisons.add("type refusé");
	    }
	    if (n.getLongueur() > longueurMax) {
	        raisons.add("trop long");
	    }
	    // tirant d'eau + marge de sécurité sous la quille
	    if (n.getTirantEau() + pied_de_pilote  > getProfondeur()) {
	        raisons.add("tirant d'eau trop grand");
	    }
	    // couvre : vrai si risqueMax est égal ou supérieur au risque du navire
	    if (!risqueMax.couvre(n.getRisque())) {
	        raisons.add("risque trop élevé");
	    }
	    return raisons;
	}

	// estCompatible : compatible si la liste des raisons est vide
	public boolean estCompatible(Navire n) {
	    // isEmpty : vrai si la liste ne contient aucun élément
	    return raisonsIncompatibilite(n).isEmpty();
	}

	// accueillir : place l'escale sur le quai, ou lance une exception si impossible
	public void accueillir(Escale e) throws QuaiIndisponibleException, NavireIncompatibleException {
	    Navire n = e.getNavire(); // getNavire : le navire de l'escale

	    if (!estLibre()) {
	        // throw new : lance l'exception (le constructeur dépend de ta classe)
	        throw new QuaiIndisponibleException(n.getNom());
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
	
