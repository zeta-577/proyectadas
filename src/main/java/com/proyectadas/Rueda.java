package com.proyectadas;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;

// Rueda para elegir el tipo de proyectada
public class Rueda extends Screen {
    private int apuntado = -1;
    private int ticks = 0;

    public Rueda() {
        super(Component.literal("Elegí tu proyectada"));
    }

    @Override
    public void tick() {
        ticks++;
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float parcial) {
        super.render(g, mouseX, mouseY, parcial);
        float t = ticks + parcial;
        float abre = Math.min(1, t / 5f);
        int cx = width / 2, cy = height / 2;
        float radio = Math.min(90, height / 3f) * abre;
        g.drawCenteredString(font, title, cx, 16, 0xFFFFFF);

        int nuevo = -1;
        Tipo[] tipos = java.util.Arrays.copyOf(Tipo.values(), Tipo.ULTRA.ordinal());
        for (int i = 0; i < tipos.length; i++) {
            float a = -Mth.HALF_PI + i * Mth.TWO_PI / tipos.length;
            int x = cx + (int) (Mth.cos(a) * radio);
            int y = cy + (int) (Mth.sin(a) * radio);
            boolean encima = Math.abs(mouseX - x) < 36 && Math.abs(mouseY - y) < 14;
            if (encima) nuevo = i;
            int crece = encima ? 3 : 0;
            int brillo = tipos[i] == ProyectadasCliente.elegido ? (int) (200 + 55 * Math.sin(t * 0.3f)) : 90;
            g.fill(x - 38 - crece, y - 16 - crece, x + 38 + crece, y + 16 + crece,
                    (brillo << 24) | tipos[i].color);
            g.fill(x - 35 - crece, y - 13 - crece, x + 35 + crece, y + 13 + crece, 0xE0101018);
            g.drawCenteredString(font, tipos[i].nombre, x, y - 4, encima ? tipos[i].color : 0xFFFFFF);
        }
        if (nuevo != apuntado) {
            apuntado = nuevo;
            if (nuevo >= 0) ProyectadasCliente.clic();
        }
    }

    @Override
    public boolean mouseClicked(double x, double y, int boton) {
        if (apuntado >= 0) {
            ProyectadasCliente.elegido = Tipo.values()[apuntado];
            ProyectadasCliente.clic();
            onClose();
            return true;
        }
        return super.mouseClicked(x, y, boton);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
