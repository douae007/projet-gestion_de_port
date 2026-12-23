package port;

import java.util.List;

public class NavireIncompatibleException extends PortException {
    private static final long serialVersionUID = 1L;

    private final List<String> raisons; // raisons : causes du refus (type, longueur, tirant d'eau, risque)

    public NavireIncompatibleException(List<String> raisons) {
        super("Navire incompatible : " + String.join(", ", raisons)); // String.join : colle les éléments avec ", "
        this.raisons = List.copyOf(raisons); // List.copyOf : copie non modifiable
    }

    public List<String> getRaisons() { // getRaisons : renvoie la liste des raisons (lecture seule)
        return raisons;
    }
}
