package port;

// Interface générique : K est le type de l'identifiant (String pour Navire, Integer pour Quai)
public interface Identifiable<K> {
    K getId(); // getId : renvoie l'identifiant de l'objet
}