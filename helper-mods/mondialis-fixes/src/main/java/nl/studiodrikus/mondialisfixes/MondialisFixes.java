package nl.studiodrikus.mondialisfixes;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.loader.api.FabricLoader;

/** Mondialis helper mod: small compatibility patches, each only when the mod it is for is installed. */
public class MondialisFixes implements ModInitializer {
    @Override
    public void onInitialize() {
        FabricLoader fl = FabricLoader.getInstance();
        // Plushables works for players without any mod: its blocks, items and sounds go through Polymer
        if (fl.isModLoaded("plushables") && fl.isModLoaded("polymer-core") && fl.isModLoaded("polymer-blocks") && fl.isModLoaded("polymer-virtual-entity") && fl.isModLoaded("polymer-resource-pack"))
            nl.studiodrikus.mondialisfixes.plushables.PlushablesPolymer.init();
    }
}
