package port;

public class QuaiIndisponibleException extends PortException {
    /**
	 * 
	 */
	private static final long serialVersionUID = 1L;
	private final String nomNavire; // nomNavire : nom du navire refusé

    public QuaiIndisponibleException(String nomNavire) {
        super("Quai indisponible pour le navire : " + nomNavire); // super : transmet le message à PortException
        this.nomNavire = nomNavire; // this.nomNavire : range la valeur dans le champ
    }
    
    // 2e constructeur : permet de préciser le message (utilisé par PremierQuaiLibre)
    public QuaiIndisponibleException(String nomNavire, String message) {
        super(message);
        this.nomNavire = nomNavire;
    }

    public String getNomNavire() { // getNomNavire : renvoie le nom du navire
        return nomNavire;
    }
}