package nl.studiodrikus.mondialisfixes.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * PolyDecorations' virtual resource pack is a record holding a map that is still being filled while the game loads
 * data on several threads. Fabric looks the pack up in a WeakHashMap, which calls hashCode(), which walks that map:
 * now and then the walk and the filling collide and the server fails to start (ConcurrentModificationException).
 * The pack is only ever looked up as the same object, so an identity hash is enough and never touches the map.
 * Does nothing when PolyDecorations is not installed.
 */
@Pseudo
@Mixin(targets = "eu.pb4.polydecorations.util.ModdedCompat$VirtualPackResources", remap = false)
public class PolyDecorationsPackHash {
    @Inject(method = "hashCode", at = @At("HEAD"), cancellable = true, remap = false)
    private void mondialis$identityHash(CallbackInfoReturnable<Integer> cir) {
        cir.setReturnValue(System.identityHashCode(this));
    }
}