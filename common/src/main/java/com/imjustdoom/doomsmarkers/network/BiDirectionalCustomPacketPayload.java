package com.imjustdoom.doomsmarkers.network;

import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerPlayer;

public interface BiDirectionalCustomPacketPayload extends CustomPacketPayload {
    void handleClient();
    void handleServer(ServerPlayer player);
}
