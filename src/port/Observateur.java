package port;

// Un observateur est prévenu à chaque nouvel élément publié dans un Journal.
// Une seule méthode : on peut donc l'écrire avec une lambda.
@FunctionalInterface
public interface Observateur<E> {
    void notifier(E element);
}
