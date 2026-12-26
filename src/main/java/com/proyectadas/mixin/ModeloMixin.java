package com.proyectadas.mixin;

import com.proyectadas.Poses;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(PlayerModel.class)
public class ModeloMixin {
    @Inject(method = "setupAnim(Lnet/minecraft/world/entity/LivingEntity;FFFFF)V", at = @At("TAIL"))
    private void proyectadas$posar(LivingEntity entidad, float paso, float fuerza, float edad,
                                   float giro, float inclinacion, CallbackInfo ci) {
        Poses.aplicar((PlayerModel<?>) (Object) this, entidad, edad);
    }
}
