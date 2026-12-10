package com.imjustdoom.doomsmarkers;

import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RegisterKeyMappingsEvent;
import net.neoforged.neoforge.client.event.RenderGuiEvent;

@EventBusSubscriber(modid = DoomsMarkers.MOD_ID, value = Dist.CLIENT)
public class DoomsMarkersNeoForgeClient {
    @SubscribeEvent
    public static void registerKeybinds(RegisterKeyMappingsEvent event) {
        event.register(DoomsMarkersClient.MARKER_KEY_MAPPING);
        event.register(DoomsMarkersClient.TOGGLE_MARKER_KEY_MAPPING);
        event.register(DoomsMarkersClient.DELETE_MARKER_MAPPING);
    }

    @SubscribeEvent
    public static void renderMarkers(RenderGuiEvent.Post event) {
        DoomsMarkersClient.renderMarkers(event.getGuiGraphics());
    }
}
