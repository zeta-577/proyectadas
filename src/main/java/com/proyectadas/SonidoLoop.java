package com.proyectadas;

import net.minecraft.client.resources.sounds.AbstractTickableSoundInstance;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;

// Sonido que sigue al jugador y se corta cuando termina la proyectada
public class SonidoLoop extends AbstractTickableSoundInstance {
    private final Entity quien;
    private final ProyectadasCliente.Estado estado;

    SonidoLoop(SoundEvent sonido, Entity quien, ProyectadasCliente.Estado estado, int retraso) {
        super(sonido, SoundSource.PLAYERS, SoundInstance.createUnseededRandom());
        this.quien = quien;
        this.estado = estado;
        this.looping = true;
        this.delay = 0;
        this.volume = 0.9f;
        mover();
    }

    private void mover() {
        x = quien.getX();
        y = quien.getY() + 1;
        z = quien.getZ();
    }

    @Override
    public void tick() {
        if (quien.isRemoved() || ProyectadasCliente.ESTADOS.get(quien.getId()) != estado) {
            stop();
            return;
        }
        mover();
    }
}
