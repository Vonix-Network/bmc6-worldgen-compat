package network.vonix.bmc6worldgencompat.compat;

import com.yungnickyoung.minecraft.yungsapi.world.structure.terrainadaptation.beardifier.EnhancedBeardifierData;
import com.yungnickyoung.minecraft.yungsapi.world.structure.terrainadaptation.beardifier.EnhancedBeardifierRigid;
import com.yungnickyoung.minecraft.yungsapi.world.structure.terrainadaptation.beardifier.EnhancedJigsawJunction;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import it.unimi.dsi.fastutil.objects.ObjectListIterator;

import java.util.WeakHashMap;

/**
 * Replaces the Beardifier-scoped shared iterators for one {@code computeDensity}
 * call with fresh iterators over a cached snapshot.
 *
 * <p>Null iterators are left unchanged so the original {@code back()} NPE is
 * preserved. Valid non-null lists, including empty lists, are snapshotted once
 * and then iterated locally.
 */
public final class BeardifierIsolation {
    private static final Object SNAPSHOT_LOCK = new Object();
    private static final WeakHashMap<EnhancedBeardifierData, Snapshot> SNAPSHOTS =
            new WeakHashMap<>();

    private BeardifierIsolation() {}

    public static EnhancedBeardifierData isolateIfActive(EnhancedBeardifierData data) {
        if (data == null || !ActivationGuards.shouldApply()) {
            return data;
        }
        return isolate(data);
    }

    static EnhancedBeardifierData isolate(EnhancedBeardifierData data) {
        EnhancedBeardifierData source = data instanceof IsolatedBeardifierData isolated
                ? isolated.delegate()
                : data;
        Snapshot snapshot = snapshotOf(source);
        if (snapshot == null) {
            return source;
        }
        return new IsolatedBeardifierData(
                source,
                snapshot.pieces.iterator(),
                snapshot.junctions.iterator()
        );
    }

    private static Snapshot snapshotOf(EnhancedBeardifierData source) {
        synchronized (SNAPSHOT_LOCK) {
            Snapshot cached = SNAPSHOTS.get(source);
            if (cached != null) {
                return cached;
            }
            ObjectListIterator<EnhancedBeardifierRigid> pieceCursor = source.yungsapi_getEnhancedPieceIterator();
            ObjectListIterator<EnhancedJigsawJunction> junctionCursor = source.yungsapi_getEnhancedJunctionIterator();
            if (pieceCursor == null || junctionCursor == null) {
                return null;
            }
            Snapshot snapshot = new Snapshot(copyAndRewind(pieceCursor), copyAndRewind(junctionCursor));
            SNAPSHOTS.put(source, snapshot);
            return snapshot;
        }
    }

    private static <T> ObjectArrayList<T> copyAndRewind(ObjectListIterator<T> cursor) {
        cursor.back(Integer.MAX_VALUE);
        ObjectArrayList<T> copy = new ObjectArrayList<>();
        while (cursor.hasNext()) {
            copy.add(cursor.next());
        }
        cursor.back(Integer.MAX_VALUE);
        return copy;
    }

    private record Snapshot(
            ObjectArrayList<EnhancedBeardifierRigid> pieces,
            ObjectArrayList<EnhancedJigsawJunction> junctions
    ) {}

    static void clearSnapshotsForTest() {
        synchronized (SNAPSHOT_LOCK) {
            SNAPSHOTS.clear();
        }
    }

    static int cachedSnapshotCountForTest() {
        synchronized (SNAPSHOT_LOCK) {
            return SNAPSHOTS.size();
        }
    }
}
