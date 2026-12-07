package com.imjustdoom.doomsmarkers.network.payload;

import com.imjustdoom.doomsmarkers.DoomsMarkersClient;
import com.imjustdoom.doomsmarkers.Marker;
import com.imjustdoom.doomsmarkers.network.BiDirectionalCustomPacketPayload;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;

import java.util.List;

public record ClientboundMarkerSyncPayload(List<Marker> markers) implements BiDirectionalCustomPacketPayload {
    public static final ResourceLocation PAYLOAD_ID = ResourceLocation.fromNamespaceAndPath("doomsmarkers", "sync");
    public static final Type<ClientboundMarkerSyncPayload> ID = new Type<>(PAYLOAD_ID);
    public static final StreamCodec<RegistryFriendlyByteBuf, ClientboundMarkerSyncPayload> CODEC = StreamCodec.composite(
            Marker.STREAM_CODEC.apply(ByteBufCodecs.list()),
            ClientboundMarkerSyncPayload::markers,
            ClientboundMarkerSyncPayload::new
    );

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return ID;
    }

    @Override
    public void handleClient() {
        DoomsMarkersClient.MARKERS.clear();
        DoomsMarkersClient.MARKERS.addAll(this.markers);
    }

    @Override
    public void handleServer(ServerPlayer player) {}
}