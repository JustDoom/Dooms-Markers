package com.imjustdoom.doomsmarkers.network.payload;

import com.imjustdoom.doomsmarkers.DoomsMarkersClient;
import com.imjustdoom.doomsmarkers.Marker;
import com.imjustdoom.doomsmarkers.ServerPlayerInterface;
import com.imjustdoom.doomsmarkers.network.BiDirectionalCustomPacketPayload;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;

import java.util.UUID;

public record BDDeleteMarkerPayload(Marker marker) implements BiDirectionalCustomPacketPayload {
    public static final ResourceLocation PAYLOAD_ID = ResourceLocation.fromNamespaceAndPath("doomsmarkers", "delete");
    public static final Type<BDDeleteMarkerPayload> ID = new Type<>(PAYLOAD_ID);
    public static final StreamCodec<RegistryFriendlyByteBuf, BDDeleteMarkerPayload> CODEC = StreamCodec.composite(
            Marker.STREAM_CODEC,
            BDDeleteMarkerPayload::marker,
            BDDeleteMarkerPayload::new
    );

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return ID;
    }

    @Override
    public void handleClient() {
        DoomsMarkersClient.MARKERS.remove(this.marker);
    }

    @Override
    public void handleServer(ServerPlayer player) {
        ServerPlayerInterface markerPlayer = (ServerPlayerInterface) player;

        UUID uuid = this.marker.getUuid();
        for (Marker marker : markerPlayer.getMarkers()) {
            if (!marker.getUuid().equals(uuid)) continue;

            if (marker.getRemoveWhenNearby() != -1 && player.isAlive()) {
                double distance = Math.sqrt(player.distanceToSqr(marker.getPosition().x, marker.getPosition().y, marker.getPosition().z));
                if (distance <= marker.getRemoveWhenNearby()) {
                    markerPlayer.getMarkers().remove(marker);

                    player.sendSystemMessage(Component.literal("You have now reached a Marker!")
                            .withStyle(style -> style.withColor(marker.getColourInt())));
                    return;
                }
            }

            if (!marker.canPlayerRemove()) continue;

            markerPlayer.getMarkers().remove(marker);
            return;
        }
    }
}