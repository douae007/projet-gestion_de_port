package port;

<<<<<<< HEAD
public class QuaiIndisponibleException extends portException {
    /**
	 * 
	 */
	private static final long serialVersionUID = 1L;
	private final String nomNavire; // nomNavire : nom du navire refusé
=======
public class QuaiIndisponibleException extends PortException {
    private static final long serialVersionUID = 1L;

    private final String nomNavire; // nomNavire : nom du navire refusé
>>>>>>> branch 'main' of https://github.com/douae007/projet-gestion_de_port.git

    // Utilisé par Quai.accueillir : message par défaut
    public QuaiIndisponibleException(String nomNavire) {
        this(nomNavire, "Quai indisponible pour le navire : " + nomNavire); // this(...) : appelle l'autre constructeur
    }
<<<<<<< HEAD
    
    // 2e constructeur : permet de préciser le message (utilisé par PremierQuaiLibre)
    public QuaiIndisponibleException(String nomNavire, String message) {
        super(message);
=======

    // Utilisé par les deux stratégies : elles donnent leur propre message
    public QuaiIndisponibleException(String nomNavire, String message) {
        super(message); // super : transmet le message à PortException
>>>>>>> branch 'main' of https://github.com/douae007/projet-gestion_de_port.git
        this.nomNavire = nomNavire;
    }

    public String getNomNavire() { // getNomNavire : renvoie le nom du navire
        return nomNavire;
    }
}
