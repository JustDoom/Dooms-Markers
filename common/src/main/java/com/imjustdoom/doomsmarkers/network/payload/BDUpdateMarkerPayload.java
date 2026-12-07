package com.imjustdoom.doomsmarkers.network.payload;

import com.imjustdoom.doomsmarkers.Marker;
import com.imjustdoom.doomsmarkers.ServerPlayerInterface;
import com.imjustdoom.doomsmarkers.network.BiDirectionalCustomPacketPayload;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;

public record BDUpdateMarkerPayload(Marker marker) implements BiDirectionalCustomPacketPayload {
    public static final ResourceLocation PAYLOAD_ID = ResourceLocation.fromNamespaceAndPath("doomsmarkers", "update");
    public static final Type<BDUpdateMarkerPayload> ID = new Type<>(PAYLOAD_ID);
    public static final StreamCodec<RegistryFriendlyByteBuf, BDUpdateMarkerPayload> CODEC = StreamCodec.composite(
            Marker.STREAM_CODEC,
            BDUpdateMarkerPayload::marker,
            BDUpdateMarkerPayload::new
    );

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return ID;
    }

    @Override
    public void handleClient() {}

    @Override
    public void handleServer(ServerPlayer player) {
        ServerPlayerInterface markerPlayer = (ServerPlayerInterface) player;

        Marker markerToRemove = null;
        for (Marker marker : markerPlayer.getMarkers()) {
            if (marker.getUuid().equals(this.marker.getUuid()) && marker.canPlayerCustomise()) {
                markerToRemove = marker;
                break;
            }
        }

        if (markerToRemove != null) {
            markerPlayer.getMarkers().remove(markerToRemove);
            markerPlayer.getMarkers().add(this.marker);
        }
    }
}