# Crosshair Bobbing Continued

**Make the Minecraft crosshair follow view bobbing — with reaction animations for sneaking, attacks, item switches, eating, bows and crossbows. Client-side only, for Fabric and NeoForge.**

[![Modrinth](https://img.shields.io/modrinth/dt/crosshair-bobbing-continued?style=flat-square&logo=modrinth&label=Modrinth)](https://modrinth.com/mod/crosshair-bobbing-continued)
[![GitHub release](https://img.shields.io/github/v/release/jukefr/crosshair-bobbing-continued?style=flat-square&logo=github)](https://github.com/jukefr/crosshair-bobbing-continued/releases)
[![License](https://img.shields.io/badge/license-GPL--3.0--only-blue?style=flat-square)](https://github.com/jukefr/crosshair-bobbing-continued/blob/main/LICENSE)
[![Ko-fi](https://img.shields.io/badge/Ko--fi-Support-FF5E5B?style=flat-square&logo=ko-fi&logoColor=white)](https://ko-fi.com/cmoswipe)

Crosshair Bobbing Continued is a maintained continuation of **Crosshair Bobbing** by Krash220.
Vanilla Minecraft keeps the crosshair pinned to the centre of the screen while the camera bobs,
so the crosshair no longer points where the camera is looking. This mod moves the crosshair with
the camera, and adds small animations so it reacts to what you are doing.

It is a **client-side** mod. You do not need it on the server, and it does not change gameplay.

## Features

- **Crosshair follows view bobbing** — the crosshair tracks the camera's walking bob instead of
  staying fixed at the centre of the screen.
- **Respects your video settings** — if View Bobbing is disabled in Minecraft's video settings,
  the crosshair stays centred automatically.
- **Sneaking animation** — the crosshair tilts while you crouch.
- **Attack animation** — the crosshair kicks on a hit and on a broken block.
- **Swing pulse** — a subtle pulse while your hand swings.
- **Item switch slide** — a short slide when you change hotbar slots or held items.
- **Eating and drinking** — the crosshair spins and settles while you eat.
- **Bow and trident aiming** — the crosshair narrows as you draw a bow or charge a trident.
- **Crossbow charging** — the crosshair spins while a crossbow winds up.
- **Trident spin attack** — the crosshair follows the riptide spin.
- **Toggle keybind** — press **B** in game to turn the effect on or off.
- **Every animation can be disabled** — edit one JSON file; no restart required.

## Installation

1. Install **Fabric Loader** or **NeoForge** for your Minecraft version.
2. On Fabric, also install [Fabric API](https://modrinth.com/mod/fabric-api). NeoForge needs no extra API mod.
3. Download the jar for your loader and Minecraft version from
   [Modrinth](https://modrinth.com/mod/crosshair-bobbing-continued) or
   [GitHub Releases](https://github.com/jukefr/crosshair-bobbing-continued/releases).
4. Put the jar in your `mods/` folder and start the game.

> This is a client-side mod. Servers do not need it, and it works on any server.

## Supported versions

Every supported combination is a separate build. Pick the jar that matches your loader and
Minecraft version exactly:

| Loader | Minecraft | Jar |
|---|---|---|
| Fabric | 1.21.1 | `crosshair-bobbing-continued-fabric-<version>+mc1.21.1.jar` |
| Fabric | 1.21.11 | `crosshair-bobbing-continued-fabric-<version>+mc1.21.11.jar` |
| Fabric | 26.1 – 26.1.2 | `crosshair-bobbing-continued-fabric-<version>+mc26.1.2.jar` |
| Fabric | 26.2 – 26.3 | `crosshair-bobbing-continued-fabric-<version>+mc26.3.jar` |
| Fabric | 26.4 | `crosshair-bobbing-continued-fabric-<version>+mc26.4.jar` |
| NeoForge | 1.21.1 | `crosshair-bobbing-continued-neoforge-<version>+mc1.21.1.jar` |
| NeoForge | 1.21.11 | `crosshair-bobbing-continued-neoforge-<version>+mc1.21.11.jar` |
| NeoForge | 26.1 – 26.1.2 | `crosshair-bobbing-continued-neoforge-<version>+mc26.1.2.jar` |
| NeoForge | 26.2 – 26.3 | `crosshair-bobbing-continued-neoforge-<version>+mc26.3.jar` |
| NeoForge | 26.4 | `crosshair-bobbing-continued-neoforge-<version>+mc26.4.jar` |

NeoForge publishes 26.1.2, not 26.1 or 26.1.1, so the NeoForge 26.1 jar is built against 26.1.2
and covers 26.1 and 26.1.1 as well. The 26.2–26.3 jar covers both 26.2 and 26.3. Each jar states
the Minecraft versions it accepts in its own metadata; the game refuses one that does not match.

These versions cover the large majority of active Fabric and NeoForge players. Older versions are
not included.

## Configuration

The config is created at `config/crosshair-bobbing-continued.json` the first time the game starts:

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

| Key | Default | What it does |
|---|---|---|
| `enabled` | `true` | Master switch for the whole mod. |
| `followBobbing` | `true` | Crosshair follows the walking camera bob. |
| `sneakAnimation` | `true` | Tilt while crouching. |
| `itemSwitchAnimation` | `true` | Slide when the held item changes. |
| `swingAnimation` | `true` | Pulse while the hand swings. |
| `attackAnimation` | `true` | Kick when hitting an entity or breaking a block. |
| `eatingAnimation` | `true` | Spin while eating or drinking. |
| `crossbowAnimation` | `true` | Spin while charging a crossbow. |
| `bowAimAnimation` | `true` | Narrow while drawing a bow or trident. |
| `tridentSpinAnimation` | `true` | Follow the riptide spin attack. |

Edit the file and restart the game to apply changes. The **B** key toggles `enabled` immediately
and saves the file for you.

## Building from source

The repository builds every version from one source tree. Each supported loader and Minecraft
release is a **row** in `gradle/targets.properties`, and one Gradle run produces one installable
jar per row:

```bash
# every row, which is what a release does
./gradlew clean build

# a single row
./gradlew :fabric:fabric-26_4:build
./gradlew :neoforge:neoforge-1_21_1:build
```

Gradle must run on JDK 25 (Loom 1.19.7 requires it); each row's own toolchain then compiles to the
Java release its game uses — 21 on the 1.21.x rows, 25 on the 26.x rows. The jars land in
`<loader>/targets/<row>/build/libs/`; the `-sources.jar` next to them is the source archive, not an
installable mod.

The code is layered so that only the pieces that really differ are duplicated:

- `common/src/main` — the animation maths, the config, the mixin pair both loaders share.
- `common/src/compat/<era>` — one small shim per Minecraft API generation (1.21.1, 1.21.11,
  26.1.2, 26.3, 26.4), holding the HUD mixin and the calls that changed between those releases.
- `<loader>/src/main` — the loader-specific config directory lookup.
- `<loader>/src/entrypoint/<variant>` — the loader entrypoint, one variant per keybind API.

Every row is a client, so the mod is only ever tested by launching a client:

```bash
python3 scripts/smoke-all.py --work-dir ~/.cache/mod-smoke/crosshair-bobbing --client-timeout 900
```

The script starts each row's client under `xvfb-run`, waits for the mod's load line, keeps reading
the log for a moment afterwards, and fails on a mixin error or a crash. A client has no clean exit
we can trigger from outside, so the exit code is whatever the terminated run produced: read the
`PASS`/`FAIL` line, not the code.

### Status of the old branches

This repository used to carry one branch per Minecraft version (`1.21.1`, `1.21.11`, `26.1.2`,
`main`, plus a `neoforge-*` branch for each). Those branches and their release tags are still in
git as the record of how each port was tested, but they are history: the source of truth is the
single tree on `main` and the matrix in `gradle/targets.properties`.

## Why a Continued version?

The original Crosshair Bobbing was last published for Minecraft 1.20.2 and has millions of
downloads. This project keeps the same behaviour and ideas, adds configuration, and ports the
effect to current Minecraft versions. It is not a drop-in jar replacement: the code was rebuilt
against modern Minecraft and does not use the original project's custom loader.

## Links

- [Modrinth](https://modrinth.com/mod/crosshair-bobbing-continued)
- [GitHub Releases](https://github.com/jukefr/crosshair-bobbing-continued/releases)
- [Source code](https://github.com/jukefr/crosshair-bobbing-continued)
- [Issues](https://github.com/jukefr/crosshair-bobbing-continued/issues)
- [Support on Ko-fi](https://ko-fi.com/cmoswipe)

## Credits and license

- Original mod: [Crosshair Bobbing](https://modrinth.com/mod/xbob) by **Krash220**
  ([source](https://github.com/Krash220/CrosshairBobbingMod)).
- Continued port and maintenance: **jukefr**.

Because the original is licensed under **GPL-3.0-only**, this project is also licensed under
**GPL-3.0-only**. The full license is in
[LICENSE](https://github.com/jukefr/crosshair-bobbing-continued/blob/main/LICENSE), and the source
is published in this repository. If you redistribute a modified build, you must keep the same
license and publish the source.
