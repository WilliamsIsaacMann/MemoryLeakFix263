# AGENTS.md — Memory Leak Fix (Itamio Modern Port)

Unofficial, LGPL-2.1-only modern port of **Memory Leak Fix** by FX (PR0CESS).
Repo: https://github.com/WilliamsIsaacMann/MemoryLeakFix263. The mod is
silent (never sends chat messages) and credits "Itamio, FX (PR0CESS)".

## Layout

- One standalone Gradle project per Minecraft/loader variant:
  `1.8.9-forge`, `1.12.2-forge`,
  `1.20.1-{fabric,forge}`, `1.21.1-{fabric,forge,neoforge}`,
  `1.21.4-{fabric,neoforge}`, `1.21.8-{fabric,neoforge}`,
  `1.21.11-{fabric,neoforge}`, `26.3-{fabric,forge,neoforge}`,
  `26.4-{fabric,forge,neoforge}` — 19 variants total. There is no root
  Gradle build; build and test only through GitHub Actions (user rule
  2027-01-01: never run local compiles/tests).
- Per modern variant: `src/main/java/itamio/memoryleakfix/`
  (`MemoryLeakFixShared`, `MemoryLeakFixVerifier`, `mixin/…`, loader entry),
  `src/main/resources/memoryleakfix.mixins.json`, loader metadata
  (`fabric.mod.json`, `META-INF/mods.toml`, `META-INF/neoforge.mods.toml`).
- Legacy variants (1.8.9/1.12.2) have no Mixin: `MemoryLeakFixClientHandler`
  (Forge events + reflection), `MemoryLeakFixVerifier`, `MemoryLeakFixShared`,
  `MemoryLeakFixMod`, `mcmod.info`.
- `.github/workflows/build.yml` — 19 build legs producing
  `memoryleakfix-<variant>-<version>.jar` artifacts.
- `.github/workflows/runtime-test.yml` — 24 legs using
  `headlesshq/mc-runtime-test@5.1.0`: 19 positive launcher legs (title screen →
  singleplayer world join → clean exit → in-game fix checks), 3 negative
  controls without the mod, 2 baseline benchmark legs.
- `.github/assets/` — README/CurseForge graphics
  (`mlf_before_after.png` is generated only from real CI artifacts; current
  numbers are from run 53116890923. Baseline legs exist only for
  1.20.1-forge and 26.3-forge — do not present an inferred 26.4 before-count
  as measured; 26.4 legs report fixed-run values only).
- `README.md` public docs; `CURSEFORGE_UPLOAD.md` publish metadata/rules.

## Versioning

Current version: **1.0.1** (1.0.0 was the broken stub upload). When shipping
code changes, bump the version everywhere: `gradle.properties` (`mod_version`),
`fabric.mod.json`, `META-INF/mods.toml` / `neoforge.mods.toml`, `mcmod.info`
(placeholder or literal), `MemoryLeakFixMod.VERSION` for legacy,
`MemoryLeakFixShared`/verifier don't embed it, and workflow jar paths
(`memoryleakfix-<variant>-1.0.1.jar`).

## Fix architecture (do not regress into stub/fake fixes)

- `biome_threadlocal` — 17 modern variants (1.20.1–26.4). `BiomeThreadLocalMixin`
  `@Redirect`s `ThreadLocal.withInitial` in `Biome.<init>` to one class-static
  shared ThreadLocal. Verifier fails unless registered biomes share exactly one
  cache instance (`distinct_caches=1`).
- `crosshair_clear` — all 19 variants. Modern `MinecraftTargetClearMixin`
  `@Inject`s at HEAD of `runTick(Z)V`, clears `crosshairPickEntity` + `hitResult`
  and counts clears/stale clears. Legacy Forge clears `Minecraft.pointedEntity`
  (`field_147125_j`) and `objectMouseOver` (`field_71476_x`) via reflection on
  `TickEvent.RenderTickEvent` START (not ClientTickEvent: that would break click
  handling). `pointedEntity`/`objectMouseOver` are SRG names at runtime; try
  MCP names first, then SRG.
- Title screen detection: 1.20.1–1.21.11 hook `Minecraft.setScreen(Screen)`.
  26.x removed `Minecraft.setScreen` (only `setScreenAndShow`) — 26.x variants
  use `GuiTitleScreenMixin` on `net.minecraft.client.gui.Gui.setScreen`.
- Removed TextureUtil MC-226729 claim/fix: vanilla 1.20.1–26.4 already frees
  the buffer; the old `@Redirect` target did not exist (`require=0` skipped it).
  Do not re-add unverified fixes or claims; README/description/image must match
  what the verifier actually proves.
- `MemoryLeakFixShared` holds counters/baseline/verify flags (no client
  imports). `MemoryLeakFixVerifier` is dormant unless `-Dmemoryleakfix.verify=true`;
  `-Dmemoryleakfix.baseline=true` keeps pre-fix behavior and logs
  `MEMORYLEAKFIX_BENCHMARK:` LEAK lines instead of PASS markers. Baseline verdicts
  require evidence: biome `LEAK` only when fields were found and
  `distinct_caches > 1`; crosshair `LEAK` only when `stale_seen_frames > 0`;
  probe failures emit `MEMORYLEAKFIX_VERIFY_ERROR` and fail CI. Never add
  unconditional PASS markers or fake stats; all evidence numbers come from CI.
- Legacy clear point is intentional: Forge 1.8.9/1.12.2 fire
  `onRenderTickStart` immediately before `GameRenderer.updateCameraAndRender`,
  which calls `getMouseOver` before rendering, so clearing on RenderTick START
  does not blank the block highlight or break clicks (verified in Forge patches).

## Loader/toolchain gotchas

- Fabric Loom 1.17/1.20 remaps mixin annotations in place; no refmap needed.
- Forge 1.20.1 uses MixinGradle 0.7.38 + `memoryleakfix.refmap.json` (the only
  variant with a refmap). Do not add the SpongePowered maven repo — it returned
  522 and all needed artifacts (mixin 0.8.5, ForgeGradle deps) exist on
  `maven.minecraftforge.net`.
- Forge 1.21.1/26.x and NeoForge 1.21.1–1.21.8 run with official member names;
  mixins are registered through the `MixinConfigs` manifest attribute.
- NeoForge 1.21.11+ (FancyModLoader 10) ignores the manifest `MixinConfigs`
  attribute for mod jars; it requires `[[mixins]] config="memoryleakfix.mixins.json"`
  in `META-INF/neoforge.mods.toml`. Keep the manifest attribute too for older
  versions. Affected variants: `1.21.11-neoforge`, `26.3-neoforge`,
  `26.4-neoforge`.
- Legacy 1.8.9/1.12.2 Forge does not bundle SpongePowered Mixin. ForgeGradle
  2.1 defaults to `-source 1.6`; both legacy builds set
  `sourceCompatibility = targetCompatibility = '1.8'` and UTF-8. Keep legacy
  code Java 8 only (no `Path.of`, `Files.writeString`, etc.).
- API splits: biome registry `registryOrThrow(Registries.BIOME)` for
  1.20.1/1.21.1 vs `lookupOrThrow(Registries.BIOME)` for 1.21.4+; screen field
  `mc.screen` for ≤1.21.11 vs `mc.gui.screen()` for 26.x; `Entity.tickCount`
  exists in all modern versions.
- MC 26.4 has no `mc-runtime-test-mod` release yet. CI stages the 26.3 driver
  jar with `mc-runtime-test: none` and patches its metadata range
  (`versionRange = "[26.3,26.4)"` → `"[26.3,26.5)"`, Fabric
  `"minecraft": "~26.3"` → `"~26.4"`). 26.4's RenderPearl renderer needs
  `-Drenderpearl.vulkan.allowcpudevice=true` under Xvfb (otherwise it skips
  llvmpipe Vulkan and OpenGL fails with "Couldn't find matching GLX visual").
  Remove the staging patch once an official 26.4 driver exists.
- CI network is flaky (Mojang piston-meta timeouts, SpongePowered 522): both
  workflows retry builds 3× with `timeout 8m` per attempt inside a 30-minute
  step (do not shrink the step timeout below the retry budget); runtime launch
  steps have a 20-minute timeout. Jobs are heavy (each builds its variant);
  allow ~15–25 minutes per run.
- 26.4 staged 26.3 mc-runtime-test driver jars are pinned by sha256 for
  `26.3-latest` fabric/forge/neoforge assets and the patch script fails hard if
  the metadata range replacement does not match. Update pins only when
  intentionally changing the driver (or remove staging once a 26.4 release
  exists).
- Baseline legs exist only for 1.20.1-forge and 26.3-forge; never present an
  inferred 26.4 before-count as measured (26.4 legs report fixed-run values).

## CI assertions (`runtime-test.yml`)

- Positive legs: world join line `Successfully finished.` or `Test successful!`;
  no `Mixin apply failed`, no `Crash report saved`; `MEMORYLEAKFIX_VERIFY:
  title_screen=true variant=<v>`; `world_joined=true`;
  `summary ... title_screen=true world_joined=true`;
  `fix biome_threadlocal=PASS biomes=N distinct_caches=1` (modern);
  `fix crosshair_clear=PASS clears>0 stale_clears>0`;
  `MEMORYLEAKFIX_TEST_RESULT: PASS product=true mode=ported variant=<v> fixes=<list>`.
- Negative controls (no mod jar staged): world joins and zero `MEMORYLEAKFIX_` lines.
- Baseline legs (1.20.1-forge, 26.3-forge): `MEMORYLEAKFIX_BENCHMARK: baseline=true
  variant=<v> title_screen=true world_joined=true`, `biome_threadlocal=LEAK ...
  distinct_caches=N`, `crosshair_clear=LEAK clears=0 stale_seen_frames=N`, and no
  `MEMORYLEAKFIX_TEST_RESULT: PASS`.

## Commands (run from repo root)

- Trigger CI: push a branch to `origin` (GitHub repo WilliamsIsaacMann/MemoryLeakFix263).
- Status: `gh run list --branch <branch> --limit 5 --json databaseId,name,status,conclusion`;
  `gh run view <run> --json jobs --jq '.jobs[] | "\(.databaseId) \(.status) \(.conclusion) \(.name)"'`.
- Job logs: `gh api repos/WilliamsIsaacMann/MemoryLeakFix263/actions/jobs/<jobId>/logs > /tmp/job.log`
  (`gh run view --job <id> --log` can return empty).
- Artifacts: `gh run download <run> -n runtime-<variant>-<control> -D /tmp/out`,
  then inspect `mlf.log` for `MEMORYLEAKFIX_` markers.
- Never run local Gradle builds/tests/typechecks. Local Python is fine for
  editing, API calls, and generating images.
- CurseForge API: project `1793144`, key at `~/.config/curseforge/api_token`
  (header `x-api-key`); legacy upload token at
  `~/.config/curseforge/legacy_api_token`. Ask the user before any upload or
  description edit. Jar names: `memoryleakfix-<variant>-1.0.1.jar`.

## CurseForge publishing (1.0.1 uploaded 2027-01-01)

- **1.0.1 is live (Under Review) on project 1793144**: 19/19 files uploaded
  from green build run `53121834609` (commit `4edc6c3`); file IDs
  `10794264–10794290` (full IDs/names/sha256 in
  `../cf-memoryleakfix-upload-1.0.1-results.json`). All 19 were verified via
  the authors console `_api`: fileName/displayName match, all 5 game-version
  tags present (MC + loader + Java + Client 9638 + Server 9639), release type,
  status `3` Under Review, download URLs live.
- **Legacy token uploads files; cookie jar verifies/edits console** (per
  `../README-CURSEFORGE-API.md` / `../CURSEFORGE-UPLOAD-FAST-PATH.md`):
  `POST https://minecraft.curseforge.com/api/projects/1793144/upload-file`,
  header `X-Api-Token`, multipart **string field** `metadata=<json>` + `file=@jar`.
  Export the authors session with userbrowser `cookie_export` (Sun March 8
  profile, `https://authors.curseforge.com`, confirm popup, 0600 temp file),
  use `curl -b <jar> https://authors.curseforge.com/_api/project-files?...`
  with `filter={"projectId":1793144}` to list/verify, then delete the jar.
  Never print/store cookies or tokens.
- Upload metadata shape that produced correct tags (same as CreateTNT):
  `gameVersions: [MC, loader, Java, 9638, 9639]`,
  `gameVersionNames: ["Client", "Server", <Fabric|Forge|NeoForge>]`,
  `releaseType: "release"`, `isMarkedForManualRelease: false`, `changelogType: "markdown"`.
  Do not mix with the Sethome-style `[MC, Java]` + names-only convention.
- **Artifact trap**: `gh run download 53121834609` for `build-1.8.9-forge`
  contains both `memoryleakfix-1.8.9-forge-1.0.1.jar` and
  `memoryleakfix-1.8.9-forge-1.0.1-sources.jar` — upload ONLY the product jar
  (exact filename `memoryleakfix-<variant>-1.0.1.jar`; check 19 distinct sha256).
- Immediately after upload the console API may report transient statuses `1`
  (18 files) and `19` (1.8.9-forge); within ~30s they settle to `3` Under
  Review with a `downloadUrl`. Do not treat 1/19 as failure or re-upload;
  re-list after a short wait. Status `5` = Rejected (check
  `/_api/project-files/files/<id>/status-log`); `4` = Approved; `8` = Archived.
- **Description rewrite applied 2027-01-01** via console API (cookie jar
  exported again, then deleted): `GET /_api/projects/description/1793144`
  returns capital `Description`; write with `PUT` JSON
  `{description, descriptionType: 1}` and HTML. Removed the false TextureUtil
  (MC-226729) fix claim, "18 variants", the stale "fixes ship on 1.20.1 /
  others just load" text and the untested Sodium/Embeddium compatibility
  claim; added verified 1.0.1 coverage for all 19 variants, removed-claims
  note, README/GitHub links.
- **Numbers-only rule (user, 2027-01-01):** public description/graphics must
  show only the before/after stats. Do NOT put verification-procedure prose
  in the CF description or images — no "title screen reached", "singleplayer
  world created & joined", "clean exit", "headless client", negative-control
  or launcher-leg counts. Those lines were removed from the description, the
  `mlf_fixes.png` graphic (dropped the "Verified inside the game" row) and
  the regenerated `mlf_before_after.png` (numbers-only cards; other stats:
  26.3 Forge 67→1/0→239, 26.4 68/1 and 304/269/277 clears, 1.8.9 Forge 55
  clears). The current description bullets and images contain only numbers.
- Images uploaded with `POST /_api/projects/1793144/upload-image` (multipart
  field `file`, returns a bare hosted URL), embedded as media.forgecdn.net
  URLs: banner `description_3eac67da-...png`; numbers-only fixes graphic
  `description_1cf6218a-...png`; numbers-only before/after stats
  `description_7572903f-...png` (the earlier fixes/evidence images were
  replaced and are no longer referenced). Do not re-add claims the verifier
  does not prove; there are no FPS measurements (verifier logs
  cache-instance/crosshair counts only).
- Still open: the 19 old 1.0.0 files remain active/approved on CF; archiving
  them was not requested.
