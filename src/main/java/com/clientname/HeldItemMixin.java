package com.clientname.mixin;

import com.clientname.ClientName;
import com.clientname.Tint;
import net.minecraft.client.network.AbstractClientPlayerEntity;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.item.HeldItemRenderer;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.item.ItemStack;
import net.minecraft.item.SwordItem;
import net.minecraft.util.Hand;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(HeldItemRenderer.class)
public class HeldItemMixin {
    private static final String ITEM = "Lnet/minecraft/client/render/item/HeldItemRenderer;renderItem(Lnet/minecraft/entity/LivingEntity;Lnet/minecraft/item/ItemStack;Lnet/minecraft/client/render/model/json/ModelTransformation$Mode;ZLnet/minecraft/client/util/math/MatrixStack;Lnet/minecraft/client/render/VertexConsumerProvider;I)V";
    @Unique private boolean active;
    @Unique private long shownAt, seenAt;

    @Inject(method = "renderFirstPersonItem", at = @At("HEAD"))
    private void check(AbstractClientPlayerEntity p, float delta, float pitch, Hand hand, float swing,
                       ItemStack item, float equip, MatrixStack m, VertexConsumerProvider v, int light, CallbackInfo ci) {
        active = ClientName.sword && item.getItem() instanceof SwordItem;
        if (!active) return;
        long now = System.currentTimeMillis();
        if (now - seenAt > 200) shownAt = now;
        seenAt = now;
    }

    @Inject(method = "renderFirstPersonItem", at = @At(value = "INVOKE", target = ITEM))
    private void resize(AbstractClientPlayerEntity p, float delta, float pitch, Hand hand, float swing,
                        ItemStack item, float equip, MatrixStack m, VertexConsumerProvider v, int light, CallbackInfo ci) {
        if (!active) return;
        float s = ClientName.swordSize;
        if (ClientName.grow) s *= 0.6F + 0.4F * Math.min(1F, (System.currentTimeMillis() - shownAt) / 300F);
        if (ClientName.effect == 2) s *= 1F + 0.08F * (float) Math.sin(System.currentTimeMillis() / 150.0);
        m.scale(s, s, s);
    }

    @ModifyArg(method = "renderFirstPersonItem", at = @At(value = "INVOKE", target = ITEM), index = 5)
    private VertexConsumerProvider tint(VertexConsumerProvider original) {
        if (!active) return original;
        int color = Tint.current();
        return layer -> new Tint(original.getBuffer(layer), color);
    }

    @ModifyArg(method = "renderFirstPersonItem", at = @At(value = "INVOKE", target = ITEM), index = 6)
    private int glow(int light) { return active && ClientName.glow ? 0xF000F0 : light; }
}
