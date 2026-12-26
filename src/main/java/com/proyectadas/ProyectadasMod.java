package com.proyectadas;

import static net.minecraft.commands.Commands.argument;
import static net.minecraft.commands.Commands.literal;

import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.serialization.Codec;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.attachment.v1.AttachmentRegistry;
import net.fabricmc.fabric.api.attachment.v1.AttachmentType;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.event.player.UseEntityCallback;
import net.fabricmc.fabric.api.networking.v1.EntityTrackingEvents;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.PlayerLookup;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.fabricmc.fabric.api.particle.v1.FabricParticleTypes;
import net.minecraft.core.Registry;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.ProjectileUtil;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

public class ProyectadasMod implements ModInitializer {
    public static final SimpleParticleType LAGRIMA = FabricParticleTypes.simple(true);
    public static final SimpleParticleType CORAZON = FabricParticleTypes.simple(true);
    public static final SimpleParticleType BRASA = FabricParticleTypes.simple(true);
    public static final SimpleParticleType ESTRELLA = FabricParticleTypes.simple(true);
    public static final SimpleParticleType SOMBRA = FabricParticleTypes.simple(true);

    public static final Map<String, SoundEvent> SONIDOS = new HashMap<>();
    private static final AttachmentType<List<String>> MIAS = AttachmentRegistry.<List<String>>builder()
            .persistent(Codec.STRING.listOf()).copyOnDeath().buildAndRegister(id("frases"));

    private static class Activa {
        Tipo tipo;
        String frase;
        int ticks;
        Vec3 inicio;
    }

    private static final Map<UUID, Activa> ACTIVAS = new HashMap<>();

    @Override
    public void onInitialize() {
        particula("lagrima", LAGRIMA);
        particula("corazon", CORAZON);
        particula("brasa", BRASA);
        particula("estrella", ESTRELLA);
        particula("sombra", SOMBRA);
        for (String n : new String[]{"triste", "carga", "laser", "impacto", "sigma", "furia", "amor",
                "vacio", "consuelo", "clic", "mega"}) {
            SoundEvent s = SoundEvent.createVariableRangeEvent(id(n));
            SONIDOS.put(n, Registry.register(BuiltInRegistries.SOUND_EVENT, id(n), s));
        }

        PayloadTypeRegistry.playC2S().register(Red.Pedido.ID, Red.Pedido.CODEC);
        PayloadTypeRegistry.playS2C().register(Red.Estado.ID, Red.Estado.CODEC);
        ServerPlayNetworking.registerGlobalReceiver(Red.Pedido.ID, (pedido, ctx) -> {
            ServerPlayer p = ctx.player();
            if (pedido.tipo() < 0 || pedido.tipo() >= Tipo.values().length) terminar(p);
            else empezar(p, Tipo.values()[pedido.tipo()]);
        });

        ServerTickEvents.END_SERVER_TICK.register(server -> {
            for (ServerPlayer p : server.getPlayerList().getPlayers()) {
                Activa a = ACTIVAS.get(p.getUUID());
                if (a != null) tick(p, a);
            }
        });
        ServerPlayConnectionEvents.DISCONNECT.register((h, server) -> ACTIVAS.remove(h.getPlayer().getUUID()));
        ServerLifecycleEvents.SERVER_STOPPED.register(server -> {
            ACTIVAS.clear();
        });
        EntityTrackingEvents.START_TRACKING.register((entidad, quien) -> {
            Activa a = ACTIVAS.get(entidad.getUUID());
            if (a != null) {
                ServerPlayNetworking.send(quien, new Red.Estado(entidad.getId(), a.tipo.ordinal(), a.frase));
            }
        });
        // Un golpe corta la proyectada
        ServerLivingEntityEvents.ALLOW_DAMAGE.register((entidad, fuente, cantidad) -> {
            if (entidad instanceof ServerPlayer p) {
                Activa a = ACTIVAS.get(p.getUUID());
                if (a != null && a.tipo != Tipo.ULTRA) terminar(p);
            }
            return true;
        });
        // Consolar a un amigo triste
        UseEntityCallback.EVENT.register((player, level, hand, entity, hit) -> {
            if (!level.isClientSide() && entity instanceof ServerPlayer amigo) {
                Activa a = ACTIVAS.get(amigo.getUUID());
                if (a != null && a.tipo == Tipo.TRISTE) {
                    terminar(amigo);
                    sonar(amigo, "consuelo");
                    amigo.serverLevel().sendParticles(CORAZON, amigo.getX(), amigo.getY() + 1.6, amigo.getZ(),
                            20, 0.5, 0.4, 0.5, 0.02);
                    amigo.sendSystemMessage(Component.literal(player.getName().getString() + " te consoló"));
                    return InteractionResult.SUCCESS;
                }
            }
            return InteractionResult.PASS;
        });

        CommandRegistrationCallback.EVENT.register((dispatcher, registro, entorno) -> dispatcher.register(
                literal("proyectada")
                        .then(literal("agregar").then(argument("frase", StringArgumentType.greedyString())
                                .executes(c -> {
                                    ServerPlayer p = c.getSource().getPlayerOrException();
                                    String frase = StringArgumentType.getString(c, "frase");
                                    List<String> lista = new ArrayList<>(p.getAttachedOrElse(MIAS, List.of()));
                                    if (lista.size() >= 30) lista.remove(0);
                                    lista.add(frase.substring(0, Math.min(80, frase.length())));
                                    p.setAttached(MIAS, List.copyOf(lista));
                                    c.getSource().sendSuccess(() -> Component.literal("Frase guardada"), false);
                                    return 1;
                                })))
                        .then(literal("borrar").executes(c -> {
                            c.getSource().getPlayerOrException().removeAttached(MIAS);
                            c.getSource().sendSuccess(() -> Component.literal("Frases borradas"), false);
                            return 1;
                        }))));
    }

    private static void empezar(ServerPlayer p, Tipo tipo) {
        Activa actual = ACTIVAS.get(p.getUUID());
        if (tipo == Tipo.ULTRA && actual != null && actual.tipo != Tipo.ULTRA) {
            terminar(p);
            actual = null;
        }
        if (p.isSpectator() || p.isPassenger() || p.isSleeping() || actual != null) return;
        Activa a = new Activa();
        a.tipo = tipo;
        a.inicio = p.position();
        a.frase = elegirFrase(p, tipo);
        ACTIVAS.put(p.getUUID(), a);
        avisar(p, tipo.ordinal(), a.frase);
        for (ServerPlayer otro : p.serverLevel().players()) {
            if (otro != p && otro.distanceTo(p) < 48) {
                otro.sendSystemMessage(Component.literal(
                        p.getName().getString() + " se está proyectando: " + a.frase));
            }
        }
        estallido(p, tipo);
        if (tipo == Tipo.FURIA || tipo == Tipo.ULTRA) onda(p);
    }

    private static String elegirFrase(ServerPlayer p, Tipo tipo) {
        var azar = p.getRandom();
        List<String> mias = p.getAttachedOrElse(MIAS, List.of());
        if (!mias.isEmpty() && azar.nextInt(3) == 0) return mias.get(azar.nextInt(mias.size()));
        if (tipo == Tipo.TRISTE && azar.nextBoolean()) {
            if (p.isInWaterOrRain()) return "El cielo también se proyectó.";
            if (p.getMainHandItem().isDamageableItem()) return "Aguanté mil golpes... hasta que me rompí.";
            if (!p.level().getEntitiesOfClass(net.minecraft.world.entity.animal.Wolf.class,
                    p.getBoundingBox().inflate(8)).isEmpty()) return "Él sí se quedó cuando lo llamé.";
        }
        return tipo.frases[azar.nextInt(tipo.frases.length)];
    }

    private static void tick(ServerPlayer p, Activa a) {
        a.ticks++;
        ServerLevel level = p.serverLevel();
        boolean seMovio = a.tipo == Tipo.TRISTE && p.position().distanceToSqr(a.inicio) > 0.3;
        int maximo = a.tipo == Tipo.ULTRA ? 130 : a.tipo == Tipo.LASER ? Integer.MAX_VALUE : a.tipo == Tipo.TRISTE ? 1200 : 240;
        if (!p.isAlive() || p.isSpectator() || seMovio || a.ticks > maximo) {
            terminar(p);
            return;
        }
        switch (a.tipo) {
            case TRISTE -> {
                if (a.ticks % 3 == 0) particulas(level, LAGRIMA, p.getX(), p.getY() + 1.9, p.getZ(), 2, 0.5);
            }
            case LASER -> {
                if (a.ticks > 12) laser(p, a);
            }
            case ULTRA -> {
                particulas(level, ESTRELLA, p.getX(), p.getY() + 1, p.getZ(), 6, 1.6);
                particulas(level, SOMBRA, p.getX(), p.getY() + 0.3, p.getZ(), 3, 1.4);
                if (a.ticks < 40 && a.ticks % 10 == 0) onda(p);
                if (a.ticks >= 40) megaLaser(p, a);
            }
            case SIGMA -> {
                if (a.ticks % 4 == 0) particulas(level, ESTRELLA, p.getX(), p.getY() + 1, p.getZ(), 2, 0.7);
            }
            case FURIA -> {
                particulas(level, BRASA, p.getX(), p.getY() + 0.3, p.getZ(), 4, 0.45);
                if (a.ticks % 40 == 0) onda(p);
            }
            case AMOR -> {
                if (a.ticks % 4 == 0) particulas(level, CORAZON, p.getX(), p.getY() + 1.4, p.getZ(), 2, 0.7);
            }
            case VACIO -> {
                particulas(level, SOMBRA, p.getX(), p.getY() + 0.8, p.getZ(), 3, 0.9);
                p.addEffect(new MobEffectInstance(MobEffects.SLOW_FALLING, 30, 0, false, false, false));
                if (a.ticks % 40 < 12) {
                    p.addEffect(new MobEffectInstance(MobEffects.LEVITATION, 3, 0, false, false, false));
                }
            }
        }
    }

    // Explosión de partículas y rayos decorativos (no dañan ni queman)
    private static void estallido(ServerPlayer p, Tipo tipo) {
        ServerLevel level = p.serverLevel();
        SimpleParticleType chispa = switch (tipo) {
            case TRISTE -> LAGRIMA;
            case AMOR -> CORAZON;
            case FURIA, LASER -> BRASA;
            case SIGMA, ULTRA -> ESTRELLA;
            case VACIO -> SOMBRA;
        };
        level.sendParticles(chispa, p.getX(), p.getY() + 1, p.getZ(), 60, 1.2, 1, 1.2, 0.15);
        level.sendParticles(ParticleTypes.END_ROD, p.getX(), p.getY() + 1, p.getZ(), 30, 0.2, 0.2, 0.2, 0.25);
        if (tipo == Tipo.FURIA || tipo == Tipo.ULTRA || tipo == Tipo.LASER) {
            var rayo = net.minecraft.world.entity.EntityType.LIGHTNING_BOLT.create(level);
            if (rayo != null) {
                rayo.moveTo(p.position());
                rayo.setVisualOnly(true);
                level.addFreshEntity(rayo);
            }
        }
    }

    // Rayo gigante: alcanza 60 bloques y 2,5 de radio
    private static void megaLaser(ServerPlayer p, Activa a) {
        ServerLevel level = p.serverLevel();
        Vec3 desde = p.getEyePosition();
        Vec3 dir = p.getLookAngle();
        HitResult bloque = level.clip(new ClipContext(desde, desde.add(dir.scale(60)),
                ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, p));
        Vec3 fin = bloque.getLocation();
        double largo = fin.distanceTo(desde);
        level.sendParticles(ParticleTypes.EXPLOSION, fin.x, fin.y, fin.z, 1, 0.8, 0.8, 0.8, 0);
        level.sendParticles(ParticleTypes.ELECTRIC_SPARK, fin.x, fin.y, fin.z, 20, 1, 1, 1, 0.6);
        if (a.ticks % 4 != 0) return;
        level.playSound(null, fin.x, fin.y, fin.z, SONIDOS.get("impacto"), SoundSource.PLAYERS, 1.5f, 0.6f);
        for (LivingEntity e : level.getEntitiesOfClass(LivingEntity.class,
                p.getBoundingBox().expandTowards(dir.scale(largo)).inflate(3), e -> e != p && e.isAlive())) {
            Vec3 hacia = e.getBoundingBox().getCenter().subtract(desde);
            double avance = hacia.dot(dir);
            if (avance < 0 || avance > largo + 1 || hacia.subtract(dir.scale(avance)).length() > 2.5) continue;
            if (!(e instanceof Player)) {
                e.hurt(level.damageSources().playerAttack(p), 12f);
                e.igniteForSeconds(4);
            }
            e.push(dir.x * 0.8, 0.25, dir.z * 0.8);
            e.hurtMarked = true;
        }
    }

    private static void particulas(ServerLevel level, SimpleParticleType tipo, double x, double y, double z,
                                   int cantidad, double radio) {
        level.sendParticles(tipo, x, y, z, cantidad, radio, 0.2, radio, 0.01);
    }

    private static void onda(ServerPlayer p) {
        ServerLevel level = p.serverLevel();
        for (int i = 0; i < 48; i++) {
            double a = Math.PI * 2 * i / 48;
            level.sendParticles(BRASA, p.getX() + Math.cos(a) * 2.5, p.getY() + 0.2,
                    p.getZ() + Math.sin(a) * 2.5, 1, 0.1, 0.1, 0.1, 0.05);
        }
        for (LivingEntity e : level.getEntitiesOfClass(LivingEntity.class, p.getBoundingBox().inflate(4),
                e -> e != p && e.isAlive())) {
            Vec3 dir = e.position().subtract(p.position()).multiply(1, 0, 1).normalize();
            e.push(dir.x * 1.1, 0.45, dir.z * 1.1);
            e.hurtMarked = true;
        }
    }

    // Rayo desde los ojos: no rompe bloques y a otros jugadores solo los empuja
    private static void laser(ServerPlayer p, Activa a) {
        ServerLevel level = p.serverLevel();
        Vec3 desde = p.getEyePosition();
        Vec3 hasta = desde.add(p.getLookAngle().scale(30));
        HitResult bloque = level.clip(new ClipContext(desde, hasta,
                ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, p));
        if (bloque.getType() != HitResult.Type.MISS) hasta = bloque.getLocation();
        EntityHitResult golpe = ProjectileUtil.getEntityHitResult(level, p, desde, hasta,
                p.getBoundingBox().expandTowards(hasta.subtract(desde)).inflate(1),
                e -> e instanceof LivingEntity && e.isAlive() && !e.isSpectator());
        if (golpe != null) hasta = golpe.getLocation();

        level.sendParticles(BRASA, hasta.x, hasta.y, hasta.z, 3, 0.1, 0.1, 0.1, 0.08);
        level.sendParticles(ParticleTypes.ELECTRIC_SPARK, hasta.x, hasta.y, hasta.z, 4, 0.1, 0.1, 0.1, 0.2);
        if (a.ticks % 6 != 0) return;
        level.playSound(null, hasta.x, hasta.y, hasta.z, SONIDOS.get("impacto"), SoundSource.PLAYERS, 0.7f, 1f);
        if (golpe != null && golpe.getEntity() instanceof LivingEntity vivo) {
            if (vivo instanceof Player) {
                Vec3 d = p.getLookAngle();
                vivo.push(d.x * 0.5, 0.2, d.z * 0.5);
                vivo.hurtMarked = true;
            } else {
                vivo.hurt(level.damageSources().playerAttack(p), 4f);
                vivo.igniteForSeconds(2);
            }
        }
    }

    static void terminar(ServerPlayer p) {
        Activa a = ACTIVAS.remove(p.getUUID());
        if (a == null) return;
        avisar(p, -1, "");
    }

    private static void avisar(ServerPlayer p, int tipo, String frase) {
        Red.Estado estado = new Red.Estado(p.getId(), tipo, frase);
        ServerPlayNetworking.send(p, estado);
        for (ServerPlayer otro : PlayerLookup.tracking(p)) {
            if (otro != p) ServerPlayNetworking.send(otro, estado);
        }
    }

    private static void sonar(ServerPlayer p, String nombre) {
        p.serverLevel().playSound(null, p.blockPosition(), SONIDOS.get(nombre), SoundSource.PLAYERS, 1f, 1f);
    }

    private static void particula(String nombre, SimpleParticleType tipo) {
        Registry.register(BuiltInRegistries.PARTICLE_TYPE, id(nombre), tipo);
    }

    public static ResourceLocation id(String n) {
        return ResourceLocation.fromNamespaceAndPath("proyectadas", n);
    }
}
