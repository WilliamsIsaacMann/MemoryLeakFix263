package itamio.memoryleakfix.mixin;

import itamio.memoryleakfix.MemoryLeakFixShared;
import itamio.memoryleakfix.MemoryLeakFixVerifier;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.HitResult;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Port of FX's Minecraft_targetClearMixin (target entity leak).
 * Stale crosshairPickEntity / hitResult values pin entities between
 * frames (for example while a screen is open and no new pick runs).
 * Clearing both at the head of every frame releases the reference.
 * Also drives the opt-in verifier.
 */
@Mixin(Minecraft.class)
public abstract class MinecraftTargetClearMixin {

    @Shadow
    public Entity crosshairPickEntity;

    @Shadow
    public HitResult hitResult;

    @Inject(method = "runTick(Z)V", at = @At("HEAD"))
    private void memoryLeakFix$resetTarget(boolean tick, CallbackInfo ci) {
        boolean stale = this.crosshairPickEntity != null || this.hitResult != null;
        if (MemoryLeakFixShared.BASELINE) {
            MemoryLeakFixShared.baselineStale(stale);
        } else {
            this.crosshairPickEntity = null;
            this.hitResult = null;
            MemoryLeakFixShared.crosshairCleared(stale);
        }
        MemoryLeakFixVerifier.onRunTick((Minecraft) (Object) this);
    }

    @Inject(method = "setScreen", at = @At("HEAD"))
    private void memoryLeakFix$recordScreen(net.minecraft.client.gui.screens.Screen screen, CallbackInfo ci) {
        MemoryLeakFixVerifier.onScreen(screen);
    }
}
