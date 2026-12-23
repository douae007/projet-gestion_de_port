package port;

<<<<<<< HEAD
public class DonneeInvalideException extends portException {
    private static final long serialVersionUID = 1L;
    private final String champ; // nom du champ invalide
=======
public class DonneeInvalideException extends PortException {
    private static final long serialVersionUID = 1L;

    private final String champ; // champ : nom du champ fautif
>>>>>>> branch 'main' of https://github.com/douae007/projet-gestion_de_port.git

<<<<<<< HEAD
    public DonneeInvalideException(String champ, String message) {
        super(message + " (" + champ + ")"); // super() : envoie le message à portException
=======
    // Ordre à respecter partout : le champ d'abord, le message ensuite
    public DonneeInvalideException(String champ, String message) {
        super(message + " (" + champ + ")");
>>>>>>> branch 'main' of https://github.com/douae007/projet-gestion_de_port.git
        this.champ = champ;
    }

<<<<<<< HEAD
    // getChamp() : renvoie le champ fautif
    public String getChamp() {
        return champ;
    }
}
=======
    // cause : l'erreur d'origine, par exemple NumberFormatException (formulaire, CSV)
    public DonneeInvalideException(String champ, String message, Throwable cause) {
        super(message + " (" + champ + ")", cause);
        this.champ = champ;
    }

    public String getChamp() { return champ; } // getChamp : renvoie le champ fautif
}
>>>>>>> branch 'main' of https://github.com/douae007/projet-gestion_de_port.git
