package com.imjustdoom.doomsmarkers;

import com.imjustdoom.doomsmarkers.command.Commands;
import com.imjustdoom.doomsmarkers.command.argument.MarkerArgument;
import com.imjustdoom.doomsmarkers.command.argument.MarkerArgumentInfo;
import com.imjustdoom.doomsmarkers.command.argument.MarkerLiteArgument;
import com.imjustdoom.doomsmarkers.command.argument.MarkerLiteArgumentInfo;
import com.imjustdoom.doomsmarkers.network.payload.ClientboundMarkerSyncPayload;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.command.v2.ArgumentTypeRegistry;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.network.protocol.common.ClientboundCustomPayloadPacket;
import net.minecraft.resources.ResourceLocation;

import java.util.List;

public class DoomsMarkersFabric implements ModInitializer {
    @Override
    public void onInitialize() {
        if (FabricLoader.getInstance().getEnvironmentType() == EnvType.CLIENT) {
            KeyBindingHelper.registerKeyBinding(DoomsMarkersClient.MARKER_KEY_MAPPING);
            KeyBindingHelper.registerKeyBinding(DoomsMarkersClient.TOGGLE_MARKER_KEY_MAPPING);
            KeyBindingHelper.registerKeyBinding(DoomsMarkersClient.DELETE_MARKER_MAPPING);
        }

        // Handle player joining and sending the markers to the client
        ServerPlayConnectionEvents.INIT.register((listener, server) -> {
            final List<Marker> markers = ((ServerPlayerInterface) listener.getPlayer()).getMarkers();
            listener.send(new ClientboundCustomPayloadPacket(new ClientboundMarkerSyncPayload(markers)));
        });

        ArgumentTypeRegistry.registerArgumentType(ResourceLocation.fromNamespaceAndPath(DoomsMarkers.MOD_ID, "marker"), MarkerArgument.class, new MarkerArgumentInfo());
        ArgumentTypeRegistry.registerArgumentType(ResourceLocation.fromNamespaceAndPath(DoomsMarkers.MOD_ID, "marker_lite"), MarkerLiteArgument.class, new MarkerLiteArgumentInfo());

        CommandRegistrationCallback.EVENT.register((dispatcher, registryAccess, environment) -> Commands.register(dispatcher, registryAccess));

        DoomsMarkers.init();
    }
}
