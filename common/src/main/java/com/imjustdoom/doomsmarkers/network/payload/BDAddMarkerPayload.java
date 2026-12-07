package com.imjustdoom.doomsmarkers.network.payload;

import com.imjustdoom.doomsmarkers.Config;
import com.imjustdoom.doomsmarkers.DoomsMarkersClient;
import com.imjustdoom.doomsmarkers.Marker;
import com.imjustdoom.doomsmarkers.ServerPlayerInterface;
import com.imjustdoom.doomsmarkers.network.BiDirectionalCustomPacketPayload;
import com.imjustdoom.doomsmarkers.util.PositionUtil;
import com.imjustdoom.doomsmarkers.util.ServerUtil;
import net.minecraft.ChatFormatting;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;

public record BDAddMarkerPayload(Marker marker) implements BiDirectionalCustomPacketPayload {
    public static final ResourceLocation PAYLOAD_ID = ResourceLocation.fromNamespaceAndPath("doomsmarkers", "add");
    public static final Type<BDAddMarkerPayload> ID = new Type<>(PAYLOAD_ID);
    public static final StreamCodec<RegistryFriendlyByteBuf, BDAddMarkerPayload> CODEC = StreamCodec.composite(
            Marker.STREAM_CODEC,
            BDAddMarkerPayload::marker,
            BDAddMarkerPayload::new
    );

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return ID;
    }

    @Override
    public void handleClient() {
        DoomsMarkersClient.MARKERS.add(this.marker);
    }

    @Override
    public void handleServer(ServerPlayer player) {
        ServerPlayerInterface markerPlayer = (ServerPlayerInterface) player;

        if (Config.get().dimensions.whitelist) {
            if (!Config.get().dimensions.dimensions.contains(player.serverLevel().dimension().location().toString())) {
                player.sendSystemMessage(Component.literal("You are not allowed to add Markers in this world").withStyle(ChatFormatting.RED));
                return;
            }
        } else {
            if (Config.get().dimensions.dimensions.contains(player.serverLevel().dimension().location().toString())) {
                player.sendSystemMessage(Component.literal("You are not allowed to add Markers in this world").withStyle(ChatFormatting.RED));
                return;
            }
        }

        if (markerPlayer.getMarkers().size() >= Config.get().maxMarkers) {
            player.sendSystemMessage(Component.literal("You are at the max of " + Config.get().maxMarkers + " markers :(").withStyle(ChatFormatting.RED));
            return;
        }

        boolean hasNearby = Config.get().minimumMarkerDistance != -1 && PositionUtil.hasMarkerWithinDistance(player, markerPlayer.getMarkers());
        if (hasNearby) {
            player.sendSystemMessage(Component.literal("There is a Marker within " + Config.get().minimumMarkerDistance + "m, which is too close").withStyle(ChatFormatting.RED));
            return;
        }

        this.marker.setDimension(player.serverLevel().dimension());
        markerPlayer.getMarkers().add(this.marker);
        ServerUtil.sendMarkerToPlayer(player, this.marker);
    }
}