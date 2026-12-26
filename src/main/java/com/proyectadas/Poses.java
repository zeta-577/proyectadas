package com.proyectadas;

import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;

// Animaciones del cuerpo, con entrada suave
public class Poses {
    public static void aplicar(PlayerModel<?> m, Entity quien, float edad) {
        ProyectadasCliente.Estado e = ProyectadasCliente.ESTADOS.get(quien.getId());
        if (e == null) return;
        float k = Mth.clamp((ProyectadasCliente.ahora() - e.inicio) / 12f, 0, 1);
        k = k * k * (3 - 2 * k);
        float respira = Mth.sin(edad * 0.09f);

        switch (e.tipo) {
            case TRISTE -> {
                float baja = 10 * k;
                for (ModelPart p : new ModelPart[]{m.head, m.body, m.leftArm, m.rightArm, m.leftLeg, m.rightLeg}) {
                    p.y += baja;
                }
                mezclar(m.rightLeg, -1.5f, 0.15f, 0, k);
                mezclar(m.leftLeg, -1.5f, -0.15f, 0, k);
                mezclar(m.rightArm, -0.7f + respira * 0.04f, -0.3f, 0, k);
                mezclar(m.leftArm, -0.7f + respira * 0.04f, 0.3f, 0, k);
                m.head.xRot = Mth.lerp(k, m.head.xRot, 0.55f + respira * 0.05f);
                m.head.zRot = 0.12f * k;
            }
            case LASER -> {
                mezclar(m.rightArm, 0.3f, 0, 0.35f, k);
                mezclar(m.leftArm, 0.3f, 0, -0.35f, k);
                m.head.zRot = Mth.sin(edad * 2.7f) * 0.03f;
            }
            case ULTRA -> {
                float tiembla = Mth.sin(edad * 3.6f) * 0.05f;
                mezclar(m.rightArm, 0.45f + tiembla, 0, 0.9f, k);
                mezclar(m.leftArm, 0.45f - tiembla, 0, -0.9f, k);
                mezclar(m.rightLeg, 0, 0, 0.25f, k);
                mezclar(m.leftLeg, 0, 0, -0.25f, k);
                m.head.zRot = tiembla;
            }
            case SIGMA -> {
                mezclar(m.rightArm, -0.9f, -0.75f, 0, k);
                mezclar(m.leftArm, -0.75f, 0.75f, 0, k);
                m.head.xRot = Mth.lerp(k, m.head.xRot, -0.15f);
            }
            case FURIA -> {
                float tiembla = Mth.sin(edad * 3.3f) * 0.06f;
                mezclar(m.rightArm, -0.3f + tiembla, 0, 0.7f, k);
                mezclar(m.leftArm, -0.3f - tiembla, 0, -0.7f, k);
                mezclar(m.rightLeg, 0, 0, 0.2f, k);
                mezclar(m.leftLeg, 0, 0, -0.2f, k);
                m.head.yRot += tiembla;
                m.body.yRot += tiembla * 0.5f;
            }
            case AMOR -> {
                mezclar(m.rightArm, -1.3f, -0.6f + respira * 0.1f, 0, k);
                mezclar(m.leftArm, -1.3f, 0.6f - respira * 0.1f, 0, k);
                m.head.zRot = Mth.sin(edad * 0.15f) * 0.25f * k;
            }
            case VACIO -> {
                mezclar(m.rightArm, respira * 0.15f, 0, 1.35f, k);
                mezclar(m.leftArm, -respira * 0.15f, 0, -1.35f, k);
                mezclar(m.rightLeg, 0.2f, 0, 0.08f, k);
                mezclar(m.leftLeg, 0.45f, 0, -0.08f, k);
                m.head.xRot = Mth.lerp(k, m.head.xRot, -0.5f);
            }
        }
        m.hat.copyFrom(m.head);
        m.jacket.copyFrom(m.body);
        m.leftSleeve.copyFrom(m.leftArm);
        m.rightSleeve.copyFrom(m.rightArm);
        m.leftPants.copyFrom(m.leftLeg);
        m.rightPants.copyFrom(m.rightLeg);
    }

    private static void mezclar(ModelPart p, float x, float y, float z, float k) {
        p.xRot = Mth.lerp(k, p.xRot, x);
        p.yRot = Mth.lerp(k, p.yRot, y);
        p.zRot = Mth.lerp(k, p.zRot, z);
    }

    public static float zoom(Entity quien) {
        ProyectadasCliente.Estado e = ProyectadasCliente.ESTADOS.get(quien.getId());
        if (e == null) return 1;
        float k = Mth.clamp((ProyectadasCliente.ahora() - e.inicio) / 20f, 0, 1);
        return switch (e.tipo) {
            case LASER, SIGMA -> 1 - 0.25f * k;
            case FURIA -> 1 + 0.08f * k + Mth.sin(ProyectadasCliente.ahora() * 2.5f) * 0.025f;
            case VACIO -> 1 + 0.15f * k;
            case ULTRA -> ProyectadasCliente.ahora() - e.inicio < 40
                    ? 1 - 0.3f * k : 1.2f + Mth.sin(ProyectadasCliente.ahora() * 2.8f) * 0.03f;
            default -> 1 - 0.1f * k;
        };
    }
}
