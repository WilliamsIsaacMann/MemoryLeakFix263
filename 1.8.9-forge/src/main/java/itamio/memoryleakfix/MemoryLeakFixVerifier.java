package itamio.memoryleakfix;

import net.minecraft.client.Minecraft;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;

/**
 * Opt-in in-game verification harness for legacy Forge variants (Java 8).
 * Enabled with -Dmemoryleakfix.verify=true; baseline leak measurement with
 * -Dmemoryleakfix.baseline=true.
 */
public final class MemoryLeakFixVerifier {
    private static final String FIXES = "crosshair_clear";
    private static final List<String> REPORT = new ArrayList<>();
    private static boolean titleSeen;
    private static boolean worldLogged;
    private static boolean checked;
    private static int ticksInWorld;

    private MemoryLeakFixVerifier() {
    }

    private static boolean active() {
        return MemoryLeakFixShared.VERIFY || MemoryLeakFixShared.BASELINE;
    }

    private static void emit(String line) {
        REPORT.add(line);
        System.out.println(line);
        try {
            Files.write(Paths.get("mlf-result.txt"), String.join("\n", REPORT).getBytes(StandardCharsets.UTF_8));
        } catch (Exception ignored) {
        }
    }

    public static void onTitleScreen() {
        if (!active() || titleSeen) {
            return;
        }
        titleSeen = true;
        if (MemoryLeakFixShared.BASELINE) {
            emit("MEMORYLEAKFIX_BENCHMARK: baseline=true variant=" + MemoryLeakFixShared.VARIANT + " title_screen=true");
        } else {
            emit("MEMORYLEAKFIX_VERIFY: title_screen=true variant=" + MemoryLeakFixShared.VARIANT);
        }
    }

    public static void onClientTick(Minecraft mc) {
        if (!active()) {
            return;
        }
        if (mc.thePlayer != null && mc.theWorld != null && mc.currentScreen == null) {
            if (!worldLogged) {
                worldLogged = true;
                if (MemoryLeakFixShared.BASELINE) {
                    emit("MEMORYLEAKFIX_BENCHMARK: baseline=true variant=" + MemoryLeakFixShared.VARIANT + " world_joined=true");
                } else {
                    emit("MEMORYLEAKFIX_VERIFY: world_joined=true variant=" + MemoryLeakFixShared.VARIANT);
                }
            }
            ticksInWorld++;
            if (!checked && ticksInWorld >= 40) {
                checked = true;
                check();
            }
        }
    }

    private static void check() {
        boolean baseline = MemoryLeakFixShared.BASELINE;
        long clears = MemoryLeakFixShared.crosshairClears();
        long staleClears = MemoryLeakFixShared.staleClears();
        long staleFrames = MemoryLeakFixShared.baselineStaleFrames();
        boolean crosshairPass = clears > 0 && staleClears > 0;

        if (baseline) {
            boolean crosshairLeak = staleFrames > 0;
            emit("MEMORYLEAKFIX_BENCHMARK: baseline=true variant=" + MemoryLeakFixShared.VARIANT
                    + " title_screen=" + titleSeen + " world_joined=" + worldLogged);
            emit("MEMORYLEAKFIX_BENCHMARK: baseline=true variant=" + MemoryLeakFixShared.VARIANT
                    + " crosshair_clear=" + (crosshairLeak ? "LEAK" : "NOT_REPRODUCED")
                    + " clears=" + clears + " stale_seen_frames=" + staleFrames);
            return;
        }

        boolean ok = titleSeen && worldLogged && crosshairPass;
        emit("MEMORYLEAKFIX_VERIFY: summary variant=" + MemoryLeakFixShared.VARIANT
                + " title_screen=" + titleSeen + " world_joined=" + worldLogged);
        emit("MEMORYLEAKFIX_VERIFY: fix crosshair_clear=" + (crosshairPass ? "PASS" : "FAIL")
                + " clears=" + clears + " stale_clears=" + staleClears);
        emit("MEMORYLEAKFIX_TEST_RESULT: " + (ok ? "PASS product=true mode=ported" : "FAIL product=true mode=ported")
                + " variant=" + MemoryLeakFixShared.VARIANT + " fixes=" + FIXES);
    }
}
