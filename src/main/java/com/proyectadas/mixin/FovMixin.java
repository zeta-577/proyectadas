package com.proyectadas.mixin;

import com.proyectadas.Poses;
import net.minecraft.client.player.AbstractClientPlayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(AbstractClientPlayer.class)
public class FovMixin {
    @Inject(method = "getFieldOfViewModifier", at = @At("RETURN"), cancellable = true)
    private void proyectadas$zoom(CallbackInfoReturnable<Float> cir) {
        cir.setReturnValue(cir.getReturnValue() * Poses.zoom((AbstractClientPlayer) (Object) this));
    }
}
