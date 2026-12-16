package port;

import java.util.Collection;

public interface StrategieAllocation {
    Quai choisirQuai(Navire n, Collection<Quai> quais) throws QuaiIndisponibleException;
}