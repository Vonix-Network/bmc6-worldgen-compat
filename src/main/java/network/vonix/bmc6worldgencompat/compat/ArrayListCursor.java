package network.vonix.bmc6worldgencompat.compat;

import java.util.List;
import java.util.NoSuchElementException;
import java.util.Objects;

/**
 * Deterministic replica of fastutil {@code ObjectArrayList$1}: {@code hasNext} is
 * {@code pos < size}, {@code next} throws {@link NoSuchElementException} when
 * that check fails, and {@code back(n)} clamps to index 0.
 */
public final class ArrayListCursor<T> implements ListCursor<T> {
    private final List<T> items;
    private int pos;

    public ArrayListCursor(List<T> items) {
        this.items = Objects.requireNonNull(items, "items");
        this.pos = 0;
    }

    @Override
    public boolean hasNext() {
        return pos < items.size();
    }

    @Override
    public T next() {
        if (!hasNext()) {
            throw new NoSuchElementException();
        }
        return items.get(pos++);
    }

    @Override
    public int back(int steps) {
        if (steps < 0) {
            throw new IllegalArgumentException("Argument must be nonnegative: " + steps);
        }
        int previous = pos;
        if (steps >= previous) {
            pos = 0;
            return previous;
        }
        pos = previous - steps;
        return steps;
    }

    public int position() {
        return pos;
    }
}
