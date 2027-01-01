# Memory Leak Fix — Itamio Modern Port

Unofficial modern port of **Memory Leak Fix** by FX (PR0CESS), licensed
LGPL-2.1-only. Every one of the 19 version + loader variants ships a real
fix that is verified at runtime in GitHub Actions: build the jar, launch a
headless Minecraft client, reach the title screen, create/join a singleplayer
world, prove the fixes are active in-game, and exit cleanly without a crash
or mixin failure.

![What it fixes](.github/assets/mlf_fixes.png)

## What it fixes

| Fix | 1.20.1 – 26.4 (17 modern variants) | 1.8.9 / 1.12.2 (2 legacy variants) |
|---|---|---|
| **Biome temperature cache** | `BiomeThreadLocalMixin` redirects `ThreadLocal.withInitial` in `Biome.<init>` to one shared static `ThreadLocal` | Not applicable — these versions have no biome temperature cache (added in 1.14.4) |
| **Crosshair target pinning** | `MinecraftTargetClearMixin` clears `crosshairPickEntity` + `hitResult` at the head of every `runTick(boolean)` | Forge event handler clears `pointedEntity` + `objectMouseOver` via reflection at `RenderTickEvent` START |

Both fixes come from FX's original mod and are checked at runtime by the
in-game verifier:

- `biome_threadlocal` — counts distinct `ThreadLocal` cache instances across
  every registered biome. Vanilla allocates one per `Biome` instance; the fix
  must leave exactly **1** shared instance across all biomes.
- `crosshair_clear` — counts cleared frames and stale-target frames. The fix
  must actually clear the fields, including frames where a stale target was
  present.

Removed claims (vanilla already fixes these or the old targets were dead):

- **TextureUtil free buffer (MC-226729)** — vanilla 1.20.1–26.4 already frees
  the buffer in `TextureUtil.readResource`; the old `@Redirect` target did not
  exist, so it was dead code (`require=0`). The claim and mixin were removed.
- **TagKey interner (MC-248621)** — fixed in vanilla 1.18.2; not present in
  1.20.1+.
- **Entity memories (MC-260605)** — fixed in vanilla 1.19.4.
- **Drowned navigation (MC-202246)** — original targeted 1.16.x only.
- **Huge screenshot leak** — requires MixinExtras; not ported and not claimed.

## Before / after evidence

![Before and after — measured in-game](.github/assets/mlf_before_after.png)

All numbers are copied from GitHub Actions artifacts for the final green run
[`53116890923`](https://github.com/WilliamsIsaacMann/MemoryLeakFix263/actions/runs/53116890923)
(19/19 positive launcher legs, 3 negative controls, 2 baseline legs) — none are
synthetic. "Before" is the same 1.0.1 jar with `-Dmemoryleakfix.baseline=true`
(pre-fix vanilla behaviour, measured by the same verifier); "After" is the
normal jar. Baseline legs exist for 1.20.1-forge and 26.3-forge; the 26.4 legs
are fixed-run measurements (no 26.4 baseline leg is run yet, so no 26.4
before-count is claimed).

What the same-run comparisons show:

- 1.20.1-forge baseline → fixed: **64 → 1** distinct ThreadLocal cache
  instances across the same 64 registered biomes; **0 clears over 15 stale
  frames → 1240 clears, 12 stale targets dropped**.
- Both runs reached the title screen, created/joined a singleplayer world,
  logged `Successfully finished.`, and had no crash or mixin failure.
- 26.3-forge baseline → fixed: biome caches **67 → 1**; crosshair clears
  **0 → 239** (baseline saw 8 stale frames; the fix dropped 10 stale targets).
- 26.4 fixed legs: 68 biomes share **1** cache; crosshair clears 304 (Forge),
  269 (Fabric), 277 (NeoForge).
- 1.8.9-forge legacy: `crosshair_clear` PASS (55 clears) plus title screen and
  world join in the same run.
- Mod-not-installed controls (1.20.1 Forge, 1.21.4 NeoForge, 26.3 Fabric):
  world joined normally with zero mod markers.

## Variant matrix (version 1.0.1)

| Variant | Loader | Java | Fixes verified |
|---|---|---|---|
| 1.20.1-forge | Forge 47.4.20 | 17 | biome_threadlocal + crosshair_clear |
| 1.20.1-fabric | Fabric 0.15.11 | 17 | biome_threadlocal + crosshair_clear |
| 1.21.1-fabric | Fabric 0.16.9 | 21 | biome_threadlocal + crosshair_clear |
| 1.21.1-forge | Forge 52.1.21 | 21 | biome_threadlocal + crosshair_clear |
| 1.21.1-neoforge | NeoForge 21.1.234 | 21 | biome_threadlocal + crosshair_clear |
| 1.21.4-fabric | Fabric 0.16.14 | 21 | biome_threadlocal + crosshair_clear |
| 1.21.4-neoforge | NeoForge 21.4.161 | 21 | biome_threadlocal + crosshair_clear |
| 1.21.8-fabric | Fabric 0.16.10 | 21 | biome_threadlocal + crosshair_clear |
| 1.21.8-neoforge | NeoForge 21.8.57 | 21 | biome_threadlocal + crosshair_clear |
| 1.21.11-fabric | Fabric 0.19.3 | 21 | biome_threadlocal + crosshair_clear |
| 1.21.11-neoforge | NeoForge 21.11.48 | 21 | biome_threadlocal + crosshair_clear |
| 26.3-fabric | Fabric 0.20.1 | 25 | biome_threadlocal + crosshair_clear |
| 26.3-forge | Forge 66.1.5 | 25 | biome_threadlocal + crosshair_clear |
| 26.3-neoforge | NeoForge 26.3.0.101 | 25 | biome_threadlocal + crosshair_clear |
| 26.4-fabric | Fabric 0.20.1 | 25 | biome_threadlocal + crosshair_clear |
| 26.4-forge | Forge 67.0.4 | 25 | biome_threadlocal + crosshair_clear |
| 26.4-neoforge | NeoForge 26.4.0.21-beta | 25 | biome_threadlocal + crosshair_clear |
| 1.12.2-forge | Forge 14.23.5.2847 | 8 | crosshair_clear |
| 1.8.9-forge | Forge 11.15.1.2318 | 8 | crosshair_clear |

## Verification

Two GitHub Actions workflows run on every push:

- **`build.yml`** — 19 matrix legs, one per variant, each producing
  `memoryleakfix-<variant>-1.0.1.jar`.
- **`runtime-test.yml`** — 24 legs using `headlesshq/mc-runtime-test@5.1.0`:
  - 19 **positive** launcher legs: build the jar, stage it with the headless
    test driver, launch the real client, reach the title screen, create and
    join a singleplayer world, verify both fixes in-game, exit cleanly.
    Asserted markers:
    - `MEMORYLEAKFIX_VERIFY: title_screen=true variant=<variant>`
    - `MEMORYLEAKFIX_VERIFY: world_joined=true variant=<variant>`
    - `MEMORYLEAKFIX_VERIFY: fix biome_threadlocal=PASS biomes=N distinct_caches=1`
    - `MEMORYLEAKFIX_VERIFY: fix crosshair_clear=PASS clears=N stale_clears=N`
    - `MEMORYLEAKFIX_TEST_RESULT: PASS product=true mode=ported variant=<variant> fixes=<list>`
    - plus the launcher's own `Successfully finished.` / `Test successful!`
      world-join line, with no `Mixin apply failed` or `Crash report saved`.
  - 3 **negative controls** (no mod jar): the game must still create/join a
    world and emit zero `MEMORYLEAKFIX_` markers.
  - 2 **baseline benchmark** legs (1.20.1-forge, 26.3-forge): the same jar with
    `-Dmemoryleakfix.baseline=true` keeps pre-fix behaviour and logs
    `MEMORYLEAKFIX_BENCHMARK: ... LEAK` values; it must not emit a PASS marker.

The verifier is dormant unless the game is launched with
`-Dmemoryleakfix.verify=true` (or `-Dmemoryleakfix.baseline=true`). There is no
unconditional PASS marker at mod init: the old 1.0.0 files printed a marker
without ever checking the fixes.

Notes:

- 26.4 has no `mc-runtime-test-mod` release yet. CI stages the 26.3 driver jar
  (its hooks were verified identical against both client jars) with the
  driver's Minecraft dependency range widened to 26.4, and launches with
  `-Drenderpearl.vulkan.allowcpudevice=true` so RenderPearl accepts the
  software Vulkan device under Xvfb.
- Rerun locally with GitHub Actions (the repo is set up so every variant builds
  independently); see `AGENTS.md` for the CI commands and loader gotchas.

## Installation

1. Install the matching mod loader for your Minecraft version (see table).
2. Drop `memoryleakfix-<variant>-1.0.1.jar` into your `mods` folder.
3. For Fabric variants, Fabric API is required.

## Credit

Unofficial port by **Itamio**. Original mod and all credit for the
concept, design, and logic go to **FX (PR0CESS)**.

- Original mod: https://modrinth.com/mod/memoryleakfix
- Original source: https://github.com/fxmorin/memoryLeakFix
- Leak explanations: https://github.com/fxmorin/memoryLeakFix/wiki/Current-Fixes
- License: LGPL-2.1-only — see `LICENSE` and `NOTICE`.
