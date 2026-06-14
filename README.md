# House Mod

A small **Fabric** mod for Minecraft that lets you build a complete, furnished
house instantly with a single command. Pick a style — **wood**, **stone**,
**brick**, or **sandstone** — choose a size, and the house appears in front of
you, oriented to the way you are facing: a pitched (gabled) roof, a working
door, glass windows, lanterns, and a furnished interior (bed, chest, furnace,
crafting table, and bookshelves). Changed your mind? `/house undo` puts the
terrain back exactly as it was. A set of **Builder's Wands** adds free-form
building too — fences, bridges, walls, platforms, rooms, towers, and an eraser.

```
/house
/house sandstone
/house brick 11 9 6
/house wand
/house undo
```

---

## A note on the version ("1.26")

There is no Minecraft **1.26**. In 2026 Mojang switched to a `year.release`
version scheme, so the current line is **26.1** (this project targets
**26.1.2**). 26.1 is also the **first unobfuscated release** of the game, which
changes how Fabric mods are built:

* **no Yarn mappings** are needed — Loom uses Mojang's official names directly
  (there is no `mappings` line in `build.gradle`);
* the toolchain requires **Java 25**, **Gradle 9.4.x**, and **Fabric Loom 1.16**.

If you actually meant the older `1.21.x` line, see
[Targeting a different version](#targeting-a-different-version) below.

## Requirements

| Tool                | Version            |
| ------------------- | ------------------ |
| Minecraft           | 26.1.2             |
| Java (JDK)          | 25+                |
| Fabric Loader       | 0.19.3+            |
| Fabric API          | 0.151.0+26.1.2     |
| Gradle (wrapper)    | 9.4.1 (bundled)    |

## Building

You need **JDK 25** installed and a network connection (Gradle downloads
Minecraft, Fabric Loom, and Fabric API on the first build).

```bash
./gradlew build
```

The finished mod jar is written to `build/libs/housemod-1.0.0.jar`.

> **Heads-up:** this project was scaffolded in a sandboxed environment that
> blocks the Fabric and Mojang maven servers, so the jar could not be compiled
> there. Run `./gradlew build` locally (or in CI with network access) to
> produce the artifact.

## Installing

1. Install [Fabric Loader](https://fabricmc.net/use/) for Minecraft 26.1.2.
2. Drop these two jars into your `mods/` folder:
   * [Fabric API](https://modrinth.com/mod/fabric-api) (`0.151.0+26.1.2`)
   * `housemod-1.0.0.jar` (the file you just built)
3. Launch the game with the Fabric profile.

## Usage

The command is available to any player. Minecraft 26.1's permissions overhaul
removed the old operator-level gate API (`CommandSourceStack.hasPermission(int)`),
so the command is ungated by default. On a multiplayer server you can restrict
it with a permissions mod such as the Fabric Permissions API.

| Command                          | What it does                                   |
| -------------------------------- | ---------------------------------------------- |
| `/house`                         | Default oak house, 7 × 7 × 5                    |
| `/house wood`                    | Oak-plank house at the default size            |
| `/house stone`                   | Stone-brick house                              |
| `/house brick`                   | Brick house                                    |
| `/house sandstone`               | Sandstone house                                |
| `/house <style> <w> <d> <h>`     | Custom size (width 5–31, depth 5–31, height 4–12) |
| `/house undo`                    | Revert your most recent house (restores the original blocks) |
| `/house styles`                  | List the available styles                      |

The house is placed a couple of blocks in front of you and always faces you,
so stand where you want the front door and look toward the open space.

### What you get

* A foundation, floor, four walls, and corner pillars in the chosen material.
* A **pitched (gabled) roof** built from stairs, with a ridge and filled gable ends.
* A real **door** facing outward, plus a short doorstep path.
* Glass-pane windows along the side and back walls.
* Two lanterns for light and a furnished interior: a **bed**, chest, furnace,
  crafting table, and a stack of bookshelves.
* Full **undo** — every block the build replaced is remembered, so `/house undo`
  restores the original terrain (the last 8 builds per player are kept).

## Builder's Wands

The mod also adds seven **Builder's Wands** — one per operation — for free-form
building. Get them with `/house wand`, or grab them from the **House Mod**
creative tab (press <kbd>E</kbd> in creative mode).

**Controls (while holding a wand):**

| Action | Effect |
| --- | --- |
| Left-click a block | Set **point A** |
| Right-click a block | Set **point B** and build |
| Sneak + left-click | Cycle the build material |

**The wands:**

| Wand | What it builds between A and B |
| --- | --- |
| 🟩 Fence Wand | A fence around the rectangle (enclose an area) |
| 🟧 Bridge Wand | A flat 3-wide walkway with railings, A → B |
| ⬜ Wall Wand | A vertical wall along the A → B line |
| 🟦 Floor Wand | A flat platform filling the rectangle |
| 🟪 Room Wand | A hollow room (walls, floor, ceiling) |
| 🟥 Tower Wand | A 3×3 watchtower rising from A |
| 🩷 Clear Wand | Erases everything in the box to air |

Every wand build is undoable with `/house undo`, and oversized selections are
rejected for safety.

## How it works

The mod has two parts — a server-side build engine and the client assets for the
wand items:

| File | Responsibility |
| --- | --- |
| `HouseMod.java` | Entry point; registers items, the wand handler, and the `/house` command. |
| `HouseCommand.java` | The `/house` Brigadier command tree (styles, size, `undo`, `styles`, `wand`). |
| `HouseBuilder.java` / `HouseType.java` | Builds the houses (foundation, walls, gabled roof, door, furniture) from the material palettes. |
| `StructureWriter.java` | Writes blocks while recording the previous state of every changed cell. |
| `BuildRecord.java` / `HouseHistory.java` | Undo snapshots and per-player history, shared by houses *and* wands. |
| `ModItems.java` | Registers the seven wand items and the "House Mod" creative tab. |
| `WandItem.java` / `WandMode.java` / `WandSession.java` | A wand bound to one operation, plus per-player selection state. |
| `WandHandler.java` | Turns left/right clicks into point selections and builds. |
| `WandBuilder.java` | Implements the seven wand operations. |

## Targeting a different version

All versions live in `gradle.properties`. To target another release, look the
values up on <https://fabricmc.net/develop> and update:

```properties
minecraft_version=26.1.2
loader_version=0.19.3
loom_version=1.16-SNAPSHOT
fabric_api_version=0.151.0+26.1.2
```

If you target an **older, obfuscated** version (1.21.x and earlier) you must
also add Yarn mappings back into `build.gradle`:

```gradle
dependencies {
    minecraft "com.mojang:minecraft:${project.minecraft_version}"
    mappings "net.fabricmc:yarn:${project.yarn_mappings}:v2"
    modImplementation "net.fabricmc:fabric-loader:${project.loader_version}"
    modImplementation "net.fabricmc.fabric-api:fabric-api:${project.fabric_api_version}"
}
```

…and the class/method names in the Java sources change too, because older
versions use Yarn names instead of Mojang's official names (for example
`Level` → `World`, `ServerPlayer` → `ServerPlayerEntity`).

## License

[MIT](LICENSE)
