# Create 6.0.8 on Forge 47.4.0 for the browser

Built on the finished 1.20.1 in this repo. Its files stay as they are, everything for the mod is in `mod/`.

How it works: `mod/build.sh` starts the real Forge client with Create once and keeps every class as Forge changed it
(`dump/`), gives them Mojang's names (`names.py`), merges our browser patches into Forge's source (`merge.py`, `resolve.py`).
Then the normal build goes on. `[link]` in a commit message builds, `[dump]` puts a locked copy of the dump on the branch `pack`.
Type check in seconds: `mod/source.sh`, `mod/merge.py`, `mod/resolve.py`, `mod/check.sh`.

| Step | State |
|---|---|
| Classes from the real Forge + Create, mixins already in them | done, 12,232 classes |
| Our 85 patches merged into Forge's version | done, 0 compile errors |
| First link for the browser | ran, 71 different problems (run 52001750534) |
| Own mod loader in `mod/src` (ModList, ModLoader, FML contexts, EventBus, configs, FMLLoader, FMLPaths) | next |
| `addListener(X::y)`: the event's class has to be written into the call at build time (no TypeTools in a browser) | next |
| `@SubscribeEvent` classes: build a list instead of searching for annotations | next |
| Flywheel: switch its GL backends off, Create then draws without them | next |
| log4j, Cleaner, ServiceLoader (Catnip) stand-ins | next |
| Menu, world, machines, trains, Ponder, saving | open |
| Servers and Realms: a realm says which mod it needs, players without it get told | open |
| Credits: Create (MIT), Forge (LGPL-2.1), Flywheel, Ponder, Registrate | open |
