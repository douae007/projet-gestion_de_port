package port;

public class DonneeInvalideException extends PortException {
    private static final long serialVersionUID = 1L;

    private final String champ;

    public DonneeInvalideException(String champ, String message) {
        super(message + " (" + champ + ")");
        this.champ = champ;
    }

    public DonneeInvalideException(String champ, String message, Throwable cause) {
        super(message + " (" + champ + ")", cause);
        this.champ = champ;
    }

    public String getChamp() { return champ; }
}
