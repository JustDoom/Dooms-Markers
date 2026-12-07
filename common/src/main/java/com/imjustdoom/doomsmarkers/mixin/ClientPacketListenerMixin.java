package com.imjustdoom.doomsmarkers.mixin;

import com.imjustdoom.doomsmarkers.network.BiDirectionalCustomPacketPayload;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ClientPacketListener.class)
public abstract class ClientPacketListenerMixin {
    @Inject(method = "handleUnknownCustomPayload", at = @At("HEAD"), cancellable = true)
    public void handleMyPackets(CustomPacketPayload payload, CallbackInfo ci) {
        if (!(payload instanceof BiDirectionalCustomPacketPayload biDirectionalCustomPacketPayload)) return;

        biDirectionalCustomPacketPayload.handleClient();
        ci.cancel();
    }
}