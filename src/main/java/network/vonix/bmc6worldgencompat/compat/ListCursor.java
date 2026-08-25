package network.vonix.bmc6worldgencompat.compat;

/**
 * Minimal cursor matching the YungsApi 6.1.1 shared {@code ObjectListIterator}
 * protocol used by {@code EnhancedBeardifierHelper.computeDensity}: {@code hasNext()},
 * {@code next()}, and {@code back(Integer.MAX_VALUE)} rewind.
 */
public interface ListCursor<T> {
    boolean hasNext();

    T next();

    int back(int steps);
}
