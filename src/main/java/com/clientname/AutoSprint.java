package com.clientname;

import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.minecraft.client.network.ClientPlayerEntity;

public class AutoSprint {
    public AutoSprint(Config config) {
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            if (!config.autoSprintEnabled || client.player == null) return;
            ClientPlayerEntity p = client.player;
            boolean moving = client.options.forwardKey.isPressed() && !client.options.backKey.isPressed();
            boolean attacking = client.options.attackKey.isPressed() || p.handSwinging;
            p.setSprinting(moving && !attacking);
        });
    }
}
