package port;

import java.io.Serializable;
import java.util.Collection;

// extends Serializable : le Port est sauvegardé avec sa stratégie
public interface StrategieAllocation extends Serializable {
    Quai choisirQuai(Navire n, Collection<Quai> quais) throws QuaiIndisponibleException;
}