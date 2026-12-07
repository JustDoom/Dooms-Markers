package com.imjustdoom.doomsmarkers.util;

import com.imjustdoom.doomsmarkers.Marker;
import com.imjustdoom.doomsmarkers.network.PayloadSender;
import com.imjustdoom.doomsmarkers.network.payload.BDAddMarkerPayload;
import com.imjustdoom.doomsmarkers.network.payload.BDDeleteMarkerPayload;
import net.minecraft.server.level.ServerPlayer;

/**
 * Server side methods
 */
public class ServerUtil {
    public static void sendMarkerToPlayer(ServerPlayer player, Marker marker) {
        PayloadSender.sendToPlayer(player, new BDAddMarkerPayload(marker));
    }

    public static void removeMarkerFromPlayer(ServerPlayer player, Marker marker) {
        PayloadSender.sendToPlayer(player, new BDDeleteMarkerPayload(marker));
    }
}
