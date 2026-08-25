package network.vonix.bmc6worldgencompat.mixin;

import com.yungnickyoung.minecraft.yungsapi.world.structure.terrainadaptation.beardifier.EnhancedBeardifierData;
import com.yungnickyoung.minecraft.yungsapi.world.structure.terrainadaptation.beardifier.EnhancedBeardifierHelper;
import network.vonix.bmc6worldgencompat.compat.BeardifierIsolation;
import network.vonix.bmc6worldgencompat.compat.SupportedTuple;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

/**
 * Smallest safe hook: replace only the {@code EnhancedBeardifierData} argument of
 * the exact 6.1.1 {@code computeDensity} descriptor with a per-call isolated view.
 * Density math stays in YungsApi. Exceptions other than the shared-cursor race
 * still propagate.
 */
@Mixin(value = EnhancedBeardifierHelper.class, remap = false)
public abstract class EnhancedBeardifierHelperMixin {
    @ModifyVariable(
            method = SupportedTuple.COMPUTE_DENSITY_DESCRIPTOR,
            at = @At("HEAD"),
            argsOnly = true,
            require = 1
    )
    private static EnhancedBeardifierData bmc6$isolateSharedIterators(EnhancedBeardifierData data) {
        return BeardifierIsolation.isolateIfActive(data);
    }
}
