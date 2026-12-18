package com.prankclient.mixin;

import com.prankclient.PrankClient;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayNetworkHandler;
import net.minecraft.network.packet.s2c.play.EntityVelocityUpdateS2CPacket;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

// require = 0 везде: если метод не найден, правка просто не применяется, а игра не падает
@Mixin(ClientPlayNetworkHandler.class)
public class ClientPlayNetworkHandlerMixin {

    /** AntiKnockback: игнорируем пакет отдачи для нашего игрока. */
    @Inject(method = "onEntityVelocityUpdate(Lnet/minecraft/network/packet/s2c/play/EntityVelocityUpdateS2CPacket;)V",
            at = @At("HEAD"), cancellable = true, require = 0)
    private void prankclient$cancelKnockback(EntityVelocityUpdateS2CPacket packet, CallbackInfo ci) {
        if (PrankClient.modules == null || !PrankClient.modules.velocity.isEnabled()) return;
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc.player != null && packet.getEntityId() == mc.player.getId()) {
            ci.cancel();
        }
    }
}
