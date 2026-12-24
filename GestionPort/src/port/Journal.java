package port;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.List;

public class Journal<E> {
    private static final int CAPACITE = 200;

    private final List<Observateur<? super E>> abonnes = new ArrayList<>();
    private final Deque<E> elements = new ArrayDeque<>();

    public void abonner(Observateur<? super E> observateur) {
        abonnes.add(observateur);
    }

    public void desabonner(Observateur<? super E> observateur) {
        abonnes.remove(observateur);
    }

    public void publier(E element) {
        if (elements.size() == CAPACITE) {
            elements.removeFirst();
        }
        elements.addLast(element);

        for (Observateur<? super E> abonne : new ArrayList<>(abonnes)) {
            try {
                abonne.notifier(element);
            } catch (RuntimeException e) {
                System.err.println("Abonné du journal en erreur : " + e.getMessage());
            }
        }
    }

    public List<E> getElements() {
        return List.copyOf(elements);
    }
}
