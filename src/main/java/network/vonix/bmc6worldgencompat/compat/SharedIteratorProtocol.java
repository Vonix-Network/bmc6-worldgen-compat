package network.vonix.bmc6worldgencompat.compat;

import java.util.Objects;
import java.util.function.Consumer;

/**
 * Replica of YungsApi 6.1.1 {@code EnhancedBeardifierHelper.computeDensity}
 * iteration: a Beardifier-scoped cursor is consumed with {@code hasNext}/{@code next}
 * and then rewound with {@code back(Integer.MAX_VALUE)}.
 *
 * <p>This protocol is correct for a single non-reentrant caller. It is not safe
 * when another thread or a nested {@code computeDensity} advances the same
 * cursor between {@code hasNext()} and {@code next()}.
 */
public final class SharedIteratorProtocol {
    private SharedIteratorProtocol() {}

    public static <T> void consumeAndRewind(ListCursor<T> cursor, Consumer<T> body) {
        Objects.requireNonNull(cursor, "cursor");
        Objects.requireNonNull(body, "body");
        while (cursor.hasNext()) {
            T item = cursor.next();
            body.accept(item);
        }
        cursor.back(Integer.MAX_VALUE);
    }
}
