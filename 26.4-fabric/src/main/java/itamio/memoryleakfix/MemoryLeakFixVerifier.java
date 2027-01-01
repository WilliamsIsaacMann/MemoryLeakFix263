package itamio.memoryleakfix;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.biome.Biome;

import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.IdentityHashMap;
import java.util.List;

/**
 * Opt-in in-game verification harness (enabled with -Dmemoryleakfix.verify=true).
 * Confirms the client reached the title screen, joined a singleplayer world,
 * and that the ported fixes are really active at runtime. With
 * -Dmemoryleakfix.baseline=true the fix handlers emulate pre-fix vanilla
 * behaviour and this harness records the reproduced leak instead.
 */
public final class MemoryLeakFixVerifier {
    private static final String FIXES = "biome_threadlocal,crosshair_clear";
    private static final List<String> REPORT = new ArrayList<>();
    private static boolean titleSeen;
    private static boolean worldLogged;
    private static boolean checked;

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

    public static void onScreen(Screen screen) {
        if (!active() || titleSeen || !(screen instanceof TitleScreen)) {
            return;
        }
        titleSeen = true;
        if (MemoryLeakFixShared.BASELINE) {
            emit("MEMORYLEAKFIX_BENCHMARK: baseline=true variant=" + MemoryLeakFixShared.VARIANT + " title_screen=true");
        } else {
            emit("MEMORYLEAKFIX_VERIFY: title_screen=true variant=" + MemoryLeakFixShared.VARIANT);
        }
    }

    public static void onRunTick(Minecraft mc) {
        if (!active()) {
            return;
        }
        if (mc.player != null && mc.level != null && mc.gui.screen() == null) {
            if (!worldLogged) {
                worldLogged = true;
                if (MemoryLeakFixShared.BASELINE) {
                    emit("MEMORYLEAKFIX_BENCHMARK: baseline=true variant=" + MemoryLeakFixShared.VARIANT + " world_joined=true");
                } else {
                    emit("MEMORYLEAKFIX_VERIFY: world_joined=true variant=" + MemoryLeakFixShared.VARIANT);
                }
            }
            if (!checked && mc.player.tickCount >= 40) {
                checked = true;
                check(mc);
            }
        }
    }

    private static void check(Minecraft mc) {
        boolean baseline = MemoryLeakFixShared.BASELINE;
        int biomes = 0;
        int distinct = 0;
        int cacheFields = 0;
        try {
            Registry<Biome> registry = mc.level.registryAccess().lookupOrThrow(Registries.BIOME);
            List<Field> fields = new ArrayList<>();
            for (Field field : Biome.class.getDeclaredFields()) {
                if (!Modifier.isStatic(field.getModifiers()) && ThreadLocal.class.isAssignableFrom(field.getType())) {
                    field.setAccessible(true);
                    fields.add(field);
                }
            }
            cacheFields = fields.size();
            IdentityHashMap<Object, Boolean> seen = new IdentityHashMap<>();
            for (Biome biome : registry) {
                biomes++;
                for (Field field : fields) {
                    Object cache = field.get(biome);
                    if (cache != null) {
                        seen.put(cache, Boolean.TRUE);
                    }
                }
            }
            distinct = seen.size();
        } catch (Throwable t) {
            System.out.println("MEMORYLEAKFIX_VERIFY_ERROR: biome check failed: " + t);
        }
        boolean biomePass = cacheFields > 0 && biomes > 1 && distinct == 1;

        long clears = MemoryLeakFixShared.crosshairClears();
        long staleClears = MemoryLeakFixShared.staleClears();
        long staleFrames = MemoryLeakFixShared.baselineStaleFrames();
        boolean crosshairPass = clears > 0 && staleClears > 0;

        if (baseline) {
            boolean biomeLeak = cacheFields > 0 && biomes > 1 && distinct > 1;
            boolean crosshairLeak = staleFrames > 0;
            if (cacheFields == 0 || biomes <= 1) {
                emit("MEMORYLEAKFIX_VERIFY_ERROR: baseline biome probe found fields=" + cacheFields
                        + " biomes=" + biomes);
            }
            emit("MEMORYLEAKFIX_BENCHMARK: baseline=true variant=" + MemoryLeakFixShared.VARIANT
                    + " title_screen=" + titleSeen + " world_joined=" + worldLogged);
            emit("MEMORYLEAKFIX_BENCHMARK: baseline=true variant=" + MemoryLeakFixShared.VARIANT
                    + " biome_threadlocal=" + (biomeLeak ? "LEAK" : "NOT_REPRODUCED")
                    + " biomes=" + biomes + " distinct_caches=" + distinct + " tempcache_fields=" + cacheFields);
            emit("MEMORYLEAKFIX_BENCHMARK: baseline=true variant=" + MemoryLeakFixShared.VARIANT
                    + " crosshair_clear=" + (crosshairLeak ? "LEAK" : "NOT_REPRODUCED")
                    + " clears=" + clears + " stale_seen_frames=" + staleFrames);
            return;
        }

        boolean ok = titleSeen && worldLogged && biomePass && crosshairPass;
        emit("MEMORYLEAKFIX_VERIFY: summary variant=" + MemoryLeakFixShared.VARIANT
                + " title_screen=" + titleSeen + " world_joined=" + worldLogged);
        emit("MEMORYLEAKFIX_VERIFY: fix biome_threadlocal=" + (biomePass ? "PASS" : "FAIL")
                + " biomes=" + biomes + " distinct_caches=" + distinct + " tempcache_fields=" + cacheFields);
        emit("MEMORYLEAKFIX_VERIFY: fix crosshair_clear=" + (crosshairPass ? "PASS" : "FAIL")
                + " clears=" + clears + " stale_clears=" + staleClears);
        emit("MEMORYLEAKFIX_TEST_RESULT: " + (ok ? "PASS product=true mode=ported" : "FAIL product=true mode=ported")
                + " variant=" + MemoryLeakFixShared.VARIANT + " fixes=" + FIXES);
    }
}
