# Halden Works Ponders

A small client-side mod. Hold W on one of our blocks and Create's Ponder window plays a scene about it. All scenes are under the tag "Halden Works" in the Ponder index.

- `build.sh` draws the schematics, compiles, and writes `../overrides/mods/haldenponder-1.0.0.jar`.
- `tools/check.sh` tests everything, writes the lang file, then builds the jar. **Use this one after any change to a scene.** The text only reaches players through the lang file. It takes a minute or two.
- `HEAP=1200m tools/check.sh` does the same in less memory. Use it when the game is running on the same machine.
- `tools/check.sh railgun` runs and draws only the scenes with "railgun" in their id.

Neither one starts the game. `check.sh` loads the real Create, Ponder, Ballistix, Dyson and Halden Collider code in a plain JVM and plays each scene tick by tick, including rewind. Pictures of every text land in `build/preview/`. Look at them.

## Adding a scene

1. **Schematic.** Add a function with `@scene("my_block/first", width, height, depth)` to `tools/schematics.py`. Helpers: `put`, `fill`, `barrel`, `belt`, `drive`, `funnel`. The camera sees the north and west sides, so put the interesting part at low x and z.
2. **Scene.** Write a method like the ones in `src/main/java/works/halden/ponder/scenes/`. Everything goes through `Stage`:

       static void first(SceneBuilder b, SceneBuildingUtil u) {
           Stage s = new Stage(b, u, "my_block", "What it does", 0, 7);   // unique id, title, plate offset, plate size
           s.plate();
           s.show(s.box(3, 1, 3, 3, 2, 3), Direction.DOWN); s.wait(12);
           s.feed(s.at(0, 1, 3), s.at(2, 1, 3), Direction.WEST, 24, "create:iron_sheet");   // keeps running by itself
           s.say(s.top(3, 2, 3), "Text waits until it has been read, and is a stop on the time line");
           s.done();
       }

3. **Shelf.** In the class: `s.add("my_block/first", MyScenes::first, "namespace:my_block")`. A new class also needs one line in `AllScenes`.
4. Run `tools/check.sh my_block`, look at the picture, then run `tools/check.sh` once without a name.

## Rules that save time

- Blocks and items go by name (`Things`). `bottledsun:culture#3` is an item with picture 3. An id that does not exist is skipped, and its scene is not registered.
- Wait with `s.wait(n)`, never with `s.b.idle(n)`, or the belts stop.
- No percent signs in text. The lang system reads them as gaps to fill in.
- Ponder sets no blocks outside the box the schematic fills. If a scene builds upwards, put an invisible `light` block in the far top corner (see `habitat_core/dome`).
- Blocks from mods that `check.sh` does not load are plain stand-ins there. If such a block has its own block entity (Mekanism, AE2), its ticking has not been tested: use a plain block for decoration, or load the mod in `tools/harness/Harness.java`.
- Our own blocks with states (Culture Tank, Trace) are stand-ins with the same states. They are listed in `Harness.props`, so add new ones there.
- The collider's barrel is drawn by the collider's own renderer, in the game and in `check.sh`. To make it, set `formed=true` on the Detector and all 120 shells at once, and call `triggerEvent(1, n)` on the Detector to open it. The mod's beam of light is only drawn near the player's real position, so `ColliderScenes.race` uses particles instead.
- The pictures leave out particles, birds and most spinning parts.

## Other people's mods

- Scenes about AE2, ComputerCraft and Ballistix are listed in `OtherMods`, one page in the Ponder index for each mod. A new page is one line there. A mod that is not installed gets no page.
- Their schematics are in `tools/schematics_ae.py`. AE2 cables, buses and terminals are one block, so use `cable(p, x, y, z, north="terminal")`, and call `wire(p)` at the end to join everything up.
- To change an AE2 block in the middle of a scene, use `Wires`: power, channel lines, cells in a drive, what lies in an inscriber.
- Ponder does not ask block entities what they look like, so cables would be invisible. `PonderLevelMixin` and `Looks` fix that for AE2 and Mekanism only.
- `AeDraw` in the harness bakes AE2's real models, so the pictures show real cables. Drive lamps, items inside machines, turret heads and turtle tools are drawn by block entity renderers and are left out.
- `MISSING=ae2 tools/check.sh` pretends the whole mod is not there.

## Scenes about Mekanism

They have their own shelves ("Mekanism: Machines" and "Mekanism: Reactors"), made in `MekPlugin`. Without Mekanism installed, none of them is registered.

- Schematics are in `tools/schematics_mek.py`, scenes in `scenes/Mek*.java`. Show Mekanism blocks with `MekKit.show`, not with `Stage.show`: a plain Ponder section draws their pipes as loose cubes and lets their machines tick.
- `ModSection` is the section that does it. There is nothing about Mekanism in it but two renderer names, so it can be used for other mods whose blocks look wrong in Ponder.
- Pipes, tanks and reactors are filled by handing the block the same data the server would send (`fill`, `formed`). If a new version of Mekanism changes that, the log says "did not listen" or "Ponder leaves out", and the scene goes on without it.
- `tools/mekcheck.sh form` asks Mekanism whether the reactors in the schematics would really form. `tools/mekcheck.sh lab` tries every Mekanism block in a ponder world.
