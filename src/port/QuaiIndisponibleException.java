package port;

public class QuaiIndisponibleException extends PortException {
    private static final long serialVersionUID = 1L;

    private final String nomNavire; // nomNavire : nom du navire refusé

    // Utilisé par Quai.accueillir : message par défaut
    public QuaiIndisponibleException(String nomNavire) {
        this(nomNavire, "Quai indisponible pour le navire : " + nomNavire); // this(...) : appelle l'autre constructeur
    }

    // Utilisé par les deux stratégies : elles donnent leur propre message
    public QuaiIndisponibleException(String nomNavire, String message) {
        super(message); // super : transmet le message à PortException
        this.nomNavire = nomNavire;
    }

    public String getNomNavire() { // getNomNavire : renvoie le nom du navire
        return nomNavire;
    }
}
