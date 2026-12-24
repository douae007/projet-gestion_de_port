package port;

import java.io.Serializable;
import java.util.Collection;
import java.util.Collections;
import java.util.Optional;
import java.util.TreeMap;

public class Registre<K extends Comparable<K>, V extends Identifiable<K>> implements Serializable {
    private static final long serialVersionUID = 1L;
    private final TreeMap<K, V> elements = new TreeMap<>();
    private final String champId;

    public Registre(String champId) {
        this.champId = champId;
    }

    public void ajouter(V element) throws DonneeInvalideException {
        K id = element.getId();
        if (elements.containsKey(id)) {
            throw new DonneeInvalideException(champId, "identifiant déjà utilisé : " + id);
        }
        elements.put(id, element);
    }

    public Optional<V> chercher(K id) {
        return Optional.ofNullable(elements.get(id));
    }

    public boolean contient(K id) { return elements.containsKey(id); }

    public Collection<V> liste() {
        return Collections.unmodifiableCollection(elements.values());
    }

    public int taille() { return elements.size(); }
}
