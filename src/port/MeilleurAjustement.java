package port;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

public class MeilleurAjustement implements StrategieAllocation {

    @Override
    public Quai choisirQuai(Navire n, Collection<Quai> quais) throws QuaiIndisponibleException {
        List<Quai> candidats = new ArrayList<>();
        for (Quai q : quais) {
            if (q.estLibre() && q.estCompatible(n)) {
                candidats.add(q);
            }
        }
        if (candidats.isEmpty()) {
            throw new QuaiIndisponibleException(n.getNom(),
                    "aucun quai libre et compatible pour " + n.getNom());
        }
        return Collections.min(candidats, Comparator.comparingDouble(Quai::getLongueurMax));
    }

    @Override
    public String toString() {
        return "Meilleur ajustement";
    }
}
