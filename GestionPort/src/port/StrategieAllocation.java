package port;

import java.io.Serializable;
import java.util.Collection;

public interface StrategieAllocation extends Serializable {
    Quai choisirQuai(Navire n, Collection<Quai> quais) throws QuaiIndisponibleException;
}
