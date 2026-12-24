package port;

import java.util.List;

public class NavireIncompatibleException extends PortException {
    private static final long serialVersionUID = 1L;

    private final List<String> raisons;

    public NavireIncompatibleException(List<String> raisons) {
        super("Navire incompatible : " + String.join(", ", raisons));
        this.raisons = List.copyOf(raisons);
    }

    public List<String> getRaisons() {
        return raisons;
    }
}
