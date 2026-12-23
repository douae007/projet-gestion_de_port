package port;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class NavireIncompatibleException extends PortException {
    private static final long serialVersionUID = 1L;
    private final List<String> raisons; // causes du refus (type, longueur, tirant d'eau, risque)

    public NavireIncompatibleException(List<String> raisons) {
        super("Navire incompatible : " + String.join(", ", raisons)); // String.join : colle les éléments avec ", "
        // new ArrayList<>(raisons) : copie la liste ; unmodifiableList : interdit de la modifier ensuite
        this.raisons = Collections.unmodifiableList(new ArrayList<>(raisons));
    }

    // getRaisons : renvoie la liste (non modifiable)
    public List<String> getRaisons() {
        return raisons;
    }
}