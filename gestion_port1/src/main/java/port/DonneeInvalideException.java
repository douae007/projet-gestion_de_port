package port;

public class DonneeInvalideException extends PortException {
    private static final long serialVersionUID = 1L;
    private final String champ; // nom du champ invalide

    public DonneeInvalideException(String champ, String message) {
        super(message + " (" + champ + ")"); // super() : envoie le message à portException
        this.champ = champ;
    }

    // 3e constructeur : enveloppe une autre exception (ex. NumberFormatException)
    public DonneeInvalideException(String champ, String message, Throwable cause) {
        super(message + " (" + champ + ")", cause);
        this.champ = champ;
    }

    // getChamp : renvoie le champ fautif
    public String getChamp() {
        return champ;
    }
}