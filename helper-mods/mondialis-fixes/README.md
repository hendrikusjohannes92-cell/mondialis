# Mondialis Fixes

A small helper mod for the [Mondialis](https://github.com/hendrikusjohannes92-cell/mondialis) modpack (Minecraft 26.3, Fabric). It is server-side: players join with a plain vanilla client.

What it does:

- **PolyDecorations startup fix.** Fixes a random crash at startup when PolyDecorations is loaded together with many other mods.
- **Plushables for vanilla players.** [Plushables](https://modrinth.com/mod/plushables) by khazoda normally needs the mod on the player's computer too. With this helper (and [Polymer](https://modrinth.com/mod/polymer)) the server handles it: players join without installing anything, and each plushie shows its own model. A plushie you place on a floor or under a ceiling looks at you, the way droppers and pistons do. Only runs when Plushables and Polymer are both installed.

- **Blocks that dropped nothing.** A few blocks from other mods in the pack had no drops: Blockus' frozen magma block and wooden frame and Go Fish's end crate now drop themselves, and the Rocks geysers can be picked up with Silk Touch.

Plushables itself stays exactly as it is: nothing of it is copied into this mod. Its models, textures and sounds reach players through the server resource pack Polymer already sends, under Plushables' own licence (CC BY-NC-SA 4.0).

## Licence

- Everything except the `plushables` package: MIT (see `LICENSE`).
- `src/main/java/nl/studiodrikus/mondialisfixes/plushables/`: GPL-3.0, like Plushables itself (see `LICENSE-GPL-3.0`).

Plushables is made by khazoda. All credit for the plushies goes to its author and artists.

## Building

Fabric Loom; Polymer and Plushables are compile-only (put their jars in `libs/`).
