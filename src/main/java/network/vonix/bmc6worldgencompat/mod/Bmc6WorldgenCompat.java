package network.vonix.bmc6worldgencompat.mod;

import net.neoforged.fml.common.Mod;
import network.vonix.bmc6worldgencompat.compat.ActivationGuards;
import network.vonix.bmc6worldgencompat.compat.SupportedTuple;

/** Dedicated-server candidate entry point. Mixins apply only when guards pass. */
@Mod(SupportedTuple.MOD_ID)
public final class Bmc6WorldgenCompat {
    public Bmc6WorldgenCompat() {
        ActivationGuards.shouldApply();
    }
}
