package port;

// Exception mère du projet : toutes nos exceptions en héritent
public class PortException extends Exception {
    private static final long serialVersionUID = 1L;

    public PortException(String message) {
        super(message);
    }

    // cause : l'erreur d'origine (ex. IOException), gardée pour ne pas perdre l'information
    public PortException(String message, Throwable cause) {
        super(message, cause);
    }
}
