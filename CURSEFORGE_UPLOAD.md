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

## Description update (applied 2027-01-01, numbers-only revision)

CurseForge project description was rewritten via the authors console `_api`
(`GET` / `_api/projects/description/1793144` returns capital `Description`;
`PUT /_api/projects/description/1793144` with JSON `{description, descriptionType: 1}`
and HTML). The old description falsely claimed TextureUtil (MC-226729), said
"18 variants", claimed fixes shipped only on 1.20.1 and was "loadable and log
their status" on other variants, and asserted untested Sodium/Embeddium
compatibility. New description covers:

- two fixes: biome temperature cache (1.20.1–26.4) and crosshair target
  pinning (all 19 variants), with the TextureUtil/TagKey/entity-memory claims
  explicitly listed as not claimed (vanilla fixes them / old targets dead);
- `Before / after` section with only measured number bullets: 1.20.1-forge
  caches 64→1 and clears 0→1240 (12 stale dropped); 26.3-forge 67→1 and 0→239
  (10 stale dropped); 26.4 68 biomes / 1 cache and clears 304 Forge / 269
  Fabric / 277 NeoForge; 1.8.9-forge 55 clears;
- all 9 MC versions / 19 variants, silent client+server note, GitHub source
  link, and use-the-1.0.1-files note.

**User style rule (2027-01-01):** the public project description and its
graphics should show only before/after numbers. Do NOT include verification
procedure prose (no "title screen reached", "singleplayer world created &
joined", "clean exit", "headless client", negative-control or launcher-leg
counts). The `What it fixes` and `Before / after` PNGs were regenerated
without those lines too.

Images were uploaded with `POST /_api/projects/1793144/upload-image`
(multipart field `file`), which returns the hosted `media.forgecdn.net` URL:

- banner: https://media.forgecdn.net/attachments/description/1793144/description_3eac67da-5804-4f2d-a878-4c4b6703f34f.png
- fixes graphic (no "verified in-game" row): https://media.forgecdn.net/attachments/description/1793144/description_1cf6218a-9053-491b-b819-9a8dbddcb945.png
- before/after stats diagram (numbers only): https://media.forgecdn.net/attachments/description/1793144/description_7572903f-fa62-42ca-be24-2fcd501d9c34.png

No FPS numbers were invented or claimed: the measured values are biome cache
instances and crosshair clears/stale targets.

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
Description rewrite was applied 2027-01-01 (see above). Not done (needs user
confirmation): archiving the old active 1.0.0 files.
