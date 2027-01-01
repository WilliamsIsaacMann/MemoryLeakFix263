package itamio.memoryleakfix;

import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.fml.common.FMLCommonHandler;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.event.FMLPreInitializationEvent;

/** 1.12.2 Forge port. Silent: never sends chat messages. */
@Mod(modid = MemoryLeakFixMod.MODID, name = MemoryLeakFixMod.NAME,
        version = MemoryLeakFixMod.VERSION, acceptableRemoteVersions = "*")
public final class MemoryLeakFixMod {
    public static final String MODID = "memoryleakfix263";
    public static final String NAME = "Memory Leak Fix";
    public static final String VERSION = "1.0.1";

    @Mod.EventHandler
    public void preInit(FMLPreInitializationEvent event) {
        System.out.println("[1.12.2-forge] loaded - fixes: crosshair_clear (client-side)");
        if (FMLCommonHandler.instance().getSide().isClient()) {
            MinecraftForge.EVENT_BUS.register(new MemoryLeakFixClientHandler());
        }
    }
}
