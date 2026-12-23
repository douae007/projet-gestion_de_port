<<<<<<< HEAD
package port;

public class Port {
	String nom ;
	
}
=======
package port;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.PriorityQueue;
import java.util.TreeMap;

public class Port {
	private String nom;
	
    private Map<String, Navire> navires = new TreeMap<>();
    
    private Map<Integer, Quai> quais = new TreeMap<>();
    
    private Map<Integer, Escale> escalesEnCours = new HashMap<>();
    
    private List<Escale> historique = new ArrayList<>();
    
    private Map<TypeNavire, Double> revenusParType = new EnumMap<>(TypeNavire.class);
    
    private StrategieAllocation strategie = new PremierQuaiLibre();
    
    private int heureCourante = 0;
	
public Port(String nom) {
     this.nom = nom;
    }

}
>>>>>>> branch 'main' of https://github.com/douae007/projet-gestion_de_port.git
