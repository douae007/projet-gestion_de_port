package port;

public class DonneeInvalideException extends portException {
    private static final long serialVersionUID = 1L;
    private final String champ; // nom du champ invalide

    public DonneeInvalideException(String champ, String message) {
        super(message + " (" + champ + ")"); // super() : envoie le message à portException
        this.champ = champ;
    }

    // getChamp() : renvoie le champ fautif
    public String getChamp() {
        return champ;
    }
}