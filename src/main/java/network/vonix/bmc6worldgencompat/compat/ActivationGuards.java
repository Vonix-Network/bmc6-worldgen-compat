package network.vonix.bmc6worldgencompat.compat;

import net.neoforged.api.distmarker.Dist;
import net.neoforged.fml.loading.FMLLoader;
import net.neoforged.fml.loading.LoadingModList;
import net.neoforged.fml.loading.VersionInfo;
import net.neoforged.fml.loading.moddiscovery.ModFileInfo;
import net.neoforged.neoforgespi.language.IModInfo;
import net.neoforged.neoforgespi.locating.IModFile;

import java.io.InputStream;
import java.security.MessageDigest;
import java.util.HexFormat;
import java.util.List;
import java.util.Locale;
import java.util.Optional;

/**
 * Fail-closed activation for the supported BMC6 dedicated-server tuple. Any
 * mismatch leaves the mixin inert rather than rewriting unknown bytecode.
 */
public final class ActivationGuards {
    private static final org.slf4j.Logger LOGGER = org.slf4j.LoggerFactory.getLogger(ActivationGuards.class);
    private static final boolean ACTIVE = detect();

    private ActivationGuards() {}

    public static boolean shouldApply() {
        return ACTIVE;
    }

    static boolean detect() {
        try {
            FMLLoader loader = FMLLoader.getCurrentOrNull();
            if (loader == null) {
                return false;
            }
            if (loader.getDist() != Dist.DEDICATED_SERVER) {
                LOGGER.info(
                        "bmc6_worldgen_compat remaining inert: dist is {} (dedicated-server only)",
                        loader.getDist()
                );
                return false;
            }
            VersionInfo versions = loader.getVersionInfo();
            if (versions == null
                    || !SupportedTuple.MINECRAFT.equals(versions.mcVersion())
                    || !SupportedTuple.isNeoForgeSupported(versions.neoForgeVersion())) {
                LOGGER.warn(
                        "bmc6_worldgen_compat remaining inert: runtime tuple mc={} neoforge={} (need {}/{})",
                        versions == null ? "null" : versions.mcVersion(),
                        versions == null ? "null" : versions.neoForgeVersion(),
                        SupportedTuple.MINECRAFT,
                        SupportedTuple.NEOFORGE_MINIMUM + "+"
                );
                return false;
            }
            LoadingModList mods = loader.getLoadingModList();
            if (mods == null) {
                return false;
            }
            ModFileInfo yungs = mods.getModFileById(SupportedTuple.YUNGSAPI_MOD_ID);
            if (yungs == null) {
                LOGGER.warn("bmc6_worldgen_compat remaining inert: yungsapi is not loaded");
                return false;
            }
            String yungsVersion = yungsVersion(yungs);
            if (!SupportedTuple.YUNGSAPI_VERSION.equals(yungsVersion)) {
                LOGGER.warn(
                        "bmc6_worldgen_compat remaining inert: yungsapi version {} (need {})",
                        yungsVersion,
                        SupportedTuple.YUNGSAPI_VERSION
                );
                return false;
            }
            Optional<String> helperHash = helperClassSha256(yungs.getFile());
            if (helperHash.isEmpty() || !SupportedTuple.ENHANCED_BEARDIFIER_HELPER_SHA256.equals(helperHash.get())) {
                LOGGER.warn(
                        "bmc6_worldgen_compat remaining inert: EnhancedBeardifierHelper hash {} (need {})",
                        helperHash.orElse("missing"),
                        SupportedTuple.ENHANCED_BEARDIFIER_HELPER_SHA256
                );
                return false;
            }
            LOGGER.info(
                    "bmc6_worldgen_compat activating for Minecraft {} / NeoForge {} / yungsapi {} / helper {}",
                    versions.mcVersion(),
                    versions.neoForgeVersion(),
                    yungsVersion,
                    helperHash.get()
            );
            return true;
        } catch (Throwable thrown) {
            LOGGER.warn("bmc6_worldgen_compat remaining inert: guard evaluation failed", thrown);
            return false;
        }
    }

    private static String yungsVersion(ModFileInfo yungs) {
        List<IModInfo> infos = yungs.getMods();
        if (infos != null) {
            for (IModInfo info : infos) {
                if (SupportedTuple.YUNGSAPI_MOD_ID.equals(info.getModId()) && info.getVersion() != null) {
                    return info.getVersion().toString();
                }
            }
        }
        return yungs.versionString();
    }

    private static Optional<String> helperClassSha256(IModFile file) {
        if (file == null || file.getContents() == null) {
            return Optional.empty();
        }
        try (InputStream in = file.getContents().openFile(SupportedTuple.ENHANCED_BEARDIFIER_HELPER)) {
            if (in == null) {
                return Optional.empty();
            }
            byte[] bytes = in.readAllBytes();
            byte[] digest = MessageDigest.getInstance("SHA-256").digest(bytes);
            return Optional.of(HexFormat.of().formatHex(digest).toLowerCase(Locale.ROOT));
        } catch (Exception ignored) {
            return Optional.empty();
        }
    }
}
