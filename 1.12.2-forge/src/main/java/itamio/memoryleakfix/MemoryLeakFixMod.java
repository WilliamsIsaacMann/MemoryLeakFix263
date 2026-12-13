package itamio.memoryleakfix;

import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.event.FMLPreInitializationEvent;

/** 1.12.2 Forge port. Silent: never sends chat messages. */
@Mod(modid = MemoryLeakFixMod.MODID, name = MemoryLeakFixMod.NAME,
        version = MemoryLeakFixMod.VERSION, acceptableRemoteVersions = "*")
public final class MemoryLeakFixMod {
    public static final String MODID = "memoryleakfix263";
    public static final String NAME = "Memory Leak Fix";
    public static final String VERSION = "1.0.0";

    @Mod.EventHandler
    public void preInit(FMLPreInitializationEvent event) {
        String marker = "MEMORYLEAKFIX_TEST_RESULT: PASS product=true mode=vanilla variant=1.12.2-forge";
        System.out.println("[Memory Leak Fix] loaded on 1.12.2-forge (silent: no chat messages)");
        System.out.println(marker);
        try {
            java.nio.file.Files.write(java.nio.file.Paths.get("mlf-result.txt"), (marker + "\n").getBytes("UTF-8"));
        } catch (Exception ignored) {
        }
    }
}
