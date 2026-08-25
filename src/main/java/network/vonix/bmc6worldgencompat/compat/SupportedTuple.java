package network.vonix.bmc6worldgencompat.compat;

/**
 * Activation tuple for this release. Unknown Minecraft, YUNG's API, helper,
 * or non-numeric NeoForge versions stay inert.
 */
public final class SupportedTuple {
    public static final String MOD_ID = "bmc6_worldgen_compat";
    public static final String MINECRAFT = "26.1.2";
    public static final String NEOFORGE_MINIMUM = "26.1.2.93";
    public static final String YUNGSAPI_MOD_ID = "yungsapi";
    public static final String YUNGSAPI_VERSION = "26.1.2-NeoForge-6.1.1";
    public static final String ENHANCED_BEARDIFIER_HELPER =
            "com/yungnickyoung/minecraft/yungsapi/world/structure/terrainadaptation/beardifier/EnhancedBeardifierHelper.class";
    public static final String ENHANCED_BEARDIFIER_HELPER_SHA256 =
            "3a10845034f0fd7e0d848be2234fb74e062ef9c0164a480b4460335b08b69a9c";
    public static final String COMPUTE_DENSITY_DESCRIPTOR =
            "computeDensity(Lnet/minecraft/world/level/levelgen/DensityFunction$FunctionContext;DLcom/yungnickyoung/minecraft/yungsapi/world/structure/terrainadaptation/beardifier/EnhancedBeardifierData;)D";

    public static boolean isNeoForgeSupported(String actual) {
        int[] minimum = numericVersion(NEOFORGE_MINIMUM);
        int[] candidate = numericVersion(actual);
        if (candidate == null) {
            return false;
        }
        int length = Math.max(minimum.length, candidate.length);
        for (int index = 0; index < length; index++) {
            int expectedPart = index < minimum.length ? minimum[index] : 0;
            int actualPart = index < candidate.length ? candidate[index] : 0;
            if (actualPart != expectedPart) {
                return actualPart > expectedPart;
            }
        }
        return true;
    }

    private static int[] numericVersion(String version) {
        if (version == null || version.isBlank()) {
            return null;
        }
        String[] parts = version.split("\\.", -1);
        int[] numbers = new int[parts.length];
        try {
            for (int index = 0; index < parts.length; index++) {
                if (parts[index].isEmpty() || !isDecimal(parts[index])) {
                    return null;
                }
                numbers[index] = Integer.parseInt(parts[index]);
            }
            return numbers;
        } catch (NumberFormatException ignored) {
            return null;
        }
    }

    private static boolean isDecimal(String value) {
        for (int index = 0; index < value.length(); index++) {
            char character = value.charAt(index);
            if (character < '0' || character > '9') {
                return false;
            }
        }
        return true;
    }

    private SupportedTuple() {}
}
