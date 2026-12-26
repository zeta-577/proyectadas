package com.proyectadas;

import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.ParticleRenderType;
import net.minecraft.client.particle.SpriteSet;
import net.minecraft.client.particle.TextureSheetParticle;

// Partícula que brilla, late y se desvanece
public class Brillito extends TextureSheetParticle {
    private final float tamano;

    Brillito(ClientLevel level, double x, double y, double z, SpriteSet sprites, float subida, float tamano) {
        super(level, x, y, z);
        pickSprite(sprites);
        this.tamano = tamano;
        quadSize = tamano;
        lifetime = 18 + random.nextInt(14);
        hasPhysics = false;
        xd = (random.nextFloat() - 0.5f) * 0.02;
        zd = (random.nextFloat() - 0.5f) * 0.02;
        yd = subida;
        gravity = 0;
        friction = 0.98f;
    }

    @Override
    public void tick() {
        super.tick();
        float vida = (float) age / lifetime;
        alpha = Math.max(0, 1 - vida * vida);
        quadSize = tamano * (1 + 0.25f * (float) Math.sin(age * 0.8f)) * (1 - vida * 0.4f);
    }

    @Override
    public int getLightColor(float parcial) {
        return 0xF000F0;
    }

    @Override
    public ParticleRenderType getRenderType() {
        return ParticleRenderType.PARTICLE_SHEET_TRANSLUCENT;
    }
}
