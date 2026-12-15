package com.clientname;

import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;

public class NoHurtCam {
    public NoHurtCam(Config config) {
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            if (!config.noHurtCamEnabled || client.player == null) return;
            client.player.hurtTime = 0;
            client.player.timeUntilRegen = 0;
        });
    }
}
