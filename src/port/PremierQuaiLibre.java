<<<<<<< HEAD
package port;
import java.util.Collection;

public class PremierQuaiLibre implements StrategieAllocation {

    @Override
    public Quai choisirQuai(Navire n, Collection<Quai> quais) throws QuaiIndisponibleException {
        for (Quai q : quais) {
            if (q.estLibre() && q.estCompatible(n)) {
                return q;
            }
        }
        throw new QuaiIndisponibleException(n.getNom(),
                "aucun quai libre et compatible pour " + n.getNom());
    }

    @Override
    public String toString() {
        return "Premier quai libre";
    }
=======
package port;
import java.util.Collection;

public class PremierQuaiLibre implements StrategieAllocation {

    @Override
    public Quai choisirQuai(Navire n, Collection<Quai> quais) throws QuaiIndisponibleException {
        for (Quai q : quais) {
            if (q.estLibre() && q.estCompatible(n)) {
                return q;
            }
        }
        throw new QuaiIndisponibleException(n.getNom(),
                "aucun quai libre et compatible pour " + n.getNom());
    }

    @Override
    public String toString() {
        return "Premier quai libre";
    }
>>>>>>> branch 'main' of https://github.com/douae007/projet-gestion_de_port.git
}