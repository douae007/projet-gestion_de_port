package port;

public class QuaiIndisponibleException extends PortException {
    private static final long serialVersionUID = 1L;

    private final String nomNavire;

    public QuaiIndisponibleException(String nomNavire) {
        this(nomNavire, "Quai indisponible pour le navire : " + nomNavire);
    }

    public QuaiIndisponibleException(String nomNavire, String message) {
        super(message);
        this.nomNavire = nomNavire;
    }

    public String getNomNavire() {
        return nomNavire;
    }
}
