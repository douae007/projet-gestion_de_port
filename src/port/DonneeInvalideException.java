package port;

public class DonneeInvalideException extends portException {
    private final String champ; // champ : nom du champ fautif

    public DonneeInvalideException(String message, String champ) {
        super(message + " (" + champ + ")");
        this.champ = champ;
    }

    public String getChamp() { return champ; } // getChamp : renvoie le champ fautif
}