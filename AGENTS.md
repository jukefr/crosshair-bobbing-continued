# AGENTS.md

Instructions for future agents working on this repository.

## Project overview

Crosshair Bobbing Continued (`crosshair-bobbing-continued`) is a **client-side only** mod for
**Fabric and NeoForge** that makes the crosshair follow Minecraft's view bobbing and adds optional
action animations.

- Display name: Crosshair Bobbing Continued
- Fabric mod id: `crosshair-bobbing-continued`
- NeoForge mod id: `crosshair_bobbing_continued` (NeoForge ids cannot contain `-`)
- Main package: `fr.juke.crosshairbobbing`
- Entrypoint class: `fr.juke.crosshairbobbing.CrosshairBobbingContinued`
- Config file: `config/crosshair-bobbing-continued.json` (same file on both loaders)
- GitHub: https://github.com/jukefr/crosshair-bobbing-continued
- Modrinth: https://modrinth.com/mod/crosshair-bobbing-continued (project id `YLreMsL2`)
- License: **GPL-3.0-only**

The mod is a continuation of **Crosshair Bobbing** by Krash220
(https://modrinth.com/mod/xbob, source https://github.com/Krash220/CrosshairBobbingMod). The
original is GPL-3.0-only, so this repository **must stay GPL-3.0-only and must publish its source**.
Keep the attribution in `README.md` and the Modrinth description.

Do not reuse the original project's name, icon, or jar as-is. This is a continuation under the
original license, with a new icon and a rebuilt, version-specific implementation.

## How this repository is built

This repository uses the workspace's Gradle matrix, copied in shape from the workspace's
`templates/minecraft-mod` starter. **One Gradle invocation builds one installable JAR
per row**, and a row is one exact Minecraft release on one loader. There is no branch per version
any more: every row lives in `gradle/targets.properties` and shares the same source tree.

The old branches (`1.21.1`, `1.21.11`, `26.1.2`, `main`, `neoforge-1.21.1`, `neoforge-1.21.11`,
`neoforge-26.1.2`, `neoforge-26.3`) stay in git history as the record of how each port was
tested, together with their release tags. Do not resurrect them, do not backport to them, and do not
add a branch for a new Minecraft version. A new version is a new row.

## The most important rule

**Do not change the config keys without a migration.** Users edit the JSON by hand and the README
documents every key.

Current config is version 1:

```json
{
  "configVersion": 1,
  "enabled": true,
  "followBobbing": true,
  "sneakAnimation": true,
  "itemSwitchAnimation": true,
  "swingAnimation": true,
  "attackAnimation": true,
  "eatingAnimation": true,
  "crossbowAnimation": true,
  "bowAimAnimation": true,
  "tridentSpinAnimation": true
}
```

If a schema change is ever needed, bump `configVersion`, keep old keys readable, and migrate in
`Config.sanitize()`.

Second rule: **the crosshair only moves when Minecraft itself bobs.** If the player disables View
Bobbing, `followBobbing` must be a no-op so the crosshair stays centred. Do not apply the bob
transform unconditionally.

Third rule: **keep the two loaders' behaviour identical.** Shared classes must not import Fabric or
NeoForge APIs. Loader differences live in the entrypoint and in `fr.juke.crosshairbobbing.util.Paths`.

## Invariants of the build

1. **One row, one installable JAR.** Every row in `gradle/targets.properties` builds exactly one
   non-sources JAR, and a row passes only after a real client has logged
   `Crosshair Bobbing Continued loaded (enabled=...)` with no mixin-apply and no crash marker. Do
   not add a row to make the support table look better.
2. **Mod ids are permanent.** Fabric `crosshair-bobbing-continued`, NeoForge
   `crosshair_bobbing_continued`, artifact prefix `crosshair-bobbing-continued`, package
   `fr.juke.crosshairbobbing`, config file `crosshair-bobbing-continued.json`, mixin config
   `crosshair-bobbing-continued.mixins.json`, icon `assets/crosshair-bobbing-continued/icon.png`.
   Changing an id orphans configs and Modrinth versions.
3. **Gradle runs on JDK 25.** Loom 1.19.4 requires JDK 25 even for rows that compile to Java 21. The
   wrapper is Gradle 9.8.2. A row's `java` field controls its toolchain and `options.release`, not
   the JVM that runs Gradle.
4. **Fabric 1.21.x is remapped, 26.x is not.** 1.21.x rows use `net.fabricmc.fabric-loom-remap`,
   `loom.officialMojangMappings()`, `modImplementation` and a remapped JAR. 26.x rows use
   `net.fabricmc.fabric-loom`, no `mappings` line, plain `implementation` and an unobfuscated JAR.
   Do not mix the two.
5. **NeoForge metadata has two eras.** 1.21.x rows keep `modLoader="javafml"` and
   `loaderVersion="[1,)"` plus `logoFile=`. 26.x rows omit the loader header and use `iconFile=`
   (`logoFile` is deprecated there and warns on load). Both carry the mod's own `[[mixins]]` entry,
   `displayTest="IGNORE_ALL_VERSION"` and `side="CLIENT"` dependencies. The file is always
   `META-INF/neoforge.mods.toml`.
6. **The mod is client-only and the matrix says so.** Every row is `environment=client`, which
   expands into `"environment": "client"` in `fabric.mod.json` and `side="CLIENT"` in
   `neoforge.mods.toml`. A dedicated server must refuse to load it: the mixins target client HUD
   classes and the NeoForge `@Mod` is `dist = Dist.CLIENT`. Do not add a `main` entrypoint, a
   server source set or `side="SERVER"` metadata.
7. **Builds stay local.** No GitHub Actions, no Dependabot, no hosted CI, ever. Never push, tag or
   publish without the boss agreeing in the moment.

## Rows

`gradle/targets.properties` is the matrix. Each row has `loader`, `minecraft`, `java`,
`mixinLevel`, `mixins`, `compat`, `environment`, the loader pins, and `minecraftRange` (the
compatibility string written into the JAR's metadata).

| Row | Loader | Minecraft | Java | Mixin level | Loader pin | Jar |
|---|---|---|---|---|---|---|
| `fabric-1_21_1` | Fabric | 1.21.1 | 21 | `JAVA_21` | loader 0.20.1, API 0.116.18+1.21.1 | `crosshair-bobbing-continued-fabric-1.1.0+mc1.21.1.jar` |
| `fabric-1_21_11` | Fabric | 1.21.11 | 21 | `JAVA_21` | loader 0.20.1, API 0.141.6+1.21.11 | `crosshair-bobbing-continued-fabric-1.1.0+mc1.21.11.jar` |
| `fabric-26_1_2` | Fabric | 26.1.2 | 25 | `JAVA_25` | loader 0.20.1, API 0.155.3+26.1.2 | `crosshair-bobbing-continued-fabric-1.1.0+mc26.1.2.jar` |
| `fabric-26_3` | Fabric | 26.3 | 25 | `JAVA_25` | loader 0.20.1, API 0.166.2+26.3 | `crosshair-bobbing-continued-fabric-1.1.0+mc26.3.jar` |
| `neoforge-1_21_1` | NeoForge | 1.21.1 | 21 | `JAVA_21` | NeoForge 21.1.268 | `crosshair-bobbing-continued-neoforge-1.1.0+mc1.21.1.jar` |
| `neoforge-1_21_11` | NeoForge | 1.21.11 | 21 | `JAVA_21` | NeoForge 21.11.48 | `crosshair-bobbing-continued-neoforge-1.1.0+mc1.21.11.jar` |
| `neoforge-26_1_2` | NeoForge | 26.1.2 | 25 | `JAVA_25` | NeoForge 26.1.2.130 | `crosshair-bobbing-continued-neoforge-1.1.0+mc26.1.2.jar` |
| `neoforge-26_3` | NeoForge | 26.3 | 25 | `JAVA_25` | NeoForge 26.3.0.118 | `crosshair-bobbing-continued-neoforge-1.1.0+mc26.3.jar` |

The jar names in a build directory carry the project version, so `1.0.1` produces
`...-1.0.1+mc26.3.jar`. Every row was a branch before this matrix existed, so no row here is a
guess: each one has a source of truth in git history.

The `26.1` and `26.2` releases are covered by the compatibility range of an existing row, not by
their own row. `fabric-26_1_2` declares `>=26.1 <26.1.3` and `neoforge-26_1_2` declares
`[26.1,26.2)`; `fabric-26_3` declares `>=26.2 <26.4` and `neoforge-26_3` declares `[26.2,26.4)`.
NeoForge publishes 26.1.2, not 26.1 or 26.1.1, so the 26.1 row is built against 26.1.2.

## Repository layout

```text
build.gradle                           aggregate build; parses the matrix, wires clean/build
settings.gradle                        includes :fabric:<row> and :neoforge:<row>
gradle/targets.properties              the matrix, one row per exact release and loader
gradle.properties                      identity, version, group, description
fabric/build.gradle                    configures one child project per Fabric row
common/src/main/java/fr/juke/          the animation maths, config, keybind loop, two mixins
common/src/compat/<era>/java/fr/juke/  one API-era shim: Compat, the GUI mixin, the FOV invoker
common/src/main/resources/             mixin config template, assets/crosshair-bobbing-continued/
fabric/src/main/java/fr/juke/          util/Paths, the only Fabric-only code every row compiles
fabric/src/main/resources/             fabric.mod.json template
fabric/src/entrypoint/1_21_1/java/...  the Fabric entrypoint for the 1.21.1 row
fabric/src/entrypoint/1_21_11/java/... the Fabric entrypoint for the 1.21.11 row
fabric/src/entrypoint/26_x/java/...    the Fabric entrypoint for the 26.1.2 and 26.3 rows
fabric/targets/<row>/                  child project directory, contains .gitkeep
neoforge/build.gradle                  configures one child project per NeoForge row
neoforge/src/main/java/fr/juke/        util/Paths, the only NeoForge-only code every row compiles
neoforge/src/main/resources/META-INF/  neoforge.mods.toml template
neoforge/src/entrypoint/1_21_1/java/...      the NeoForge entrypoint for the 1.21.1 row
neoforge/src/entrypoint/1_21_11_plus/java/... the NeoForge entrypoint for 1.21.11 and both 26.x rows
neoforge/targets/<row>/                child project directory, contains .gitkeep
scripts/smoke-all.py                   launches the client for every row
resources/icon.png                     repo and Modrinth icon (not in the JAR)
ICON.md                                the shared icon family
LICENSE                                GPL-3.0-only, packed into every JAR
```

The child project directories are separate because Loom and ModDevGradle hold one Minecraft
dependency per project. Every child project's source set is the sum of up to five directories:

1. `common/src/main` — code identical on both loaders.
2. `<loader>/src/main` — loader-only code that every row of that loader compiles (today only
   `util/Paths.java`).
3. `<loader>/src/entrypoint/<variant>` — the loader entrypoint, one variant per keybind API, named
   by the row's `sources` field (`sources=fabric/src/entrypoint/26_x`).
4. `common/src/compat/<era>` — the API-era shim, chosen by the row's `compat` field.
5. `<loader>/src/targets/<row>` — a true overlay for exactly one row; nothing needs one today.

Anything identical in both loaders belongs in `common/`; a second copy of a shared file is a bug in
the layout, not a per-loader difference. The `26_x` Fabric entrypoint serves two rows and the
`1_21_11_plus` NeoForge entrypoint serves three, which is why they are not per-row copies.

These directories are **not** an override chain: javac sees one flat list of source files, so a row
must never get the same fully qualified class from two of them
(`error: duplicate class`, which is exactly what happens if an entrypoint is put in `<loader>/src/main`
and a per-row directory at the same time). A variant directory is therefore selected, never shadowed.

## Where each difference lives

The code is shared except for a handful of small files. If a change forces a fork of anything else,
move the difference behind `Compat` instead.

| Difference | File |
|---|---|
| Loader entrypoint (`ClientModInitializer` vs `@Mod`) | `fabric/src/entrypoint/<variant>/java/fr/juke/crosshairbobbing/CrosshairBobbingContinued.java`, `neoforge/src/entrypoint/<variant>/java/fr/juke/crosshairbobbing/CrosshairBobbingContinued.java` |
| Keybind API by era | Fabric `1_21_1` (`KeyBindingHelper` + string category), `1_21_11` (`KeyBindingHelper` + `KeyMapping.Category`), `26_x` (`KeyMappingHelper`); NeoForge `1_21_1` (string category, no `registerCategory`), `1_21_11_plus` (`KeyMapping.Category` + `registerCategory`) |
| Which entrypoint a row compiles | `sources` field in `gradle/targets.properties` |
| Config directory lookup | `fabric/src/main/java/fr/juke/crosshairbobbing/util/Paths.java` (`FabricLoader#getConfigDir`), `neoforge/src/main/java/fr/juke/crosshairbobbing/util/Paths.java` (`FMLPaths.CONFIGDIR`) |
| Player-state API shim | `common/src/compat/<era>/java/fr/juke/crosshairbobbing/Compat.java` |
| Crosshair draw mixin | `common/src/compat/<era>/java/fr/juke/crosshairbobbing/mixin/{GuiMixin,HudMixin}.java` |
| FOV invoker (1.21.x only) | `common/src/compat/1_21_1/.../GameRendererAccessor.java` (returns `double`), `common/src/compat/1_21_11/.../GameRendererAccessor.java` (returns `float`) |
| Loader metadata | `fabric/src/main/resources/fabric.mod.json`, `neoforge/src/main/resources/META-INF/neoforge.mods.toml` (templates with `expand`) |
| Mixin level and mixin list | `crosshair-bobbing-continued.mixins.json`, expanded per row from `mixinLevel` and `mixins` |
| Minecraft/loader pins and compatibility range | `gradle/targets.properties` |

### Compatibility eras

An era is the Minecraft API generation a row compiles against. Eras are named after the oldest
release in them, and a row picks one with the `compat` field.

| Era | Rows | Why the era exists |
|---|---|---|
| `1_21_1` | `fabric-1_21_1`, `neoforge-1_21_1` | Oldest shape: `oBob`/`bob` fields, `walkDist`, `UseAnim` enum (no `TRIDENT`), `inventory.selected`/`getSelected()`, `GameRenderer#getFov` via invoker returning `double`, `Gui#renderCrosshair` with a `PoseStack`, string key category, `displayClientMessage` |
| `1_21_11` | `fabric-1_21_11`, `neoforge-1_21_11` | `avatarState()` bob and walk distance, `ItemUseAnimation` (`SPEAR` and `TRIDENT`), modern selected-item/slot getters, FOV invoker returning `float`, `Gui#renderCrosshair` with a `Matrix3x2fStack`, `KeyMapping.Category`, `displayClientMessage` |
| `26_1_2` | `fabric-26_1_2`, `neoforge-26_1_2` | 26.x renames `ResourceLocation` to `Identifier`, makes the FOV public on the main camera, and moves the crosshair draw into `Gui#extractCrosshair` with a `GuiGraphicsExtractor`; `getAttackAnim` and `displayClientMessage` are still current |
| `26_3` | `fabric-26_3`, `neoforge-26_3` | `Hud#extractCrosshair` replaces `Gui#extractCrosshair`, `getSwingAnimation` replaces `getAttackAnim`, `mainCamera()` replaces `getMainCamera()`, `sendOverlayMessage` replaces `displayClientMessage`, GLFW is replaced by SDL (`InputConstants.KEY_B`) |

Four eras for eight rows instead of two (one per loader) is the point of the split: the Java level
changes at 1.21.11 → 26.1.2 and the keybind API changes at 1.21.1 → 1.21.11, so the era boundaries
follow the code that actually forked. Adding a Minecraft version that changes one of these calls
means adding an era, not editing shared code.

The `mixinLevel` field is per row and is **not** derivable from the era: `1_21_11` compiles to Java
21 and `26_1_2` to Java 25. Mixin refuses class files newer than its compatibility level, so a
wrong value is a load-time failure, not a warning. Never lower it without testing.

### Platform/version differences

- **1.21.11 and 26.x** have `avatarState().getInterpolatedBob(pt)` and
  `getBackwardsInterpolatedWalkDistance(pt)`. 1.21.1 has `oBob`/`bob` and `walkDist`/`walkDistO`.
- **1.21.11 and 26.x** use `ItemUseAnimation`; 1.21.1 uses `UseAnim`, which has no `TRIDENT`
  constant, so a trident is a `SPEAR` there.
- **26.3** renamed the swing progress getter and the camera getter, and replaced the action bar
  send. All three go through `Compat`.
- **1.21.1** has no `KeyMapping.Category`, no `KeyMappingHelper` and no
  `RegisterKeyMappingsEvent#registerCategory`.
- Fabric uses `ClientTickEvents.END_CLIENT_TICK`; NeoForge uses `NeoForge.EVENT_BUS` with
  `ClientTickEvent.Post`.
- NeoForge mod id is `crosshair_bobbing_continued`; the config file name, resource namespace and
  mixin package keep the hyphen.

## How the effect works

1. `CrosshairAnimation.compute(partialTick, width, height)` builds the same transform Minecraft
   uses in `GameRenderer#bobView`, applies the optional action animations, and returns a
   screen-space `Transform` (offset, angle, scale). It is free of rendering types and identical on
   every row.
2. The era's GUI mixin wraps only the crosshair draw call:
   - `1_21_1`: `Gui#renderCrosshair` with a `PoseStack`.
   - `1_21_11`: `Gui#renderCrosshair` with a `Matrix3x2fStack`.
   - `26_1_2`: `Gui#extractCrosshair` with a `GuiGraphicsExtractor` and a `Matrix3x2fStack`.
   - `26_3`: `Hud#extractCrosshair`, same signature shape.
3. `GameModeMixin` triggers the hit animation from `MultiPlayerGameMode#attack` and
   `#destroyBlock`.
4. `LivingEntityAccessor` exposes `autoSpinAttackTicks` for the riptide animation.
5. `GameRendererAccessor` exposes `getFov` on 1.21.x. On 26.x the public camera `getFov()` is used
   instead, so 26.x rows do not list that mixin.

The depth used for the projection is the distance to `Minecraft#hitResult`; if nothing is hit, the
mod uses the same 1000-block fallback as the original. The GUI mixin pushes and pops around the
single crosshair call and uses an `ACTIVE` thread-local to keep the pair balanced.

`Toggle` owns the B key: flip `enabled`, save, and report the new state in the action bar through
`Compat.showOverlay`. The entrypoint only builds the `KeyMapping` and hands it over, because the
keybind API is the part that changed.

## Building

```bash
JAVA_HOME=/usr/lib/jvm/java-25-openjdk \
PATH=/usr/lib/jvm/java-25-openjdk/bin:$PATH \
./gradlew clean build
```

`./gradlew build` builds all eight rows and is the gate. One row:

```bash
./gradlew :fabric:fabric-26_3:build
./gradlew :neoforge:neoforge-1_21_1:build
```

The installable JAR is the plain JAR in `<loader>/targets/<row>/build/libs`. The `-sources.jar` is
not installable. Fabric rows build a sources JAR; NeoForge rows do not.

`--offline` works once the dependencies for every row are cached. The first build of a NeoForge
version decompiles and patches Minecraft, which is slow; later builds reuse the NeoFormRuntime
cache.

## Toolchains

| Row range | Gradle JVM | Loom / plugin | Java target | Mixin level |
|---|---|---|---|---|
| Fabric 1.21.x | 25 | Loom 1.19.4 remap, Mojang mappings | 21 | `JAVA_21` |
| Fabric 26.x | 25 | Loom 1.19.4, no mappings | 25 | `JAVA_25` |
| NeoForge 1.21.x | 25 | ModDevGradle 2.0.148 | 21 | `JAVA_21` |
| NeoForge 26.x | 25 | ModDevGradle 2.0.148 | 25 | `JAVA_25` |

JDK 21 and JDK 25 are installed under `/usr/lib/jvm/`. Gradle itself always runs on 25; the
toolchain resolves 21 for the rows that compile to it. A class file compiled for 25 cannot load in
a Java 21 game, so the `java` field and `mixinLevel` of a row must match the game that row targets.

## Testing

`scripts/smoke-all.py` starts a real client for every row, because that is the only way to see this
mod work: it has no server half.

```bash
python3 scripts/smoke-all.py \
  --work-dir /home/user/.cache/mod-smoke/crosshair-bobbing \
  --client-timeout 900
```

`python3 scripts/smoke-all.py fabric-26_3 neoforge-1_21_1` tests named rows only.

What a pass means, exactly:

- The row's client log contains `Crosshair Bobbing Continued loaded (enabled=...)`, the line the
  entrypoint logs after loading the config.
- No `Mixin apply failed`, `InvalidInjectionException`, `InjectionError`, `Failed to load mod`,
  `A crash report`, `Crash report saved`, `Fatal error` or `Unable to launch` line appears.
- Nothing else. A client has no clean-exit signal we can drive from outside, so the script sends
  SIGTERM to the Gradle process group once the readiness line has settled and reports whatever exit
  code that produced — on this machine a killed client exits non-zero on purpose. **Read the
  `PASS`/`FAIL` and the log, not the exit code.**

After the readiness line the script keeps reading for `--client-settle` seconds (25 by default).
That matters: the mod logs during client init, before the HUD classes its mixins target are loaded,
so stopping on the first matching line could miss a mixin failure. The settle window is why "no
mixin marker" is a real claim and not just a claim about the first second.

The script launches the client through Gradle under `xvfb-run -a`, so no game window ever appears
on the desktop. Never point a client run at the live display: this machine has an active Wayland
session. A row that has never been launched is an untested row.

The first client run per Minecraft version downloads assets and takes several minutes; 900 s is the
documented timeout. Work directories go under `~/.cache`, never `/tmp` (a 15 GB tmpfs here).

A run that dies with `DirectoryLock$LockException ... session.lock: already locked` is a stale lock
from an interrupted run: delete that row's `run/world/session.lock` (or the whole run directory) and
retry. Do not "fix" the code for it.

Manual equivalent, per row, with the row's era JDK:

```bash
# Fabric 1.21.x and 26.x, NeoForge 26.x: JDK 25 runs Gradle.
JAVA_HOME=/usr/lib/jvm/java-25-openjdk \
PATH=/usr/lib/jvm/java-25-openjdk/bin:$PATH \
xvfb-run -a ./gradlew :fabric:fabric-26_3:runClient --no-daemon

# NeoForge 1.21.x: JDK 21 runs Gradle.
JAVA_HOME=/usr/lib/jvm/java-21-openjdk \
PATH=/usr/lib/jvm/java-21-openjdk/bin:$PATH \
xvfb-run -a ./gradlew :neoforge:neoforge-1_21_1:runClient --no-daemon
```

Check `<loader>/targets/<row>/run/logs/latest.log` for the readiness line and for mixin errors.
`com.mojang.text2speech` and Realms warnings about `libflite.so` are harmless in a headless client
and are not caused by this mod.

Manual visual checks (do these before a release when changing the maths):

- Walk forward and confirm the crosshair moves with the camera bob, not against it.
- Press **B** and confirm the crosshair returns to the centre immediately.
- Disable View Bobbing in Options → Video Settings and confirm the crosshair stays centred.
- Crouch, hit a mob, break a block, switch hotbar slots, eat, draw a bow, charge a crossbow, and
  use a riptide trident.

This is weaker than a server test in two ways, and the docs say so rather than pretending: the pass
condition is "saw the log line, saw no failure marker", not "the game ran for an hour", and a
rendering regression that draws the crosshair in the wrong place still passes. Only the manual
checks above catch that.

## Git workflow

1. Make the change on a branch off `main`.
2. Build every row: `./gradlew clean build`.
3. Smoke-test the rows the change touches.
4. Bump `mod_version` in `gradle.properties` when releasing.
5. Hand the diff and the test output to the boss. Nothing is pushed, tagged or published without an
   explicit instruction in the moment.

## Release

A release is one version, one commit, one tag:

```bash
JAVA_HOME=/usr/lib/jvm/java-25-openjdk ./gradlew clean build      # eight jars
python3 scripts/smoke-all.py --work-dir ~/.cache/mod-smoke/rel    # eight rows green
gh release create <version> --target main --title <version> \
    --notes-file <notes> */targets/*/build/libs/*.jar             # skip *-sources.jar
```

One GitHub release per version carries all eight jars. On Modrinth the same eight jars become
eight versions, because a Modrinth version is one file for one loader on one game version — the
matrix does not reduce that count, it just makes them all come from one commit. List the **exact**
game versions that `scripts/smoke-all.py` actually launched, never the range the jar declares: a
jar that claims `>=26.2 <26.4` was only proven on 26.3. Fabric versions declare
`fabric-api` (`P7dR8mSH`) as a required dependency; NeoForge versions need none.

Versions already published stay listed. Archive a version only when it is genuinely broken, never
because a newer one exists — someone on an older Minecraft still needs the jar that matches it.

Everything outward — `git push`, `gh release`, a Modrinth upload — needs the boss's go-ahead in
the moment. Builds, tests and commits are local and free.

## Modrinth

- Project id: `YLreMsL2`
- Slug: `crosshair-bobbing-continued` (do not change)
- Title: `Crosshair Bobbing Continued`
- Environment: `client_only`
- Loaders: `fabric` and `neoforge` (one version per loader and range)
- License: GPL-3.0-only
- Project body mirrors `README.md`
- Token handling: `.env` at the repo root, `chmod 600`, gitignored, never printed or committed.
  Load it with `set -a; . ./.env; set +a`.

Publishing follows the same `POST /v2/version` multipart flow documented in
the death-messages mod's `AGENTS.md`. List every supported game version in
`game_versions`. `version_number` must be unique per project, for example `1.1.0+mc26.3` and
`1.1.0+mc26.3-neoforge`.

## Icons and Modrinth art

All project icons follow the shared family documented in [ICON.md](ICON.md):

- 512 × 512 PNG rendered from `resources/icon.svg`; rounded 96 px corners, dark tinted gradient,
  one bold white glyph, one accent colour, soft glow, no text.
- This project's accent is **amber `#FFC857`** on a `#3D2E1C` → `#17110A` background. Do not
  change it without updating ICON.md and the other projects' palettes.
- Keep `resources/icon.png` and
  `common/src/main/resources/assets/crosshair-bobbing-continued/icon.png` identical. The SVG is the
  source of truth.
- Upload with `PATCH /v2/project/YLreMsL2/icon?ext=png`; success is `204 No Content`.

## Common pitfalls

- **Do not apply the transform when `options.bobView()` is off.** The crosshair must stay centred.
- **Push/pop pairing.** The GUI mixin sets an `ACTIVE` thread-local and only pops when it pushed.
  Keep the HEAD/RETURN pair in sync; an unbalanced matrix corrupts every later GUI draw.
- **26.x HUD is extracted, not rendered.** The method writes into `GuiGraphicsExtractor`; do not
  look for `GuiGraphics` drawing calls there.
- **1.21.11 already uses `Matrix3x2fStack`**, not `PoseStack`. Do not copy the 1.21.1 mixin as-is.
- **26.3 uses SDL, not GLFW.** Use `InputConstants.KEY_*`.
- **NeoForge mod id is `crosshair_bobbing_continued`**, not the hyphenated Fabric id. The config
  file, resource namespace and mixin package keep hyphens.
- **NeoForge `logoFile` is deprecated on 26.x.** Use `iconFile` there.
- **The mixin list is per row.** A class named in the config but missing from the classpath is a
  fatal mixin error; a mixin present but not listed silently never applies.
- **A listed mixin must be reachable from the row's sources.** The era directory is what supplies
  `GuiMixin`/`HudMixin`; do not move them to `common/src/main`.
- **Same FQN twice is a compile error.** Never put an entrypoint in both `<loader>/src/main` and an
  entrypoint variant directory; a variant is selected by the row's `sources` field, not shadowed.
- **GPL.** Never relicense this repository or copy code from an incompatible mod into it.
- **`.env` and `run/` are gitignored.** Keep them out of commits.
