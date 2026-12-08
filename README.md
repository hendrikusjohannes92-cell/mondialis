# Mondialis

![Mondialis](assets/banner.jpg)

A world worth exploring: new terrain, biomes and structures, allay companions, cooking, building and machines, all server-side.

Mondialis is a server modpack built around one idea: a world you want to explore. Terralith and Tectonic reshape the land, and over twenty structure mods fill it with towers, ruins, villages and underwater cities. Deep river canyons with snowy peaks run through it all.

Every player can earn an allay companion. It talks, follows you, fetches and sorts your things, lights your way and fights beside you. Mobs are smarter too: zombies work as a squad, villagers raise the alarm, and iron golems defend the village.

Everything runs on the server. Players join with a plain vanilla Minecraft 26.3 client: no mods, no installer, just the server address.

## What's inside

82 mods from Modrinth, plus two of our own bundled in the pack.

| Theme | What you get | Mods |
| --- | --- | --- |
| World | New terrain and biomes; river canyons with snowy peaks | Terralith, Tectonic, Terrestria, Lithostitched, Snow Under Trees, Rocks |
| Structures | Towers, ruins, villages, dungeons, underwater cities, a reworked Nether and End | Moog's Voyager, Soaring, Missing Villages, Nether and End Structures; Structory and Structory Towers; Towns and Towers; ChoiceTheorem's Overhauled Village; Formations; Dungeons and Taverns; Explorify; Hopo Better Mineshafts, Ruined Portals and Underwater Ruins; Tidal Towns; Incendium; Nullscape; Bigger End Cities; Vaulted End; Illager Expansion; Sparse Structures |
| Allay Companions | A talking allay you earn through the canyon quest. It fetches, sorts chest rooms, carries goods between places and lights your way. Smarter mobs, villagers and iron golems | Allay Companions (ours) |
| Adventure | New mobs, graves that keep your items, gliders | Friends and Foes, Tom's Mobs, Lovely Snails, Graves, Glideaway |
| Farming and cooking | Kitchens, brewing, better fishing, crop tweaks | Farmer's Delight, Brewery, Go Fish, Farm Tweaks |
| Building | Hundreds of new blocks, decorations, paintings, plushies | Blockus, PolyDecorations, Klee Slabs, Dark Paintings, Plushables, Armor Stand Editor |
| Tech | Machines, programmable computers, drawers, fast redstone | PolyFactory, CC: Tweaked, Extended Drawers, Alternate Current |
| Quality of life | Vein mining, sleeping skips the night, pets that follow you through teleports, chat styling, an in-game item guide | VeinMiner, SleepWarp, Proper Pet TP, Styled Chat, Polydex |
| Performance | Runs smoothly with a full world | Lithium, FerriteCore, Krypton, Structure Layout Optimizer, Chunky, spark |

Polymer and its patches make every mod work with an unmodded client. Mondialis Fixes, our second bundled mod, fixes a startup crash that PolyDecorations sometimes causes and lets Plushables work for vanilla players through Polymer. Its source is in `helper-mods/mondialis-fixes`.

## Setting up a server

Mondialis is a server pack. Players need nothing but a vanilla Minecraft 26.3 client.

| Requirement | Value |
| --- | --- |
| Minecraft | 26.3 |
| Loader | Fabric 0.20.1 |
| Java | 25 |
| RAM | 6 GB minimum, 8 GB recommended (`-Xmx8G`) |
| Players | 8 slots by default; more with more RAM |

1. Download `Mondialis-0.2.3.mrpack` and install it as a server: the Modrinth App, mrpack-install, or any launcher that can export a server.
2. Start the server once, so it writes its config files, then accept the EULA.
3. Optional: pre-generate the area around spawn with Chunky (`/chunky radius 2000`, `/chunky start`). Exploring is smoother afterwards.
4. Optional, for allays that chat freely: run a local AI model with Ollama and set `llmUrl` and `llmModel` in `config/allay_companions.json`. Without it, the allays still understand all their commands. They only lose free conversation.

The canyons appear only in new worlds. An existing world keeps its terrain, and nothing you have already explored changes.

## Credits and license

Mondialis is made by Studio Drikus. The pack's own work is under the MIT license: the mod selection, the configs, Allay Companions and Mondialis Fixes (its Plushables part is GPL-3.0, like Plushables itself). Every other mod keeps its own license and is downloaded from its author's Modrinth page. None of them are rehosted in the pack. Huge thanks to all the mod authors, and to Polymer and Polymania for showing what a server-side pack can be.
