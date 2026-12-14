package com.clientname;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.minecraft.client.options.KeyBinding;
import net.minecraft.client.util.InputUtil;

public class ClientName implements ClientModInitializer {
    public static final String NAME = "ClientName";
    public static boolean targetHud = true, xyz = true, ping = true;
    public static boolean sword = true, glow = false, grow = true;
    public static float swordSize = 1.15F;
    public static int offX = 0, offY = 0, color = 0, effect = 0, accent = 0xFFE53935;

    @Override
    public void onInitializeClient() {
        KeyBinding key = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.clientname.gui", InputUtil.Type.KEYSYM, 344, "category.clientname"));
        ClientTickEvents.END_CLIENT_TICK.register(mc -> {
            while (key.wasPressed()) mc.openScreen(new ClickGui());
            Hud.tick(mc);
        });
        HudRenderCallback.EVENT.register((m, delta) -> Hud.render(m));
    }
}
