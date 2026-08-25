package network.vonix.bmc6worldgencompat.compat;

import com.yungnickyoung.minecraft.yungsapi.world.structure.terrainadaptation.beardifier.EnhancedBeardifierData;
import com.yungnickyoung.minecraft.yungsapi.world.structure.terrainadaptation.beardifier.EnhancedBeardifierRigid;
import com.yungnickyoung.minecraft.yungsapi.world.structure.terrainadaptation.beardifier.EnhancedJigsawJunction;
import it.unimi.dsi.fastutil.objects.ObjectListIterator;
import net.minecraft.world.level.levelgen.NoiseChunk;

/**
 * Per-call view of a Beardifier that exposes private iterators over a frozen
 * snapshot. Getters return the same local iterator instance for the duration of
 * one {@code computeDensity} invocation, matching the original field-get protocol.
 */
public final class IsolatedBeardifierData implements EnhancedBeardifierData {
    private final EnhancedBeardifierData delegate;
    private final ObjectListIterator<EnhancedBeardifierRigid> pieces;
    private final ObjectListIterator<EnhancedJigsawJunction> junctions;

    IsolatedBeardifierData(
            EnhancedBeardifierData delegate,
            ObjectListIterator<EnhancedBeardifierRigid> pieces,
            ObjectListIterator<EnhancedJigsawJunction> junctions
    ) {
        this.delegate = delegate;
        this.pieces = pieces;
        this.junctions = junctions;
    }

    EnhancedBeardifierData delegate() {
        return delegate;
    }

    @Override
    public ObjectListIterator<EnhancedBeardifierRigid> yungsapi_getEnhancedPieceIterator() {
        return pieces;
    }

    @Override
    public void yungsapi_setEnhancedPieceIterator(ObjectListIterator<EnhancedBeardifierRigid> iterator) {
        // Isolated views do not mutate the Beardifier-scoped cursor.
    }

    @Override
    public ObjectListIterator<EnhancedJigsawJunction> yungsapi_getEnhancedJunctionIterator() {
        return junctions;
    }

    @Override
    public void yungsapi_setEnhancedJunctionIterator(ObjectListIterator<EnhancedJigsawJunction> iterator) {
        // Isolated views do not mutate the Beardifier-scoped cursor.
    }

    @Override
    public NoiseChunk yungsapi_getNoiseChunk() {
        return delegate.yungsapi_getNoiseChunk();
    }

    @Override
    public void yungsapi_setNoiseChunk(NoiseChunk noiseChunk) {
        delegate.yungsapi_setNoiseChunk(noiseChunk);
    }
}
