package com.proyectadas;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

public class Red {
    // Cliente -> servidor: tipo elegido, o -1 para terminar
    public record Pedido(int tipo) implements CustomPacketPayload {
        public static final Type<Pedido> ID = new Type<>(ProyectadasMod.id("pedido"));
        public static final StreamCodec<RegistryFriendlyByteBuf, Pedido> CODEC =
                StreamCodec.composite(ByteBufCodecs.VAR_INT, Pedido::tipo, Pedido::new);

        @Override
        public Type<? extends CustomPacketPayload> type() {
            return ID;
        }
    }

    // Servidor -> clientes: quién se proyecta (tipo -1 = terminó)
    public record Estado(int entidad, int tipo, String frase) implements CustomPacketPayload {
        public static final Type<Estado> ID = new Type<>(ProyectadasMod.id("estado"));
        public static final StreamCodec<RegistryFriendlyByteBuf, Estado> CODEC = StreamCodec.composite(
                ByteBufCodecs.VAR_INT, Estado::entidad,
                ByteBufCodecs.VAR_INT, Estado::tipo,
                ByteBufCodecs.STRING_UTF8, Estado::frase,
                Estado::new);

        @Override
        public Type<? extends CustomPacketPayload> type() {
            return ID;
        }
    }
}
