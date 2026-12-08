package port;

import java.util.List;

public class NavireIncompatibleException extends portException {
    private final List<String> raisons; // raisons : causes du refus (type, longueur, tirant d'eau, risque)

    public NavireIncompatibleException(List<String> raisons) {
        super("Navire incompatible : " + String.join(", ", raisons)); // String.join : colle les éléments avec ", "
        this.raisons = raisons;
    }

    public List<String> getRaisons() { // getRaisons : renvoie la liste des raisons
        return raisons;
    }
}