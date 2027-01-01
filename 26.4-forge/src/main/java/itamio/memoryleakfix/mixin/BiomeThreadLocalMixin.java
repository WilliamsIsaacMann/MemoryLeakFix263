package itamio.memoryleakfix.mixin;

import itamio.memoryleakfix.MemoryLeakFixShared;
import net.minecraft.world.level.biome.Biome;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

import java.util.function.Supplier;

/**
 * Port of FX's Biome_threadLocalMixin (biome temperature cache leak).
 * Vanilla creates the cache ThreadLocal as an instance field of every
 * Biome, so each biome (and each thread that touches it) gets its own
 * 1024-entry Long2FloatLinkedOpenHashMap. Sharing one static ThreadLocal
 * fixes the leak. In baseline measurement mode the pre-fix per-instance
 * behaviour is preserved so the leak can be reproduced and recorded.
 */
@Mixin(Biome.class)
public abstract class BiomeThreadLocalMixin {

    private static ThreadLocal memoryLeakFix$sharedTempCache;

    @Redirect(method = "<init>", at = @At(value = "INVOKE",
            target = "Ljava/lang/ThreadLocal;withInitial(Ljava/util/function/Supplier;)Ljava/lang/ThreadLocal;"))
    private ThreadLocal memoryLeakFix$useSharedThreadLocal(Supplier<?> supplier) {
        if (MemoryLeakFixShared.BASELINE) {
            return ThreadLocal.withInitial(supplier);
        }
        if (memoryLeakFix$sharedTempCache == null) {
            memoryLeakFix$sharedTempCache = ThreadLocal.withInitial(supplier);
        }
        return memoryLeakFix$sharedTempCache;
    }
}
