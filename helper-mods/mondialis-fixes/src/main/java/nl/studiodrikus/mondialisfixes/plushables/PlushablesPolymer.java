/*
 * Plushables for Polymer: lets the unmodified Plushables mod (by khazoda, GPL-3.0, assets CC BY-NC-SA 4.0) run on a
 * server that players join with a plain vanilla client. This file is licensed GPL-3.0, like Plushables itself.
 *
 * Nothing of Plushables is copied: its own jar stays as it is. Its entries are marked for Polymer as they are registered:
 *  - each plushie block shows up for a player as an invisible low block (its hit box) with the plushie's own model on
 *    an item display, turned the way the plushie stands;
 *  - each item shows up as a plain item that carries the plushie's own item model;
 *  - its block entity and sounds stay on the server;
 *  - its models, textures, sounds and names go to players in the server resource pack Polymer sends anyway.
 */
package nl.studiodrikus.mondialisfixes.plushables;

import eu.pb4.polymer.core.api.block.PolymerBlockUtils;
import eu.pb4.polymer.blocks.api.BlockModelType;
import eu.pb4.polymer.blocks.api.PolymerBlockResourceUtils;
import eu.pb4.polymer.blocks.api.PolymerTexturedBlock;
import eu.pb4.polymer.core.api.item.PolymerItem;
import eu.pb4.polymer.core.api.other.PolymerSoundEvent;
import eu.pb4.polymer.resourcepack.api.PolymerResourcePackUtils;
import eu.pb4.polymer.virtualentity.api.BlockWithElementHolder;
import eu.pb4.polymer.virtualentity.api.ElementHolder;
import eu.pb4.polymer.virtualentity.api.elements.ItemDisplayElement;
import net.fabricmc.fabric.api.event.registry.RegistryEntryAddedCallback;
import net.fabricmc.fabric.api.networking.v1.context.PacketContext;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.Property;
import org.joml.Quaternionf;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.HashSet;
import java.util.Set;

public final class PlushablesPolymer {
    static final Logger LOG = LoggerFactory.getLogger("mondialis_fixes");
    static final String NS = "plushables";
    static final Set<Object> done = new HashSet<>();
    static int blocks, items, sounds, blockEntities;

    public static void init() {
        PolymerResourcePackUtils.addModAssets(NS);
        PolymerResourcePackUtils.markAsRequired();
        requestHitBoxes();
        watch(BuiltInRegistries.BLOCK, PlushablesPolymer::block);
        watch(BuiltInRegistries.ITEM, PlushablesPolymer::item);
        watch(BuiltInRegistries.SOUND_EVENT, PlushablesPolymer::sound);
        watch(BuiltInRegistries.BLOCK_ENTITY_TYPE, PlushablesPolymer::blockEntity);
        net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents.SERVER_STARTING.register(s ->
                LOG.info("Plushables for Polymer: {} blocks, {} items, {} sounds, {} block entity types made server-side", blocks, items, sounds, blockEntities));
    }

    /** handles what is registered already and everything Plushables registers after us */
    static <T> void watch(Registry<T> reg, java.util.function.BiConsumer<Identifier, T> f) {
        for (var e : reg.entrySet()) if (e.getKey().identifier().getNamespace().equals(NS)) once(e.getKey().identifier(), e.getValue(), f);
        RegistryEntryAddedCallback.event(reg).register((raw, id, obj) -> { if (id.getNamespace().equals(NS)) once(id, obj, f); });
    }
    static <T> void once(Identifier id, T obj, java.util.function.BiConsumer<Identifier, T> f) {
        if (!done.add(obj)) return;
        try { f.accept(id, obj); } catch (Throwable t) { LOG.warn("Plushables for Polymer: could not patch {}", id, t); }
    }

    // ------------------------------------------------------------------ blocks
    static void block(Identifier id, Block b) {
        PolymerBlockUtils.registerOverlay(b, new HitBox());
        BlockWithElementHolder.registerOverlay(b, new Model());
        blocks++;
    }

    /** where the plushie is fixed: "attachment" (the face of the block it was placed on: UP on a floor) and "rotation" (0-3) */
    @SuppressWarnings("unchecked")
    static Direction attachment(BlockState s) {
        Property<?> p = s.getBlock().getStateDefinition().getProperty("attachment");
        return p == null ? Direction.UP : (Direction) s.getValue((Property<Direction>) p);
    }
    @SuppressWarnings("unchecked")
    static int rotation(BlockState s) {
        Property<?> p = s.getBlock().getStateDefinition().getProperty("rotation");
        return p == null ? 0 : (Integer) s.getValue((Property<Integer>) p);
    }

    /**
     * The hit box players see: an invisible block from Polymer's own pool (an empty model sent in the resource pack),
     * a low block on floors and walls and a thin chain under a ceiling, so the plushie can be aimed at and broken.
     */
    static BlockState floor, floorWet, ceiling, ceilingWet;
    static void requestHitBoxes() {
        // campfire and chain shapes: they never hide the faces of the blocks around them and give no light
        floor = PolymerBlockResourceUtils.requestEmpty(BlockModelType.CAMPFIRE);
        floorWet = PolymerBlockResourceUtils.requestEmpty(BlockModelType.CAMPFIRE_WATERLOGGED);
        ceiling = PolymerBlockResourceUtils.requestEmpty(BlockModelType.CHAIN_Y);
        ceilingWet = PolymerBlockResourceUtils.requestEmpty(BlockModelType.CHAIN_Y_WATERLOGGED);
    }
    @SuppressWarnings("unchecked")
    static boolean wet(BlockState s) {
        Property<?> p = s.getBlock().getStateDefinition().getProperty("waterlogged");
        return p != null && (Boolean) s.getValue((Property<Boolean>) p);
    }
    static final class HitBox implements PolymerTexturedBlock {
        @Override public BlockState getPolymerBlockState(BlockState s, PacketContext ctx) {
            boolean up = attachment(s) == Direction.DOWN, w = wet(s);  // "attachment" is the face that was clicked: DOWN = under a ceiling
            BlockState b = up ? (w ? ceilingWet : ceiling) : (w ? floorWet : floor);
            return b != null ? b : Blocks.BARRIER.defaultBlockState();
        }
        // breaking it shows soft white wool bits and sounds, not the stand-in block's
        @Override public BlockState getPolymerBreakEventBlockState(BlockState s, PacketContext ctx) { return Blocks.WOOL.white().defaultBlockState(); }
    }

    /** the plushie itself: its own model on an item display, turned the way the block stands */
    static final class Model implements BlockWithElementHolder {
        @Override public ElementHolder createElementHolder(ServerLevel level, BlockPos pos, BlockState s) {
            ElementHolder h = new ElementHolder();
            ItemDisplayElement e = new ItemDisplayElement(new ItemStack(s.getBlock().asItem()));
            e.setItemDisplayContext(ItemDisplayContext.NONE);
            e.setLeftRotation(orientation(s));
            e.setViewRange(0.6f);
            h.addElement(e);
            return h;
        }
        @Override public boolean tickElementHolder(ServerLevel level, BlockPos pos, BlockState s) { return false; }
    }

    /**
     * How the placed plushie is turned. The models are drawn standing on the floor with their face to the south; Plushables stores
     * which way the placed one looks ("front", from where you clicked) and which face it is fixed to ("attachment").
     * Model up goes to the attachment side, the face (south) to the front, so it is always a plain turn, never a mirror.
     */
    static Quaternionf orientation(BlockState s) {
        var o = com.khazoda.plushables.block.util.VoxelShapeHelper.Orientation.of(attachment(s), rotation(s));
        org.joml.Vector3f up = vec(o.attachment()), south = vec(o.front());
        org.joml.Vector3f east = new org.joml.Vector3f(up).cross(south);
        return new org.joml.Matrix3f(east, up, south).getNormalizedRotation(new Quaternionf());
    }
    static org.joml.Vector3f vec(Direction d) { return new org.joml.Vector3f(d.getStepX(), d.getStepY(), d.getStepZ()); }

    // ------------------------------------------------------------------ items, sounds, block entities, tabs
    static void item(Identifier id, Item it) {
        PolymerItem.registerOverlay(it, new PolymerItem() {
            @Override public Item getPolymerItem(ItemStack stack, PacketContext ctx) { return Items.PAPER; }
        });
        items++;
    }
    static void sound(Identifier id, net.minecraft.sounds.SoundEvent s) { PolymerSoundEvent.registerOverlay(s); sounds++; }
    static void blockEntity(Identifier id, net.minecraft.world.level.block.entity.BlockEntityType<?> t) { PolymerBlockUtils.registerBlockEntity(t); blockEntities++; }
}
