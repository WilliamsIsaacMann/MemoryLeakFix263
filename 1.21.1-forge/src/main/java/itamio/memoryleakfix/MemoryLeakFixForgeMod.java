package itamio.memoryleakfix;

import net.minecraftforge.fml.common.Mod;

/** Unofficial modern port of Memory Leak Fix by FX (LGPL-2.1-only). */
@Mod("memoryleakfix")
public class MemoryLeakFixForgeMod {
    public MemoryLeakFixForgeMod() {
        System.out.println("[1.21.1-forge] loaded - fixes: biome_threadlocal (shared cache), crosshair_clear (client)");
    }
}
