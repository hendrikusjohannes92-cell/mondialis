/*
 * Plushables for Polymer: lets the unmodified Plushables mod (by khazoda, GPL-3.0, assets CC BY-NC-SA 4.0) run on a
 * server that players join with a plain vanilla client. This file is licensed GPL-3.0, like Plushables itself.
 *
 * Nothing of Plushables is copied: its own jar stays as it is. Its entries are marked for Polymer as they are registered:
 *  - each plushie block shows up for a player as an invisible player head (its hit box) with the plushie's own model on
 *    an item display above it, turned the way the plushie stands;
 *  - each item shows up as a plain item that carries the plushie's own item model;
 *  - its block entity and sounds stay on the server;
 *  - its models, textures, sounds and names go to players in the server resource pack Polymer sends anyway.
 */
package nl.studiodrikus.mondialisfixes.plushables;

import eu.pb4.polymer.core.api.block.PolymerBlockUtils;
import eu.pb4.polymer.core.api.block.PolymerHeadBlock;
import eu.pb4.polymer.core.api.item.PolymerItem;
import eu.pb4.polymer.core.api.other.PolymerSoundEvent;
import eu.pb4.polymer.core.api.utils.PolymerUtils;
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
import net.minecraft.world.level.block.SkullBlock;
import net.minecraft.world.level.block.WallSkullBlock;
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
        PolymerBlockUtils.registerOverlay(b, new Head());
        BlockWithElementHolder.registerOverlay(b, new Model());
        blocks++;
    }

    /** where the plushie is fixed: "attachment" (the face it sits against) and "rotation" (0-15) */
    @SuppressWarnings("unchecked")
    static Direction attachment(BlockState s) {
        Property<?> p = s.getBlock().getStateDefinition().getProperty("attachment");
        return p == null ? Direction.DOWN : (Direction) s.getValue((Property<Direction>) p);
    }
    @SuppressWarnings("unchecked")
    static int rotation(BlockState s) {
        Property<?> p = s.getBlock().getStateDefinition().getProperty("rotation");
        return p == null ? 0 : (Integer) s.getValue((Property<Integer>) p);
    }

    /** the hit box players see: a player head with no skin, so the plushie can be aimed at, hit and broken */
    static final class Head implements PolymerHeadBlock {
        @Override public String getPolymerSkinValue(BlockState s, BlockPos pos, PacketContext ctx) { return PolymerUtils.NO_TEXTURE_HEAD_VALUE; }
        @Override public BlockState getPolymerBlockState(BlockState s, PacketContext ctx) {
            Direction a = attachment(s);
            if (a.getAxis().isHorizontal()) return Blocks.PLAYER_WALL_HEAD.defaultBlockState().setValue(WallSkullBlock.FACING, a.getOpposite());
            return Blocks.PLAYER_HEAD.defaultBlockState().setValue(SkullBlock.ROTATION, (rotation(s) * 4) & 15);
        }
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
     * How the placed plushie is turned compared with one standing on the floor unturned (the way its model is drawn),
     * using Plushables' own orientation, the same one its hit box and its own client model use.
     */
    static Quaternionf orientation(BlockState s) {
        org.joml.Matrix3f placed = frame(attachment(s), rotation(s)), floor = frame(Direction.DOWN, 0);
        return placed.mul(floor.transpose()).getNormalizedRotation(new Quaternionf());
    }
    static org.joml.Matrix3f frame(Direction attachment, int rotation) {
        var o = com.khazoda.plushables.block.util.VoxelShapeHelper.Orientation.of(attachment, rotation);
        net.minecraft.world.phys.Vec3 x = o.transformVector(1, 0, 0), y = o.transformVector(0, 1, 0), z = o.transformVector(0, 0, 1);
        return new org.joml.Matrix3f((float) x.x, (float) x.y, (float) x.z, (float) y.x, (float) y.y, (float) y.z, (float) z.x, (float) z.y, (float) z.z);
    }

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
