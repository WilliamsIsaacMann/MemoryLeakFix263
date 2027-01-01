package itamio.memoryleakfix.mixin;

import itamio.memoryleakfix.MemoryLeakFixVerifier;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.screens.Screen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * 26.x moved Screen handling from Minecraft to Gui; record when the
 * title screen is shown so the verifier can prove it was reached.
 */
@Mixin(Gui.class)
public abstract class GuiTitleScreenMixin {

    @Inject(method = "setScreen", at = @At("HEAD"))
    private void memoryLeakFix$recordScreen(Screen screen, CallbackInfo ci) {
        MemoryLeakFixVerifier.onScreen(screen);
    }
}
