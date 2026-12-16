package port;

public class portException extends Exception {
    // numéro de version de la classe (fait disparaître l'avertissement)
    private static final long serialVersionUID = 1L;

    public portException(String message) {
        super(message); // super() : transmet le message à la classe Exception
    }
}