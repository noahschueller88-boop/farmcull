package dev.farmcull.mixin;

import dev.farmcull.FarmZone;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.client.render.block.entity.BlockEntityRenderManager;
import net.minecraft.client.render.block.entity.state.BlockEntityRenderState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * EXPERIMENTELL: Methodenname/Signatur ab 1.21.9 (neues Render-State-System) ist nicht
 * getestet. Bei Startfehler: diese Klasse aus farmcull.mixins.json entfernen.
 */
@Mixin(BlockEntityRenderManager.class)
public class BlockEntityRenderManagerMixin {

    @Inject(method = "getRenderState", at = @At("HEAD"), cancellable = true, require = 0)
    private void farmcull$hide(BlockEntity be, float tickProgress, @org.spongepowered.asm.mixin.injection.Coerce Object crumbling,
                               CallbackInfoReturnable<BlockEntityRenderState> cir) {
        if (FarmZone.shouldHide(be.getPos().getX() + 0.5, be.getPos().getY() + 0.5, be.getPos().getZ() + 0.5, true)) {
            cir.setReturnValue(null);
        }
    }
}
