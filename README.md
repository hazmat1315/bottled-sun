# Bottled Sun

A Minecraft 1.21.1 NeoForge factory modpack. Start with a wooden water wheel, put a star in a jar, then go and wire up the real one.

![The particle collider](docs/collider.png)

- Thirteen chapters, 637 quests and four difficulties, picked from the title screen
- Combat can be switched off completely, also from the title screen
- A big Overworld: Terralith and Biomes O' Plenty on Tectonic's mountains and valleys, and you start on level ground near water
- Create, Create Aeronautics, Create: Deep Seas, TFMG, Create: Split the Atom, Applied Energistics 2, Mekanism, Northstar, Ballistix, ComputerCraft and more
- Factory orders: every Core after the first needs a seal that only a real production line can earn
- Our own places: the Underworks, the Deep, the Crater, the Small, the Long Dark, and thirteen wrecks and stations in space
- Ships made of blocks: airships, cars, submarines, cargo planes and jets, with six blueprints, roads that cars drive along by themselves, and submarines that go as deep as the metal they're made of
- Our own machines: a particle collider up to 95 blocks across, submarines and ships, chip design, living computers, and a replay of your whole factory

| | |
| --- | --- |
| ![The Underworks](docs/underworks.png) | ![The Crater](docs/crater.png) |
| ![The Small](docs/small.png) | ![Space](docs/space.png) |

Hold W over an item to see it built. There are 95 of these guides, for our own machines and for Mekanism, Applied Energistics, ComputerCraft and Ballistix.

## Playing it

Build the zip as below, or use a finished one, and import it into the CurseForge app or Prism Launcher. Give Minecraft 8 GB of memory (6 if your computer has less than 16). Coming from 2.0.0? Your world still loads, but start a new one to see the new landscape. Coming from 1.0? You need a new world.

## Building it

You need Python 3.11 or newer and Node.js (used by the build checks).

```
python3 fetch_mods.py     # downloads the mods, about 475 MB
python3 book/build.py     # rebuilds the quest book
python3 package.py        # makes dist/Bottled-Sun-2.5.0.zip
```

## What is where

| Folder | What it holds |
| --- | --- |
| `overrides/kubejs/startup_scripts` | Our own items and blocks |
| `overrides/kubejs/server_scripts` | Recipes, chapter gates, difficulty, and one file for each system: raids, orders, depths, camps, the swarm, the Long Dark, space, the Small, living computers |
| `overrides/kubejs/client_scripts` | Title screen buttons and the on-screen display |
| `overrides/kubejs/data` | Our dimensions, biomes, structures and loot |
| `overrides/config` | Mod settings, default controls and the built quest book |
| `halden/` | Our own four mods, built from `java/`. `tools/bundle.py` packs them into `overrides/mods/haldenworks-1.1.1.jar` |
| `java/` | Source of those mods: `vehicles`, `collider`, `ponder`, `replay` |
| `book/` | The quest book source. Later files override earlier ones, and `ch_z.py` has the last word |
| `ships/` | The six blueprints, written as code, and the physics test that flies them |
| `tools/` | Art and world generators, the no-skip checker, and cost and pacing tools. Run them from the main folder |
| `data/` | Item lists and chapter tiers that the quest builder checks against |
| `curseforge/`, `curseforge-mod/` | Page text, pictures and upload steps, for the pack and for our own mod |

Edit quests in `book/`, not in `overrides/config/ftbquests`, because the build replaces that folder. The same goes for structures, which come from `tools/worlds.py`, `space2.py`, `longdark.py` and `small.py`.

`tools/gates.py`, `cost.py` and `pacing.py` read a recipe dump from a test server in `server/`, which is not included. `tools/setup_server.py`, `boot.sh` and `dump.js` show how it was made. The art tools need Pillow (`pip install pillow`).

## Credits

Other people's mods are not included here. They belong to their authors and are downloaded from CurseForge and Modrinth. Submarines, boats and underwater light come from Create: Deep Seas by Maxenonyme, with Cogfly and Zinc Studios. The code that fits it to this pack (`DeepSeas.java`, the recipes and the settings) is ours, and isn't made or endorsed by them. Music is by C418 and ships with Minecraft. The pack is not affiliated with Mojang or Microsoft.

Made with help from Claude.

## Licence

Everything we made for the pack is under the [MIT licence](LICENSE): the scripts, quests, art, structures, blueprints and the Halden Works mods. Use it, change it, put it in your own pack, as long as you keep the credit. Other people's mods keep their own licences.
