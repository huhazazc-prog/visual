package com.clientname;

import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.minecraft.entity.effect.StatusEffects;

public class Removals {
    public Removals(Config config) {
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            if (!config.removalsEnabled || client.player == null) return;
            client.player.removeStatusEffect(StatusEffects.FIRE_RESISTANCE);
            client.player.removeStatusEffect(StatusEffects.NAUSEA);
            client.player.removeStatusEffect(StatusEffects.BLINDNESS);
            client.player.removeStatusEffect(StatusEffects.DARKNESS);
            client.player.setFrozenTicks(0);
        });
    }
}
