package com.imjustdoom.doomsmarkers.mixin;

import com.imjustdoom.doomsmarkers.network.PacketHandler;
import com.imjustdoom.doomsmarkers.network.PacketRegistry;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = ClientPacketListener.class)
public abstract class ClientPacketListenerMixin {
    @Inject(method = "handleUnknownCustomPayload", at = @At("HEAD"), cancellable = true)
    public void handleMyPackets(CustomPacketPayload packet, CallbackInfo ci) {
        switch (packet) {
            case
        }

        if (!location.getNamespace().equals("doomsmarkers")) {
            return;
        }

        PacketHandler handler = PacketRegistry.get(location);
        if (handler != null) {
            handler.handle(null, packet.getData());
            ci.cancel();
        }
    }
}