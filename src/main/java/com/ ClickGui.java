package com.clientname;

import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.text.LiteralText;
import java.util.ArrayList;
import java.util.List;

public class ClickGui extends Screen {
    private static final String[] TABS = {"Combat", "Visual", "Misc", "Interface", "Theme",
            "Effects", "Projectiles", "Render", "World"};
    static final int[] COLORS = {0xFFFFFF, 0xFF4444, 0xB066FF, 0x55AAFF, 0x55FF88};
    private static final String[] COLOR_NAMES = {"White", "Red", "Purple", "Blue", "Green"};
    private static final String[] EFFECTS = {"Tint", "Rainbow", "Pulse"};
    private static int tab = 0;
    private final List<Row> rows = new ArrayList<>();
    private Row dragging;

    private static class Row {
        String label, value; Boolean on; float pos = -1;
        java.util.function.Consumer<Float> click;
        Row(String l, String v, Boolean on, float pos, java.util.function.Consumer<Float> c) {
            label = l; value = v; this.on = on; this.pos = pos; click = c;
        }
    }

    public ClickGui() { super(new LiteralText(ClientName.NAME)); }

    private void toggle(String l, boolean v, Runnable r) { rows.add(new Row(l, null, v, -1, f -> r.run())); }

    private void build() {
        rows.clear();
        if (tab == 0) {
            toggle("Target HUD", ClientName.targetHud, () -> ClientName.targetHud ^= true);
            rows.add(new Row("Position X", "" + ClientName.offX, null, (ClientName.offX + 200) / 400F,
                    f -> ClientName.offX = Math.round(f * 400) - 200));
            rows.add(new Row("Position Y", "" + ClientName.offY, null, (ClientName.offY + 150) / 200F,
                    f -> ClientName.offY = Math.round(f * 200) - 150));
        } else if (tab == 1) {
            toggle("Sword Animation", ClientName.sword, () -> ClientName.sword ^= true);
            rows.add(new Row("Size", String.format("%.2f", ClientName.swordSize), null,
                    (ClientName.swordSize - 0.5F) / 1.5F, f -> ClientName.swordSize = 0.5F + f * 1.5F));
            rows.add(new Row("Color", COLOR_NAMES[ClientName.color], null, -1,
                    f -> ClientName.color = (ClientName.color + 1) % COLORS.length));
            rows.add(new Row("Effect", EFFECTS[ClientName.effect], null, -1,
                    f -> ClientName.effect = (ClientName.effect + 1) % EFFECTS.length));
            toggle("Glow", ClientName.glow, () -> ClientName.glow ^= true);
            toggle("Grow on equip", ClientName.grow, () -> ClientName.grow ^= true);
        } else if (tab == 3) {
            toggle("XYZ", ClientName.xyz, () -> ClientName.xyz ^= true);
            toggle("Ping", ClientName.ping, () -> ClientName.ping ^= true);
        } else if (tab == 4) {
            toggle("Red accent", ClientName.accent == 0xFFE53935, () -> ClientName.accent =
                    ClientName.accent == 0xFFE53935 ? 0xFFB71C1C : 0xFFE53935);
        }
    }

    private int left() { return (width - 320) / 2; }
    private int top() { return (height - 220) / 2; }

    @Override
    public void render(MatrixStack m, int mx, int my, float delta) {
        build();
        int x = left(), y = top();
        Hud.round(m, x, y, 320, 220, 0xFF111111);
        fill(m, x + 6, y, x + 314, y + 2, ClientName.accent);
        textRenderer.draw(m, ClientName.NAME, x + 10, y + 10, 0xFFFFFFFF);
        textRenderer.draw(m, TABS[tab], x + 98, y + 10, 0xFFAAAAAA);
        textRenderer.draw(m, "X", x + 304, y + 10, 0xFFFFFFFF);
        for (int i = 0; i < TABS.length; i++) {
            if (i == tab) Hud.round(m, x + 6, y + 24 + i * 21, 82, 18, ClientName.accent);
            textRenderer.draw(m, TABS[i], x + 13, y + 29 + i * 21, i == tab ? 0xFFFFFFFF : 0xFF999999);
        }
        if (rows.isEmpty()) textRenderer.draw(m, "Empty", x + 98, y + 34, 0xFF777777);
        for (int i = 0; i < rows.size(); i++) {
            Row r = rows.get(i);
            int ry = y + 26 + i * 27;
            Hud.round(m, x + 94, ry, 220, 23, 0xFF1E1E1E);
            textRenderer.draw(m, r.label, x + 102, ry + 8, 0xFFEEEEEE);
            if (r.on != null) {
                Hud.round(m, x + 280, ry + 6, 26, 11, r.on ? ClientName.accent : 0xFF444444);
                Hud.round(m, x + (r.on ? 295 : 282), ry + 7, 9, 9, 0xFFFFFFFF);
            } else {
                textRenderer.draw(m, r.value, x + 306 - textRenderer.getWidth(r.value), ry + 8, 0xFFBBBBBB);
                if (r.pos >= 0) {
                    fill(m, x + 180, ry + 11, x + 270, ry + 13, 0xFF444444);
                    fill(m, x + 180, ry + 11, x + 180 + (int) (90 * r.pos), ry + 13, ClientName.accent);
                }
            }
        }
    }

    private void slide(Row r, double mx) {
        r.click.accept((float) Math.max(0, Math.min(1, (mx - left() - 180) / 90)));
    }

    @Override
    public boolean mouseClicked(double mx, double my, int button) {
        int x = left(), y = top();
        if (mx >= x + 296 && mx <= x + 318 && my >= y && my <= y + 22) { onClose(); return true; }
        for (int i = 0; i < TABS.length; i++)
            if (mx >= x + 6 && mx <= x + 88 && my >= y + 24 + i * 21 && my < y + 45 + i * 21) { tab = i; return true; }
        build();
        for (int i = 0; i < rows.size(); i++) {
            int ry = y + 26 + i * 27;
            if (mx < x + 94 || mx > x + 314 || my < ry || my > ry + 23) continue;
            Row r = rows.get(i);
            if (r.pos >= 0) { dragging = r; slide(r, mx); } else r.click.accept(0F);
            return true;
        }
        return false;
    }

    @Override
    public boolean mouseDragged(double mx, double my, int b, double dx, double dy) {
        if (dragging != null) slide(dragging, mx);
        return true;
    }

    @Override
    public boolean mouseReleased(double mx, double my, int b) { dragging = null; return true; }

    @Override
    public boolean isPauseScreen() { return false; }
}
