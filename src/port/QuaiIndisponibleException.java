package port;

public class QuaiIndisponibleException extends portException {
    private final String nomNavire; // nomNavire : nom du navire refusé

    public QuaiIndisponibleException(String nomNavire) {
        super("Quai indisponible pour le navire : " + nomNavire); // super : transmet le message à PortException
        this.nomNavire = nomNavire; // this.nomNavire : range la valeur dans le champ
    }
    
    public String getNomNavire() { // getNomNavire : renvoie le nom du navire
        return nomNavire;
    }
}