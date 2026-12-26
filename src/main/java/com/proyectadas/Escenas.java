package com.proyectadas;

import net.minecraft.util.Mth;

// Modelos 3D de cada proyectada, en píxeles. Y negativa = arriba, Z negativa = frente.
public class Escenas {
    // Piezas pegadas a la cabeza
    static void cabeza(Pintor p, Tipo tipo, float t, float largo) {
        switch (tipo) {
            case TRISTE -> {
                for (int s = -1; s <= 1; s += 2) {
                    float caida = (t * 0.25f + (s + 1)) % 5;
                    p.luz(s * 2 - 0.5f, -3 + caida, -4.6f, 1, 1.4f, 0.4f, 0x7ec8ff);
                    p.luz(s * 2 - 0.3f, -3.4f, -4.5f, 0.6f, caida + 0.4f, 0.2f, 0x4f9cf0);
                }
            }
            case LASER -> {
                float pulso = 1 + Mth.sin(t * 1.3f) * 0.2f;
                for (int s = -1; s <= 1; s += 2) {
                    float x = s * 2;
                    p.luz(x - 1, -4.6f, -4.5f, 2, 1.2f, 0.4f, 0xffffff);
                    p.luz(x - 2.4f * pulso, -4.2f, -4.8f, 4.8f * pulso, 0.4f, 0.2f, 0xff2a1a);
                    p.luz(x - 0.2f, -4 - 2 * pulso, -4.8f, 0.4f, 4 * pulso, 0.2f, 0xff2a1a);
                    if (largo > 0) rayo(p, x, -4, -5, -largo * 16, t);
                }
            }
            case SIGMA -> {
                float baja = Math.min(1, t / 25f);
                float y = -11 + 6.6f * baja * baja;
                for (int s = -1; s <= 1; s += 2) {
                    p.caja(s * 2.3f - 1.9f, y - 0.4f, -5, 3.8f, 0.5f, 0.6f, 0xd9a830);
                    p.caja(s * 2.3f - 1.7f, y, -4.9f, 3.4f, 1.8f, 0.5f, 0x15151c);
                    p.caja(s * 2.3f - 1, y + 1.8f, -4.9f, 2, 0.6f, 0.5f, 0x15151c);
                    p.luz(s * 2.3f - 1.2f, y + 0.3f, -5.1f, 0.8f, 0.4f, 0.1f, 0xffffff);
                    p.caja(s * 4.3f - 0.3f, y, -4.6f, 0.6f, 0.5f, 5, 0xd9a830);
                }
                p.caja(-0.8f, y, -5, 1.6f, 0.4f, 0.5f, 0xd9a830);
            }
            case FURIA -> {
                for (int s = -1; s <= 1; s += 2) {
                    p.luz(s * 2 - 1, -4.4f, -4.4f, 2, 1, 0.3f, 0xff5a10);
                    p.abrir(s * 2, -5.6f, -4.6f);
                    p.girarZ(-s * 0.4f);
                    p.caja(-1.6f, -0.4f, 0, 3.2f, 0.8f, 0.6f, 0x2a0d08);
                    p.cerrar();
                }
                float e = 1 + Math.max(0, Mth.sin(t * 0.5f)) * 0.3f;
                p.abrir(3, -8.5f, -4.8f);
                for (int i = 0; i < 4; i++) {
                    p.girarZ(Mth.HALF_PI);
                    p.luz(0.5f * e, 0.5f * e, 0, 1.6f * e, 0.6f, 0.4f, 0xff1530);
                    p.luz(0.5f * e, 1.1f * e, 0, 0.6f, 1.2f * e, 0.4f, 0xff1530);
                }
                p.cerrar();
            }
            case AMOR -> {
                float e = 1 + Math.max(0, Mth.sin(t * 0.6f)) * 0.35f;
                for (int s = -1; s <= 1; s += 2) corazon(p, s * 2, -4, -4.9f, 0.5f * e, true);
            }
            case ULTRA -> {
                for (int s = -1; s <= 1; s += 2) {
                    p.luz(s * 2 - 1.2f, -4.8f, -4.5f, 2.4f, 1.6f, 0.4f, 0xffffff);
                    p.luz(s * 2 - 5, -4.2f, -4.8f, 10, 0.4f, 0.2f, 0x40e8ff);
                }
                if (largo > 0) {
                    megaRayo(p, 0, -4, -7, -largo * 16, t);
                } else {
                    esfera(p, 0, -4, -12, 1 + Math.min(t, 40) / 7f, t);
                }
            }
            case VACIO -> {
                for (int s = -1; s <= 1; s += 2) {
                    p.luz(s * 2 - 1, -4.5f, -4.4f, 2, 1.4f, 0.3f, 0xd8c0ff);
                }
            }
        }
    }

    // Piezas alrededor del cuerpo
    static void entorno(Pintor p, Tipo tipo, float t) {
        epico(p, tipo, t);
        switch (tipo) {
            case ULTRA -> {
                for (int i = 0; i < 3; i++) anillo(p, 23 - (t * 1.2f + i * 14) % 42, 14, t * 0.2f + i, 28, 0x40e8ff);
                for (int i = 0; i < 18; i++) {
                    float alto = 14 + 14 * Math.abs(Mth.sin(t * 0.4f + i * 1.3f));
                    orbitar(p, i * Mth.TWO_PI / 18 - t * 0.04f, 11 + i % 3, 24);
                    p.luz(-1, -alto, -0.4f, 2, alto, 0.8f, i % 2 == 0 ? 0x2080ff : 0x40e8ff);
                    p.luz(-0.4f, -alto - 5, -0.2f, 0.8f, 5, 0.4f, 0xffffff);
                    p.cerrar();
                }
            }
            case TRISTE -> {
                nube(p, t);
                orbitar(p, t * 0.03f, 13, 10);
                rosa(p, t);
                p.cerrar();
            }
            case LASER -> anillo(p, 23, 11 + Mth.sin(t * 0.4f), t * 0.15f, 24, 0xff3420);
            case SIGMA -> {
                anillo(p, 23.5f, 12, t * 0.03f, 32, 0xffc93c);
                for (int i = 0; i < 4; i++) {
                    orbitar(p, t * 0.04f + i * Mth.HALF_PI, 15, 4 + Mth.sin(t * 0.08f + i) * 3);
                    p.girarZ(0.78f);
                    p.caja(-1.6f, -1.6f, -0.4f, 3.2f, 3.2f, 0.8f, 0xc99520);
                    p.luz(-0.7f, -0.7f, -0.7f, 1.4f, 1.4f, 1.4f, 0xfff0a0);
                    p.cerrar();
                }
            }
            case FURIA -> {
                for (int i = 0; i < 14; i++) {
                    float alto = 8 + 7 * Math.abs(Mth.sin(t * 0.35f + i * 1.7f));
                    orbitar(p, i * Mth.TWO_PI / 14 + t * 0.02f, 9 + (i % 2), 24);
                    p.luz(-1.3f, -alto * 0.5f, -0.5f, 2.6f, alto * 0.5f, 1, 0xe02010);
                    p.luz(-0.9f, -alto * 0.8f, -0.4f, 1.8f, alto * 0.3f, 0.8f, 0xff7a10);
                    p.luz(-0.4f, -alto, -0.3f, 0.8f, alto * 0.2f, 0.6f, 0xffe040);
                    p.cerrar();
                }
                anillo(p, 23.5f, 10, -t * 0.08f, 20, 0xff6a10);
            }
            case AMOR -> {
                for (int i = 0; i < 6; i++) {
                    orbitar(p, t * 0.07f + i * Mth.TWO_PI / 6, 13, 6 + Mth.sin(t * 0.12f + i * 2) * 8);
                    corazon(p, 0, 0, 0, 0.8f, false);
                    p.cerrar();
                }
                anillo(p, 23.5f, 11, t * 0.05f, 24, 0xff70b0);
            }
            case VACIO -> {
                for (int i = 0; i < 10; i++) {
                    orbitar(p, t * (0.02f + i % 3 * 0.01f) + i * 0.63f, 12 + i % 4 * 2,
                            -6 + i * 3 + Mth.sin(t * 0.06f + i) * 2);
                    p.girarX(t * 0.05f + i);
                    p.girarZ(t * 0.04f);
                    p.caja(-1.2f, -1.2f, -1.2f, 2.4f, 2.4f, 2.4f, 0x1c1030);
                    p.luz(-0.4f, -1.5f, -0.4f, 0.8f, 3, 0.8f, 0xa060ff);
                    p.cerrar();
                }
                anillo(p, 26, 13, t * 0.06f, 30, 0x8a40ff);
                anillo(p, 8, 16, -t * 0.04f, 36, 0x5030c0);
            }
        }
    }

    // Destello de entrada, círculo mágico en el suelo y extras propios
    private static void epico(Pintor p, Tipo tipo, float t) {
        int c = tipo.color;
        if (t < 24) {
            anillo(p, 23, 4 + t * 2.2f, t * 0.1f, 40, 0xffffff);
            anillo(p, 22, 2 + t * 1.6f, -t * 0.1f, 32, c);
            float g = 9 * (1 - t / 24);
            p.luz(-g / 2, -90, -g / 2, g, 114, g, c);
        }
        anillo(p, 23.7f, 17, t * 0.05f, 36, c);
        anillo(p, 23.7f, 8, -t * 0.09f, 20, c);
        for (int i = 0; i < 8; i++) {
            orbitar(p, t * 0.05f + i * Mth.TWO_PI / 8, 12.5f, 23.7f);
            p.luz(-0.3f, -0.2f, -4, 0.6f, 0.4f, 8, c);
            p.cerrar();
        }
        // Aureola de cuchillas detrás de la espalda
        if (tipo == Tipo.SIGMA || tipo == Tipo.ULTRA || tipo == Tipo.LASER) {
            p.abrir(0, -2, 7);
            p.girarZ(t * 0.04f);
            for (int i = 0; i < 12; i++) {
                p.girarZ(Mth.TWO_PI / 12);
                float largo = 8 + (i % 2) * 6 + Mth.sin(t * 0.3f + i) * 2;
                p.luz(-0.5f, -12 - largo, 0, 1, largo, 0.5f, c);
                p.luz(-1.2f, -12, 0, 2.4f, 2, 0.6f, 0xffffff);
            }
            p.cerrar();
        }
        if (tipo == Tipo.AMOR) {
            corazon(p, 0, -3, 9, 3 + Math.max(0, Mth.sin(t * 0.4f)) * 0.5f, true);
        }
        if (tipo == Tipo.VACIO) {
            p.abrir(0, -8, 10);
            p.caja(-7, -7, 0, 14, 14, 0.5f, 0x05020c);
            for (int i = 0; i < 36; i++) {
                p.abrir(0, 0, 0);
                p.girarZ(i * Mth.TWO_PI / 36 + t * 0.12f);
                p.luz(-0.8f, -11 - i % 3, -0.5f, 1.6f, 3, 0.6f, i % 2 == 0 ? 0xc080ff : 0x6030d0);
                p.cerrar();
            }
            p.cerrar();
        }
        // Piedras que levitan y relámpagos
        if (tipo == Tipo.FURIA || tipo == Tipo.ULTRA) {
            for (int i = 0; i < 10; i++) {
                float sube = (t * 0.7f + i * 9) % 40;
                orbitar(p, i * 0.9f, 15 + i % 4 * 3, 23 - sube);
                p.girarX(t * 0.1f + i);
                p.caja(-1.4f, -1.2f, -1.3f, 2.8f, 2.4f, 2.6f, 0x5a4a42);
                p.cerrar();
                if ((int) (t / 3 + i) % 5 == 0) {
                    orbitar(p, i * 1.7f + t, 13, 4);
                    for (int k = 0; k < 5; k++) p.luz(k % 2 * 2 - 1, -14 + k * 5, 0, 0.6f, 5.5f, 0.6f, 0xffffff);
                    p.cerrar();
                }
            }
        }
        // Columnas de luz de la tristeza
        if (tipo == Tipo.TRISTE) {
            for (int i = 0; i < 6; i++) {
                orbitar(p, i * Mth.TWO_PI / 6 - t * 0.01f, 18, 23);
                float alto = 20 + 6 * Mth.sin(t * 0.05f + i);
                p.luz(-0.2f, -alto, -0.2f, 0.4f, alto, 0.4f, 0x4f7fd0);
                p.cerrar();
            }
        }
    }

    // Esfera de energía que se carga delante de la cara
    private static void esfera(Pintor p, float x, float y, float z, float r, float t) {
        p.abrir(x, y, z);
        p.girarZ(t * 0.3f);
        p.luz(-r / 2, -r / 2, -r / 2, r, r, r, 0xffffff);
        for (int i = 0; i < 3; i++) {
            p.girarX(0.6f);
            p.girarY(0.6f + t * 0.1f);
            float l = r * 1.3f;
            p.luz(-l / 2, -l / 2, -l / 2, l, l, l, 0x2080ff);
        }
        p.cerrar();
    }

    static void megaRayo(Pintor p, float x, float y, float z0, float largo, float t) {
        // z0 es el inicio; "largo" es el final y puede ser negativo (hacia el frente del modelo)
        float signo = largo < 0 ? -1 : 1;
        float total = Math.abs(largo - z0);
        float inicio = signo < 0 ? z0 - total : z0;
        float g = 1 + Mth.sin(t * 2.4f) * 0.1f;
        p.luz(x - 7 * g, y - 7 * g, inicio, 14 * g, 14 * g, total, 0xffffff);
        p.luz(x - 12 * g, y - 1.5f, inicio, 24 * g, 3, total, 0x40e8ff);
        p.luz(x - 1.5f, y - 12 * g, inicio, 3, 24 * g, total, 0x40e8ff);
        for (int i = 0; i < 24; i++) {
            float d = (i * 34 + t * 18) % Math.max(34, total);
            float z = z0 + signo * d;
            p.abrir(x, y, z);
            p.girarZ(t * 0.4f + i);
            for (int k = 0; k < 4; k++) {
                p.girarZ(Mth.HALF_PI);
                p.luz(-6, -18 - i % 3, -1, 12, 2.5f, 2, i % 2 == 0 ? 0x2080ff : 0x80ffff);
            }
            p.cerrar();
        }
        esfera(p, x, y, z0, 17 * g, t);
    }

    // Rayo doble: núcleo blanco, envoltura roja y chispas en espiral
    static void rayo(Pintor p, float x, float y, float z0, float z1, float t) {
        float largo = z0 - z1;
        if (largo <= 0) return;
        float g = 1 + Mth.sin(t * 2.1f) * 0.15f;
        p.luz(x - 0.3f, y - 0.3f, z1, 0.6f, 0.6f, largo, 0xffffff);
        p.luz(x - 0.7f * g, y - 0.7f * g, z1, 1.4f * g, 1.4f * g, largo, 0xff2010);
        int tramos = Math.min(40, (int) (largo / 10));
        for (int i = 0; i < tramos; i++) {
            float z = z0 - (i * 10 + (t * 6) % 10);
            float a = i * 1.9f + t;
            p.luz(x + Mth.cos(a) * 1.5f, y + Mth.sin(a) * 1.5f, z, 0.5f, 0.5f, 1.6f, 0xffb030);
        }
    }

    private static void orbitar(Pintor p, float angulo, float radio, float y) {
        p.abrir(Mth.cos(angulo) * radio, y, Mth.sin(angulo) * radio);
        p.girarY(-angulo + Mth.HALF_PI);
    }

    private static void anillo(Pintor p, float y, float radio, float giro, int partes, int color) {
        for (int i = 0; i < partes; i++) {
            if (i % 4 == 3) continue;
            orbitar(p, giro + i * Mth.TWO_PI / partes, radio, y);
            p.luz(-radio * 3.0f / partes, -0.3f, -0.4f, radio * 6.0f / partes, 0.5f, 0.8f, color);
            p.cerrar();
        }
    }

    private static final String[] CORAZON = {".bb.bb.", "bcabaab", "baaaaab", ".baaab.", "..bab..", "...b..."};

    private static void corazon(Pintor p, float x, float y, float z, float lado, boolean plano) {
        for (int f = 0; f < CORAZON.length; f++) {
            for (int c = 0; c < 7; c++) {
                char k = CORAZON[f].charAt(c);
                if (k == '.') continue;
                int color = k == 'a' ? 0xff5a9e : k == 'b' ? 0xc4185c : 0xffffff;
                float grosor = k == 'b' || plano ? lado : lado * 2;
                p.luz(x + (c - 3.5f) * lado, y + (f - 3) * lado, z - grosor / 2, lado, lado, grosor, color);
            }
        }
    }

    private static void nube(Pintor p, float t) {
        p.abrir(0, -20 + Mth.sin(t * 0.08f), 0);
        float[][] m = {{-8, -2, -5, 16, 5, 10, 0x6b7488}, {-5, -6, -4, 8, 5, 8, 0x848da3},
                {2, -4.5f, -3.5f, 6, 3, 7, 0x7a8398}, {-11, 0, -3, 4, 3, 6, 0x565e72},
                {7, -0.5f, -3.5f, 4.5f, 3.5f, 7, 0x596177}, {-6, 2.6f, -4, 12, 1.4f, 8, 0x444b5e}};
        for (float[] b : m) p.caja(b[0], b[1], b[2], b[3], b[4], b[5], (int) b[6]);
        for (int i = 0; i < 9; i++) {
            float cae = (t * 0.9f + i * 7) % 18;
            p.luz(-8 + (i * 5) % 16, 5 + cae, -4 + (i * 3) % 8, 0.4f, 2, 0.4f, 0x8fc4ff);
        }
        if (t % 80 < 5) {
            p.luz(1, 4, -1, 1.2f, 4, 1, 0xfff27a);
            p.luz(-0.4f, 7.4f, -1, 1.2f, 4, 1, 0xffffff);
        }
        p.cerrar();
    }

    private static void rosa(Pintor p, float t) {
        p.girarZ(Mth.sin(t * 0.09f) * 0.25f);
        p.caja(-0.3f, 0, -0.3f, 0.6f, 7, 0.6f, 0x3d6b2e);
        p.caja(0.3f, 2.5f, -0.2f, 2.2f, 0.9f, 0.4f, 0x4f8a3a);
        p.caja(-1.6f, -2, -1.6f, 3.2f, 2, 3.2f, 0x8e1230);
        p.caja(-1.1f, -3, -1.1f, 2.2f, 1.2f, 2.2f, 0xc01c46);
        p.luz(-0.5f, -3.4f, -0.5f, 1, 0.6f, 1, 0xff5070);
        float cae = (t * 0.2f) % 12;
        p.caja(1.5f + Mth.sin(t * 0.2f), cae, 0, 1.2f, 0.3f, 1, 0xb01c40);
    }
}
