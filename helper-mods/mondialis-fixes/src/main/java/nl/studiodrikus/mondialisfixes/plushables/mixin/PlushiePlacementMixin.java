/*
 * Plushables for Polymer (GPL-3.0, like Plushables itself): a plushie you place looks at you.
 * On a floor or under a ceiling it turns towards the player who placed it; on a wall it stands upright.
 */
package nl.studiodrikus.mondialisfixes.plushables.mixin;

import com.khazoda.plushables.block.BasePlushable;
import com.khazoda.plushables.block.util.VoxelShapeHelper;
import net.minecraft.core.Direction;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Pseudo
@Mixin(BasePlushable.class)
public abstract class PlushiePlacementMixin {
    @Inject(method = "getStateForPlacement", at = @At("RETURN"), cancellable = true, require = 0)
    private void mondialisFixes$faceThePlayer(BlockPlaceContext ctx, CallbackInfoReturnable<BlockState> cir) {
        BlockState s = cir.getReturnValue();
        if (s == null || !s.hasProperty(BasePlushable.ATTACHMENT) || !s.hasProperty(BasePlushable.ROTATION)) return;
        Direction att = s.getValue(BasePlushable.ATTACHMENT);
        // floor or ceiling: look back at the player; wall: head up
        Direction want = att.getAxis().isVertical() ? ctx.getHorizontalDirection().getOpposite() : Direction.UP;
        for (int r = 0; r < 4; r++)
            if (VoxelShapeHelper.Orientation.of(att, r).front() == want) { cir.setReturnValue(s.setValue(BasePlushable.ROTATION, r)); return; }
    }
}
