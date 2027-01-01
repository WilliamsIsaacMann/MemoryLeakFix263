package itamio.memoryleakfix;

/**
 * Side- and loader-agnostic state shared by mixins and the in-game verifier.
 * Kept free of client-only classes so dedicated servers never load them.
 */
public final class MemoryLeakFixShared {
    public static final String VARIANT = "1.21.11-neoforge";
    public static final boolean BASELINE = Boolean.getBoolean("memoryleakfix.baseline");
    public static final boolean VERIFY = Boolean.getBoolean("memoryleakfix.verify");

    private static long crosshairClears;
    private static long staleClears;
    private static long baselineStaleFrames;

    private MemoryLeakFixShared() {
    }

    public static void crosshairCleared(boolean hadStale) {
        crosshairClears++;
        if (hadStale) {
            staleClears++;
        }
    }

    public static void baselineStale(boolean hadStale) {
        if (hadStale) {
            baselineStaleFrames++;
        }
    }

    public static long crosshairClears() {
        return crosshairClears;
    }

    public static long staleClears() {
        return staleClears;
    }

    public static long baselineStaleFrames() {
        return baselineStaleFrames;
    }
}
