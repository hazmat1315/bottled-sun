# Bottled Sun

A Minecraft 1.21.1 NeoForge factory modpack. Start with a wooden water wheel, finish with a star in a jar.

![Title screen](docs/title-screen.png)

- Ten chapters, 264 quests and four difficulties, picked from the title screen
- Create, TFMG, Create: Split the Atom, Applied Energistics 2, Mekanism, ComputerCraft and more
- Factory orders: every Core after the first needs a seal that only a real production line can earn
- Smog brings raids, ruins hold lost patents, and there is a Moon to dig up

To just play it, see [INSTALL.txt](INSTALL.txt).

## Building it

You need Python 3.11 or newer and Node.js (used by the build checks).

```
python3 fetch_mods.py     # downloads the mods, about 350 MB
python3 book/build.py     # rebuilds the quest book
python3 package.py        # makes dist/Bottled-Sun-1.0.0.zip
```

Import that zip into the CurseForge app or Prism Launcher.

## What is where

| Folder | What it holds |
| --- | --- |
| `overrides/kubejs/startup_scripts` | Our own items and blocks |
| `overrides/kubejs/server_scripts` | Recipes, chapter gates, difficulty, raids, factory orders, planets |
| `overrides/kubejs/client_scripts` | Title screen button and the on-screen display |
| `overrides/config` | Mod settings, default controls and the built quest book |
| `overrides/tacz` | Our three guns |
| `book/` | The quest book source. Later files override earlier ones (`ch_f` wins over `ch_a`) |
| `tools/` | Art generators, the no-skip checker, and cost and pacing tools. Run them from the main folder |
| `data/` | Item lists and chapter tiers that the quest builder checks against |

Edit quests in `book/`, not in `overrides/config/ftbquests`, because the build replaces that folder.

`tools/gates.py`, `cost.py` and `pacing.py` read a recipe dump from a test server in `server/`, which is not included. `tools/setup_server.py`, `boot.sh` and `dump.js` show how it was made. The art tools need Pillow (`pip install pillow`).

## Credits

Mods are not included here. They belong to their authors and are downloaded from CurseForge and Modrinth. Music is by C418 and ships with Minecraft. The pack is not affiliated with Mojang or Microsoft.

Made with help from Claude.
