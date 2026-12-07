package com.imjustdoom.doomsmarkers.network;

import net.minecraft.client.Minecraft;
import net.minecraft.network.protocol.common.ClientboundCustomPayloadPacket;
import net.minecraft.network.protocol.common.ServerboundCustomPayloadPacket;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerPlayer;

public class PayloadSender {
    private PayloadSender() {}

    public static void sendToServer(CustomPacketPayload packetPayload) {
        Minecraft.getInstance().player.connection.send(new ServerboundCustomPayloadPacket(packetPayload));
    }

    public static void sendToPlayer(ServerPlayer player, CustomPacketPayload packetPayload) {
        player.connection.send(new ClientboundCustomPayloadPacket(packetPayload));
    }
}