package port;

public class DonneeInvalideException extends PortException {
    private static final long serialVersionUID = 1L;

    private final String champ; // champ : nom du champ fautif

    // Ordre à respecter partout : le champ d'abord, le message ensuite
    public DonneeInvalideException(String champ, String message) {
        super(message + " (" + champ + ")");
        this.champ = champ;
    }

    // cause : l'erreur d'origine, par exemple NumberFormatException (formulaire, CSV)
    public DonneeInvalideException(String champ, String message, Throwable cause) {
        super(message + " (" + champ + ")", cause);
        this.champ = champ;
    }

    public String getChamp() { return champ; } // getChamp : renvoie le champ fautif
}
