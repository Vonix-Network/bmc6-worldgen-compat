package network.vonix.bmc6worldgencompat.compat;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.function.Consumer;

/**
 * Per-invocation isolation for the YungsApi 6.1.1 shared-iterator protocol.
 *
 * <p>A valid cursor is snapshotted and rewound once. Later density samples
 * iterate that snapshot with a private cursor, so valid terrain contributions
 * stay identical while a concurrent or reentrant caller cannot steal the
 * shared cursor out from under {@code next()}.
 */
public final class IsolatedIteration {
    private IsolatedIteration() {}

    public static <T> List<T> snapshotAndRewind(ListCursor<T> cursor) {
        if (cursor == null) {
            return null;
        }
        cursor.back(Integer.MAX_VALUE);
        List<T> copy = new ArrayList<>();
        while (cursor.hasNext()) {
            copy.add(cursor.next());
        }
        cursor.back(Integer.MAX_VALUE);
        return List.copyOf(copy);
    }

    public static <T> void forEachIsolated(List<T> snapshot, Consumer<T> body) {
        Objects.requireNonNull(snapshot, "snapshot");
        Objects.requireNonNull(body, "body");
        for (T item : snapshot) {
            body.accept(item);
        }
    }

    public static <T> void consumeIsolated(List<T> snapshot, Consumer<T> body) {
        forEachIsolated(snapshot, body);
    }
}
