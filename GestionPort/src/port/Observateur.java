package port;

@FunctionalInterface
public interface Observateur<E> {
    void notifier(E element);
}
