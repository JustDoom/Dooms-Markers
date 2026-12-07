package com.imjustdoom.doomsmarkers.network.payload;


import com.imjustdoom.doomsmarkers.*;
import com.imjustdoom.doomsmarkers.network.BiDirectionalCustomPacketPayload;
import com.imjustdoom.doomsmarkers.util.ColourUtil;
import com.imjustdoom.doomsmarkers.util.PositionUtil;
import com.imjustdoom.doomsmarkers.util.ServerUtil;
import net.minecraft.ChatFormatting;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.MapItem;
import net.minecraft.world.level.saveddata.maps.MapBanner;
import net.minecraft.world.level.saveddata.maps.MapDecoration;
import net.minecraft.world.level.saveddata.maps.MapDecorationTypes;
import net.minecraft.world.level.saveddata.maps.MapItemSavedData;
import net.minecraft.world.phys.Vec3;

import java.util.List;

public record ServerboundCalculateMapPayload() implements BiDirectionalCustomPacketPayload {
    public static final ResourceLocation PAYLOAD_ID = ResourceLocation.fromNamespaceAndPath("doomsmarkers", "calculate_map");
    public static final Type<ServerboundCalculateMapPayload> ID = new Type<>(PAYLOAD_ID);
    public static final ServerboundCalculateMapPayload INSTANCE = new ServerboundCalculateMapPayload();
    public static final StreamCodec<RegistryFriendlyByteBuf, ServerboundCalculateMapPayload> CODEC = StreamCodec.unit(INSTANCE);

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return ID;
    }

    @Override
    public void handleClient() {}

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

        // Get item in hand and make sure it is a valid item
        ItemStack itemStack = player.getItemInHand(player.getUsedItemHand());
        if (itemStack.getItem() != Items.FILLED_MAP) {
            player.sendSystemMessage(Component.literal("Unable to detect map item").withStyle(ChatFormatting.RED));
            return;
        }

        // Make sure the map has data to be read
        MapItemSavedData mapData = MapItem.getSavedData(itemStack, player.level());
        if (mapData == null) {
            DoomsMarkers.LOG.info("No data to fetch");
            return;
        }

        for (MapBanner banner : mapData.getBanners()) {
            if (markerPlayer.getMarkers().size() >= Config.get().maxMarkers) {
                player.sendSystemMessage(Component.literal("You are at the max of " + Config.get().maxMarkers + " markers :(").withStyle(ChatFormatting.RED));
                return;
            }

            List<Float> colour = ColourUtil.argbIntToFloatList(banner.color().getTextColor());
            Marker marker = new Marker("map", new Vec3(banner.pos().getX(), banner.pos().getY() + 0.75f, banner.pos().getZ()), colour, Markers.FLAG, Items.AIR, player.serverLevel().dimension(), true, false, -1);
            markerPlayer.getMarkers().add(marker);

            ServerUtil.sendMarkerToPlayer(player, marker);
        }

        for (MapDecoration decoration : mapData.getDecorations()) {
            if (markerPlayer.getMarkers().size() >= Config.get().maxMarkers) {
                player.sendSystemMessage(Component.literal("You are at the max of " + Config.get().maxMarkers + " markers :(").withStyle(ChatFormatting.RED));
                return;
            }

            if (decoration.type() != MapDecorationTypes.RED_X
                    && decoration.type() != MapDecorationTypes.OCEAN_MONUMENT
                    && decoration.type() != MapDecorationTypes.WOODLAND_MANSION
                    && decoration.type() != MapDecorationTypes.TARGET_POINT
                    && decoration.type() != MapDecorationTypes.TARGET_X
                    && decoration.type() != MapDecorationTypes.BLUE_MARKER
                    && decoration.type() != MapDecorationTypes.RED_MARKER
                    && decoration.type() != MapDecorationTypes.PLAYER) {
                continue;
            }

            List<Float> colour = List.of(1f, 1f, 1f, 1f);
            if (decoration.type().value().hasMapColor()) colour = ColourUtil.argbIntToFloatList(decoration.type().value().mapColor());

            Marker marker = new Marker("map", PositionUtil.getWorldPosFromDecoration(mapData, decoration), colour, Markers.FLAG, Items.AIR, player.serverLevel().dimension(), true, false, -1);

            markerPlayer.getMarkers().add(marker);
            ServerUtil.sendMarkerToPlayer(player, marker);
        }
    }
}