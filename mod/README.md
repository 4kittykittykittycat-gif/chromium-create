# Create 6.0.8 on Forge 47.4.0 for the browser

Built on the finished 1.20.1 in this repo. Its files stay as they are, everything for the mod is in `mod/`.

How it works: `mod/build.sh` starts the real Forge client with Create once and keeps every class as Forge changed it
(`dump/`), gives them Mojang's names (`names.py`), merges our browser patches into Forge's source (`merge.py`, `resolve.py`).
Then the normal build goes on. `[link]` in a commit message builds, `[dump]` puts a locked copy of the dump on the branch `pack`.
Type check in seconds: `mod/source.sh`, `mod/merge.py`, `mod/resolve.py`, `mod/check.sh`.

| Step | State |
|---|---|
| Builds for the browser, title screen, worlds, saving | tested in Chrome |
| Create's own test buildings: harvester cart, mixer, belts, steam engine, crushing wheels, track press, assembly line | tested in Chrome |
| Trains: built at a station, driven, saved | tested in Chrome |
| Ponder | tested in Chrome |
| Realms: with the mod they join, without it they are told what they need | tested in Chrome |
| A real Forge server with Create | joins, machines there still being checked |
| Firefox | starts, title screen still being checked |

Build with `[advanced]`: 55 MB of code. `[full]` makes 120 MB, too much for some browsers, and `[link]` alone 88 MB.

Good to know:

- Flywheel's GPU code is off: Create draws its machines the slower, ordinary way.
- The page and the world's worker are two programs. Forge's handshake runs between them as if the world were a server.
- A realm says `1.20.1-Create`. Players without the mod are sent away with a message.
- Worlds and settings are kept apart from the ordinary 1.20.1.

## Credits

| What | By | Licence |
|---|---|---|
| Create 6.0.8 | simibubi and the Create team | Code MIT. Art, models and sounds: all rights reserved, so a build with them may not be given out without the team's permission |
| Flywheel, Ponder, Catnip | Engine Room, the Create team | MIT |
| Registrate | tterrag | MPL-2.0 |
| Minecraft Forge 47.4.0 | Forge Development LLC and contributors | LGPL-2.1 |

Files in `src/net/minecraftforge` replace parts of Forge's loader and fall under LGPL-2.1.
