package com.clientname.mixin;

import com.clientname.ClickGui;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.screen.ChatScreen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(ChatScreen.class)
public class ChatMixin {
    @Inject(method = "mouseClicked", at = @At("HEAD"), cancellable = true)
    private void openMenu(double x, double y, int button, CallbackInfoReturnable<Boolean> cir) {
        if (x >= 4 && x <= 20 && y >= 4 && y <= 20) {
            MinecraftClient.getInstance().openScreen(new ClickGui());
            cir.setReturnValue(true);
        }
    }
}
