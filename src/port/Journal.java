package port;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.List;

// Journal générique : garde les derniers éléments publiés et prévient ses abonnés.
public class Journal<E> {
    private static final int CAPACITE = 200; // nombre maximum d'éléments gardés

    // ? super E : accepte un Observateur<E> ou l'observateur d'un type parent, ex. Observateur<Object>
    private final List<Observateur<? super E>> abonnes = new ArrayList<>();
    private final Deque<E> elements = new ArrayDeque<>();

    public void abonner(Observateur<? super E> observateur) {
        abonnes.add(observateur);
    }

    public void desabonner(Observateur<? super E> observateur) {
        abonnes.remove(observateur);
    }

    // publier : range l'élément, puis prévient chaque abonné
    public void publier(E element) {
        if (elements.size() == CAPACITE) {
            elements.removeFirst(); // le plus ancien sort
        }
        elements.addLast(element);

        // On parcourt une copie : un abonné peut se désabonner pendant la notification
        for (Observateur<? super E> abonne : new ArrayList<>(abonnes)) {
            try {
                abonne.notifier(element);
            } catch (RuntimeException e) { // un abonné en erreur n'arrête pas les autres
                System.err.println("Abonné du journal en erreur : " + e.getMessage());
            }
        }
    }

    // getElements : copie en lecture seule, du plus ancien au plus récent
    public List<E> getElements() {
        return List.copyOf(elements);
    }
}
