package com.imjustdoom.doomsmarkers.util;

import com.imjustdoom.doomsmarkers.DoomsMarkersClient;
import com.imjustdoom.doomsmarkers.Marker;
import com.imjustdoom.doomsmarkers.Markers;
import com.imjustdoom.doomsmarkers.network.PayloadSender;
import com.imjustdoom.doomsmarkers.network.payload.BDUpdateMarkerPayload;
import net.minecraft.client.Minecraft;
import net.minecraft.world.item.DyeItem;

/**
 * Client side methods
 */
public class ClientUtil {

    /**
     * Sends a request to attempt an update to the marker
     * @param minecraft
     * @param marker
     */
    public static void sendUpdateIcon(Minecraft minecraft, Marker marker) {
        marker.setIcon(Markers.CUSTOM_ITEM, true); // Set the index so scrolling resumes from the custom item icon
        marker.setItemIcon(minecraft.player.getItemInHand(minecraft.player.getUsedItemHand()).getItem());
        DoomsMarkersClient.KEY_USED_THIS_HOLD = true;

        PayloadSender.sendToServer(new BDUpdateMarkerPayload(marker));
    }

    /**
     * Sends an attempt to update the colour of a marker
     * @param marker
     * @param dye colour to set the marker to
     */
    public static void sendUpdateColour(Marker marker, DyeItem dye) {
        marker.setColour(ColourUtil.argbIntToFloatList(dye.getDyeColor().getTextColor()));
        DoomsMarkersClient.KEY_USED_THIS_HOLD = true;

        PayloadSender.sendToServer(new BDUpdateMarkerPayload(marker));
    }
}
