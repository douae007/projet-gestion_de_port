package port;

public class PortException extends Exception {
    private static final long serialVersionUID = 1L;

    public PortException(String message) {
        super(message); // super : transmet le message à la classe Exception
    }

    // 2e constructeur : garde la cause (ex. IOException) pour ne pas la perdre
    public PortException(String message, Throwable cause) {
        super(message, cause); // super(message, cause) : message + exception d'origine
    }
}