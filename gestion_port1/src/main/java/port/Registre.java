package port;

import java.io.Serializable;
import java.util.Collection;
import java.util.Collections;
import java.util.Optional;
import java.util.TreeMap;

// Généricité bornée : K doit être comparable (clé de TreeMap), V doit avoir un identifiant de type K
public class Registre<K extends Comparable<K>, V extends Identifiable<K>> implements Serializable {
    private static final long serialVersionUID = 1L;
    private final TreeMap<K, V> elements = new TreeMap<>(); // TreeMap : map triée par clé
    private final String champId; // nom du champ à signaler en cas de doublon ("imo", "numero")

    public Registre(String champId) {
        this.champId = champId;
    }

    // ajouter : refuse les doublons avec une exception
    public void ajouter(V element) throws DonneeInvalideException {
        K id = element.getId(); // getId : identifiant de l'élément
        if (elements.containsKey(id)) { // containsKey : vrai si la clé existe déjà
            throw new DonneeInvalideException(champId, "identifiant déjà utilisé : " + id);
        }
        elements.put(id, element); // put : range l'élément sous son identifiant
    }

    // chercher : Optional évite de renvoyer null
    public Optional<V> chercher(K id) {
        return Optional.ofNullable(elements.get(id)); // ofNullable : vide si get renvoie null
    }

    public boolean contient(K id) { return elements.containsKey(id); }

    // liste : vue en lecture seule (impossible d'ajouter ou supprimer par ce biais)
    public Collection<V> liste() {
        return Collections.unmodifiableCollection(elements.values()); // values : les éléments triés par clé
    }

    public int taille() { return elements.size(); }
}