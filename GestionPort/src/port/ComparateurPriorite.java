package port;

import java.io.Serializable;
import java.util.Comparator;

public class ComparateurPriorite implements Comparator<Escale>, Serializable {
    private static final long serialVersionUID = 1L;

    @Override
    public int compare(Escale a, Escale b) {
        int parPriorite = Integer.compare(b.getNavire().getPriorite(), a.getNavire().getPriorite());
        if (parPriorite != 0) return parPriorite;
        int parArrivee = Integer.compare(a.getHeureArrivee(), b.getHeureArrivee());
        if (parArrivee != 0) return parArrivee;
        return Integer.compare(a.getId(), b.getId());
    }
}
