package itamio.memoryleakfix;

import net.neoforged.fml.common.Mod;

/** Unofficial modern port of Memory Leak Fix by FX (LGPL-2.1-only). */
@Mod("memoryleakfix")
public class MemoryLeakFixNeoForgeMod {
    public MemoryLeakFixNeoForgeMod() {
        System.out.println("[1.21.11-neoforge] loaded - fixes: biome_threadlocal (shared cache), crosshair_clear (client)");
    }
}
