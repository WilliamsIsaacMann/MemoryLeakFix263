package itamio.memoryleakfix;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiMainMenu;
import net.minecraftforge.client.event.GuiOpenEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;

import java.lang.reflect.Field;

/**
 * Legacy Forge (1.8.9 / 1.12.2) equivalent of Minecraft_targetClearMixin:
 * clears Minecraft.pointedEntity and Minecraft.objectMouseOver right before
 * each rendered frame (before getMouseOver repopulates them), so stale
 * targets cannot pin entities while no new pick runs. Uses Forge events
 * because legacy Forge does not bundle SpongePowered Mixin.
 */
public final class MemoryLeakFixClientHandler {
    private static Field pointedEntityField;
    private static Field objectMouseOverField;
    private static boolean fieldsResolved;

    @SubscribeEvent
    public void onGuiOpen(GuiOpenEvent event) {
        if (event.getGui() instanceof GuiMainMenu) {
            MemoryLeakFixVerifier.onTitleScreen();
        }
    }

    @SubscribeEvent
    public void onRenderTick(TickEvent.RenderTickEvent event) {
        if (event.phase != TickEvent.Phase.START) {
            return;
        }
        Minecraft mc = Minecraft.getMinecraft();
        resolveFields();
        try {
            Object pointed = pointedEntityField != null ? pointedEntityField.get(mc) : null;
            Object hit = objectMouseOverField != null ? objectMouseOverField.get(mc) : null;
            boolean stale = pointed != null || hit != null;
            if (MemoryLeakFixShared.BASELINE) {
                MemoryLeakFixShared.baselineStale(stale);
            } else if (pointedEntityField != null && objectMouseOverField != null) {
                pointedEntityField.set(mc, null);
                objectMouseOverField.set(mc, null);
                MemoryLeakFixShared.crosshairCleared(stale);
            }
        } catch (Throwable ignored) {
        }
    }

    @SubscribeEvent
    public void onClientTick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.START) {
            return;
        }
        MemoryLeakFixVerifier.onClientTick(Minecraft.getMinecraft());
    }

    private static void resolveFields() {
        if (fieldsResolved) {
            return;
        }
        fieldsResolved = true;
        pointedEntityField = findField("pointedEntity", "field_147125_j");
        objectMouseOverField = findField("objectMouseOver", "field_71476_x");
        if (pointedEntityField == null || objectMouseOverField == null) {
            System.out.println("MEMORYLEAKFIX_VERIFY_ERROR: could not resolve Minecraft target fields"
                    + " pointedEntity=" + pointedEntityField + " objectMouseOver=" + objectMouseOverField);
        }
    }

    private static Field findField(String... names) {
        for (String name : names) {
            try {
                Field field = Minecraft.class.getDeclaredField(name);
                field.setAccessible(true);
                return field;
            } catch (Throwable ignored) {
            }
        }
        return null;
    }
}
