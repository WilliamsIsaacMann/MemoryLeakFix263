# CurseForge upload notes (Memory Leak Fix modern port)

## Credentials
- Legacy author API token: `~/.config/curseforge/legacy_api_token` (0600)
- Studios API key: `~/.config/curseforge/api_token` (0600)
- In the parent workspace: `KeepInventoryPorts/CURSEFORGE_KEYS.md` (gitignored)

## Project
- Project ID: `1793144` (`memory-leak-fix-modern-port`)
- Upload endpoint: `POST https://minecraft.curseforge.com/api/projects/1793144/upload-file`
- Auth header: `X-Api-Token: <legacy token>`
- Multipart fields: `file=@<jar>` and `metadata=<json string>`
- Display name: `Memory Leak Fix — Itamio Modern Port 1.0.1 (<loader> <version>)`

Version 1.0.0 files currently on CurseForge are the old stubs (unverified
fixes / false claims). 1.0.1 is the real, runtime-verified release. **Ask the
user for confirmation before uploading 1.0.1 files or editing the project
description.**

Metadata shape:
```json
{
  "displayName": "Memory Leak Fix — Itamio Modern Port 1.0.1 (fabric 1.21.4)",
  "gameVersions": [12281, 7499, 11135, 9638, 9639],
  "releaseType": "release",
  "changelog": "1.0.1 — real, runtime-verified fixes for all 19 variants: shared biome temperature cache (1.20.1–26.4), stale crosshair target clear (all variants); removed the TextureUtil claim; in-game verifier proves title screen + world join + fixes active in GitHub Actions.",
  "changelogType": "text"
}
```

`gameVersions` must include the Minecraft version, the mod loader, the Java
version, and both environments (`Client` 9638 and `Server` 9639).

## Version IDs
Minecraft (numeric IDs, verified from the legacy `/api/game/versions` list):
- 1.8.9 → `5806`
- 1.12.2 → `6756`
- 1.20.1 → `9990`
- 1.21.1 → `11779`, 1.21.4 → `12281`, 1.21.8 → `13620`, 1.21.11 → `14406`
- 26.3 → `17045`, 26.4 → `17552`

Mod loaders: Forge `7498`, Fabric `7499`, NeoForge `10150`

Java: Java 8 `4458`, Java 17 `8326`, Java 21 `11135`, Java 25 `14454`

Environment: Client `9638`, Server `9639`

Per-variant gameVersions recipe:
- 1.8.9-forge: `[5806, 7498, 4458, 9638, 9639]`
- 1.12.2-forge: `[6756, 7498, 4458, 9638, 9639]`
- 1.20.1-fabric: `[9990, 7499, 8326, 9638, 9639]`
- 1.20.1-forge: `[9990, 7498, 8326, 9638, 9639]`
- 1.21.1-fabric: `[11779, 7499, 11135, 9638, 9639]`
- 1.21.1-forge: `[11779, 7498, 11135, 9638, 9639]`
- 1.21.1-neoforge: `[11779, 10150, 11135, 9638, 9639]`
- 1.21.4-fabric: `[12281, 7499, 11135, 9638, 9639]`
- 1.21.4-neoforge: `[12281, 10150, 11135, 9638, 9639]`
- 1.21.8-fabric: `[13620, 7499, 11135, 9638, 9639]`
- 1.21.8-neoforge: `[13620, 10150, 11135, 9638, 9639]`
- 1.21.11-fabric: `[14406, 7499, 11135, 9638, 9639]`
- 1.21.11-neoforge: `[14406, 10150, 11135, 9638, 9639]`
- 26.3-fabric: `[17045, 7499, 14454, 9638, 9639]`
- 26.3-forge: `[17045, 7498, 14454, 9638, 9639]`
- 26.3-neoforge: `[17045, 10150, 14454, 9638, 9639]`
- 26.4-fabric: `[17552, 7499, 14454, 9638, 9639]`
- 26.4-forge: `[17552, 7498, 14454, 9638, 9639]`
- 26.4-neoforge: `[17552, 10150, 14454, 9638, 9639]`

## Prepared description update (not applied — ask user first)
Remove the TextureUtil / MC-226729 claim and the blanket "vanilla-absorbed"
wording. Suggested description body:

> Unofficial modern port of Memory Leak Fix by FX (PR0CESS). Fixes two real
> leaks, verified at runtime in GitHub Actions for all 19 version + loader
> variants (1.8.9 → 26.4, Forge / Fabric / NeoForge):
> **Biome temperature cache** (1.20.1–26.4): one shared ThreadLocal instead of
> one cache per Biome instance.
> **Crosshair target pinning** (all variants): stale crosshair entity/block
> picks are cleared every tick so entities are not pinned.
> Every build is launched in a headless client (title screen → singleplayer
> world) and the fixes are checked in-game; before/after statistics come from
> those real runs. TextureUtil, TagKey interner and entity memories were
> removed from the claim list because vanilla already fixes them. Client-side
> fixes; silent (no chat messages); LGPL-2.1-only.

## Rule
Upload ONLY jars named `memoryleakfix-<variant>-1.0.1.jar` whose matching
GitHub `build` and `runtime-test` legs are green on the current commit. Never
upload probe or test jars. After upload, verify the file appears on the
authors files page with the correct display name, game version, loader, and
status. Do not edit the project description or upload anything without the
user's explicit confirmation.

## 1.0.1 publication record (2027-01-01)

Uploaded all 19 product jars from green CI run `53121834609` (head `4edc6c3`)
to project 1793144 via the legacy token endpoint. All returned HTTP 200 and
were verified through the authors console `_api` (cookie jar deleted after):
fileName/displayName/tags/releaseType match, status `3` Under Review with
download URLs live.

| Variant | File ID | Display name |
|---|---:|---|
| 1.8.9-forge | 10794264 | Memory Leak Fix — Itamio Modern Port 1.0.1 (forge 1.8.9) |
| 1.12.2-forge | 10794267 | Memory Leak Fix — Itamio Modern Port 1.0.1 (forge 1.12.2) |
| 1.20.1-fabric | 10794269 | Memory Leak Fix — Itamio Modern Port 1.0.1 (fabric 1.20.1) |
| 1.20.1-forge | 10794270 | Memory Leak Fix — Itamio Modern Port 1.0.1 (forge 1.20.1) |
| 1.21.1-fabric | 10794271 | Memory Leak Fix — Itamio Modern Port 1.0.1 (fabric 1.21.1) |
| 1.21.1-forge | 10794272 | Memory Leak Fix — Itamio Modern Port 1.0.1 (forge 1.21.1) |
| 1.21.1-neoforge | 10794273 | Memory Leak Fix — Itamio Modern Port 1.0.1 (neoforge 1.21.1) |
| 1.21.4-fabric | 10794274 | Memory Leak Fix — Itamio Modern Port 1.0.1 (fabric 1.21.4) |
| 1.21.4-neoforge | 10794276 | Memory Leak Fix — Itamio Modern Port 1.0.1 (neoforge 1.21.4) |
| 1.21.8-fabric | 10794277 | Memory Leak Fix — Itamio Modern Port 1.0.1 (fabric 1.21.8) |
| 1.21.8-neoforge | 10794278 | Memory Leak Fix — Itamio Modern Port 1.0.1 (neoforge 1.21.8) |
| 1.21.11-fabric | 10794279 | Memory Leak Fix — Itamio Modern Port 1.0.1 (fabric 1.21.11) |
| 1.21.11-neoforge | 10794281 | Memory Leak Fix — Itamio Modern Port 1.0.1 (neoforge 1.21.11) |
| 26.3-fabric | 10794282 | Memory Leak Fix — Itamio Modern Port 1.0.1 (fabric 26.3) |
| 26.3-forge | 10794283 | Memory Leak Fix — Itamio Modern Port 1.0.1 (forge 26.3) |
| 26.3-neoforge | 10794284 | Memory Leak Fix — Itamio Modern Port 1.0.1 (neoforge 26.3) |
| 26.4-fabric | 10794286 | Memory Leak Fix — Itamio Modern Port 1.0.1 (fabric 26.4) |
| 26.4-forge | 10794289 | Memory Leak Fix — Itamio Modern Port 1.0.1 (forge 26.4) |
| 26.4-neoforge | 10794290 | Memory Leak Fix — Itamio Modern Port 1.0.1 (neoforge 26.4) |

Results with sha256/sizes/metadata: `../cf-memoryleakfix-upload-1.0.1-results.json`.
Not done (needs user confirmation): description rewrite above, archiving the
old active 1.0.0 files.
