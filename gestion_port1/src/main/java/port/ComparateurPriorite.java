package port;

import java.io.Serializable;
import java.util.Comparator;

// Classe nommée (pas de lambda) : sinon la sauvegarde échoue (NotSerializableException)
public class ComparateurPriorite implements Comparator<Escale>, Serializable {
    private static final long serialVersionUID = 1L;

    // compare : négatif si a passe avant b
    @Override
    public int compare(Escale a, Escale b) {
        // Integer.compare : compare deux int ; ordre inversé (b, a) = priorité la plus haute d'abord
        int parPriorite = Integer.compare(b.getNavire().getPriorite(), a.getNavire().getPriorite());
        if (parPriorite != 0) return parPriorite;
        int parArrivee = Integer.compare(a.getHeureArrivee(), b.getHeureArrivee()); // puis le plus ancien
        if (parArrivee != 0) return parArrivee;
        return Integer.compare(a.getId(), b.getId()); // dernier critère : id de l'escale
    }
}