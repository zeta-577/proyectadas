package com.proyectadas;

import com.mojang.blaze3d.platform.InputConstants;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import java.util.HashMap;
import java.util.Map;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.client.particle.v1.ParticleFactoryRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.fabricmc.fabric.api.client.rendering.v1.LivingEntityFeatureRendererRegistrationCallback;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderEvents;
import net.minecraft.client.CameraType;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.entity.player.PlayerRenderer;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import org.lwjgl.glfw.GLFW;

public class ProyectadasCliente implements ClientModInitializer {
    static class Estado {
        Tipo tipo;
        String frase;
        float inicio;
    }

    static final Map<Integer, Estado> ESTADOS = new HashMap<>();
    static Tipo elegido = Tipo.TRISTE;
    private static int reloj = 0;
    private CameraType camaraAntes;
    private boolean sostenida = false;

    static float ahora() {
        return reloj + Minecraft.getInstance().getTimer().getGameTimeDeltaPartialTick(false);
    }

    @Override
    public void onInitializeClient() {
        particula(ProyectadasMod.LAGRIMA, -0.09f, 0.11f);
        particula(ProyectadasMod.CORAZON, 0.04f, 0.16f);
        particula(ProyectadasMod.BRASA, 0.07f, 0.14f);
        particula(ProyectadasMod.ESTRELLA, 0.02f, 0.13f);
        particula(ProyectadasMod.SOMBRA, 0.015f, 0.17f);

        KeyMapping usar = tecla("key.proyectadas.usar", GLFW.GLFW_KEY_R);
        KeyMapping ultra = tecla("key.proyectadas.ultra", GLFW.GLFW_KEY_V);
        KeyMapping rueda = tecla("key.proyectadas.rueda", GLFW.GLFW_KEY_G);

        ClientPlayNetworking.registerGlobalReceiver(Red.Estado.ID, (dato, ctx) -> recibir(ctx.client(), dato));
        ClientPlayConnectionEvents.DISCONNECT.register((h, mc) -> {
            ESTADOS.clear();
            camaraAntes = null;
        });

        ClientTickEvents.END_CLIENT_TICK.register(mc -> {
            if (!mc.isPaused()) reloj++;
            if (mc.player == null) return;
            while (rueda.consumeClick()) {
                if (mc.screen == null) mc.setScreen(new Rueda());
            }
            Estado mio = ESTADOS.get(mc.player.getId());
            while (ultra.consumeClick()) {
                sostenida = false;
                ClientPlayNetworking.send(new Red.Pedido(Tipo.ULTRA.ordinal()));
            }
            while (usar.consumeClick()) {
                if (mio != null) {
                    ClientPlayNetworking.send(new Red.Pedido(-1));
                } else {
                    ClientPlayNetworking.send(new Red.Pedido(elegido.ordinal()));
                    sostenida = elegido == Tipo.LASER;
                }
            }
            // El láser dura mientras se mantiene la tecla
            if (sostenida && !usar.isDown()) {
                sostenida = false;
                ClientPlayNetworking.send(new Red.Pedido(-1));
            }
        });

        HudRenderCallback.EVENT.register((g, delta) -> hud(g));
        LivingEntityFeatureRendererRegistrationCallback.EVENT.register((tipo, render, ayuda, ctx) -> {
            if (render instanceof PlayerRenderer jugador) ayuda.register(new Capa(jugador));
        });

        // Rayos en primera persona
        WorldRenderEvents.AFTER_ENTITIES.register(ctx -> {
            Minecraft mc = Minecraft.getInstance();
            if (mc.player == null || !mc.options.getCameraType().isFirstPerson()) return;
            Estado e = ESTADOS.get(mc.player.getId());
            if (e == null || !disparando(e)
                    || ctx.matrixStack() == null || ctx.consumers() == null) return;
            PoseStack pose = ctx.matrixStack();
            pose.pushPose();
            pose.mulPose(Axis.YP.rotationDegrees(-ctx.camera().getYRot()));
            pose.mulPose(Axis.XP.rotationDegrees(ctx.camera().getXRot()));
            Pintor p = new Pintor(pose, ctx.consumers(), 0xF000F0);
            float fin = largo(mc.player, e.tipo == Tipo.ULTRA ? 60 : 30) * 16;
            if (e.tipo == Tipo.ULTRA) {
                Escenas.megaRayo(p, 0, -18, 14, fin, ahora());
                pose.popPose();
                return;
            }
            // Aquí Z positiva es hacia adelante
            for (int s = -1; s <= 1; s += 2) {
                p.luz(s * 3 - 0.2f, -3.4f, 8, 0.4f, 0.4f, fin - 8, 0xffffff);
                p.luz(s * 3 - 0.6f, -3.8f, 8, 1.2f, 1.2f, fin - 8, 0xff2010);
            }
            pose.popPose();
        });
    }

    private static KeyMapping tecla(String nombre, int codigo) {
        return KeyBindingHelper.registerKeyBinding(new KeyMapping(
                nombre, InputConstants.Type.KEYSYM, codigo, "category.proyectadas"));
    }

    private static void particula(SimpleParticleType tipo, float subida, float tamano) {
        ParticleFactoryRegistry.getInstance().register(tipo, sprites ->
                (opciones, level, x, y, z, vx, vy, vz) -> new Brillito(level, x, y, z, sprites, subida, tamano));
    }

    private void recibir(Minecraft mc, Red.Estado dato) {
        boolean mio = mc.player != null && dato.entidad() == mc.player.getId();
        if (dato.tipo() < 0) {
            ESTADOS.remove(dato.entidad());
            if (mio && camaraAntes != null) {
                mc.options.setCameraType(camaraAntes);
                camaraAntes = null;
            }
            return;
        }
        Estado e = new Estado();
        e.tipo = Tipo.values()[dato.tipo()];
        e.frase = dato.frase();
        e.inicio = ahora();
        ESTADOS.put(dato.entidad(), e);

        Entity quien = mc.level == null ? null : mc.level.getEntity(dato.entidad());
        if (quien == null) return;
        String sonido = switch (e.tipo) {
            case TRISTE -> "triste";
            case LASER -> "laser";
            case SIGMA -> "sigma";
            case FURIA -> "furia";
            case AMOR -> "amor";
            case VACIO -> "vacio";
            case ULTRA -> "mega";
        };
        if (e.tipo == Tipo.LASER || e.tipo == Tipo.ULTRA) {
            mc.level.playLocalSound(quien.getX(), quien.getEyeY(), quien.getZ(),
                    ProyectadasMod.SONIDOS.get("carga"), net.minecraft.sounds.SoundSource.PLAYERS, 1f, 1.4f, false);
        }
        mc.getSoundManager().play(new SonidoLoop(ProyectadasMod.SONIDOS.get(sonido), quien, e, 0));
        // Cambia a vista frontal para verte bien (el láser se queda en primera persona)
        if (mio && e.tipo != Tipo.LASER && mc.options.getCameraType().isFirstPerson()) {
            camaraAntes = mc.options.getCameraType();
            mc.options.setCameraType(e.tipo == Tipo.ULTRA
                    ? CameraType.THIRD_PERSON_BACK : CameraType.THIRD_PERSON_FRONT);
        }
    }

    static boolean disparando(Estado e) {
        float t = ahora() - e.inicio;
        return e.tipo == Tipo.LASER && t > 12 || e.tipo == Tipo.ULTRA && t > 40;
    }

    static float largo(Entity quien, double alcance) {
        float parcial = Minecraft.getInstance().getTimer().getGameTimeDeltaPartialTick(false);
        Vec3 desde = quien.getEyePosition(parcial);
        Vec3 hasta = desde.add(quien.getViewVector(parcial).scale(alcance));
        HitResult golpe = quien.level().clip(new ClipContext(desde, hasta,
                ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, quien));
        return (float) golpe.getLocation().distanceTo(desde);
    }

    // Filtro de color, franjas de cine y la frase escribiéndose
    private static void hud(GuiGraphics g) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null) return;
        Estado e = ESTADOS.get(mc.player.getId());
        if (e == null) return;
        float t = ahora() - e.inicio;
        float k = Math.min(1, t / 14f);
        int w = g.guiWidth(), h = g.guiHeight();

        int filtro = e.tipo == Tipo.TRISTE ? 0x505868 : e.tipo.color;
        int fuerza = e.tipo == Tipo.TRISTE ? 90 : 35;
        g.fill(0, 0, w, h, ((int) (fuerza * k) << 24) | filtro);
        int pulso = (int) (8 + 6 * Math.sin(t * 0.2f));
        for (int i = 0; i < 14; i++) {
            int color = ((int) (pulso * k) << 24) | (e.tipo == Tipo.TRISTE ? 0 : e.tipo.color);
            int borde = (i + 1) * 3;
            g.fill(0, 0, borde, h, color);
            g.fill(w - borde, 0, w, h, color);
            g.fill(0, 0, w, borde, color);
            g.fill(0, h - borde, w, h, color);
        }
        int franja = (int) (h * 0.11f * k);
        g.fill(0, 0, w, franja, 0xFF000000);
        g.fill(0, h - franja, w, h, 0xFF000000);

        String texto = e.frase.substring(0, Math.min(e.frase.length(), (int) (t * 0.9f)));
        int tiembla = e.tipo == Tipo.FURIA ? (int) (Math.sin(t * 4) * 2) : 0;
        float escala = Math.min(1.6f, (w - 20f) / Math.max(1, mc.font.width(e.frase)));
        g.pose().pushPose();
        g.pose().translate(w / 2f + tiembla, h - franja - 34, 0);
        g.pose().scale(escala, escala, 1);
        g.drawCenteredString(mc.font, texto, 0, 0, 0xFFFFFF);
        g.pose().popPose();
    }

    static void clic() {
        Minecraft.getInstance().getSoundManager().play(
                SimpleSoundInstance.forUI(ProyectadasMod.SONIDOS.get("clic"), 1f));
    }

    static class Capa extends RenderLayer<AbstractClientPlayer, PlayerModel<AbstractClientPlayer>> {
        Capa(RenderLayerParent<AbstractClientPlayer, PlayerModel<AbstractClientPlayer>> padre) {
            super(padre);
        }

        @Override
        public void render(PoseStack pose, MultiBufferSource buffers, int luz, AbstractClientPlayer jugador,
                           float paso, float fuerza, float parcial, float edad, float giro, float inclinacion) {
            Estado e = ESTADOS.get(jugador.getId());
            if (e == null || jugador.isInvisible()) return;
            float t = ahora() - e.inicio;
            Pintor p = new Pintor(pose, buffers, luz);

            pose.pushPose();
            getParentModel().head.translateAndRotate(pose);
            float largo = disparando(e) ? ProyectadasCliente.largo(jugador, e.tipo == Tipo.ULTRA ? 60 : 30) : 0;
            Escenas.cabeza(p, e.tipo, t, largo);
            pose.popPose();

            // El entorno aparece creciendo
            float k = Math.min(1, t / 10f);
            pose.pushPose();
            pose.scale(k, 1, k);
            Escenas.entorno(p, e.tipo, t);
            pose.popPose();
        }
    }
}
