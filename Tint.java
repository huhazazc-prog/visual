package com.clientname;

import net.minecraft.client.render.VertexConsumer;

public class Tint implements VertexConsumer {
    private final VertexConsumer d;
    private final int c;
    public Tint(VertexConsumer d, int c) { this.d = d; this.c = c; }

    public static int current() {
        if (ClientName.effect == 1)
            return java.awt.Color.HSBtoRGB(System.currentTimeMillis() % 3000 / 3000F, 0.7F, 1F);
        return ClickGui.COLORS[ClientName.color];
    }

    @Override public VertexConsumer vertex(double x, double y, double z) { d.vertex(x, y, z); return this; }
    @Override public VertexConsumer color(int r, int g, int b, int a) {
        d.color(r * (c >> 16 & 255) / 255, g * (c >> 8 & 255) / 255, b * (c & 255) / 255, a); return this;
    }
    @Override public VertexConsumer texture(float u, float v) { d.texture(u, v); return this; }
    @Override public VertexConsumer overlay(int u, int v) { d.overlay(u, v); return this; }
    @Override public VertexConsumer light(int u, int v) { d.light(u, v); return this; }
    @Override public VertexConsumer normal(float x, float y, float z) { d.normal(x, y, z); return this; }
    @Override public void next() { d.next(); }
}
