package com.imjustdoom.doomsmarkers;


import com.imjustdoom.doomsmarkers.command.Commands;
import com.imjustdoom.doomsmarkers.network.payload.ClientboundMarkerSyncPayload;
import net.minecraft.commands.synchronization.ArgumentTypeInfo;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.protocol.common.ClientboundCustomPayloadPacket;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.client.event.RegisterKeyMappingsEvent;
import net.neoforged.neoforge.client.event.RenderGuiEvent;
import net.neoforged.neoforge.event.RegisterCommandsEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.registries.DeferredRegister;

@Mod(DoomsMarkers.MOD_ID)
public class DoomsMarkersNeoForge {
    private static final DeferredRegister<ArgumentTypeInfo<?, ?>> COMMAND_ARGUMENT_TYPES = DeferredRegister.create(Registries.COMMAND_ARGUMENT_TYPE, DoomsMarkers.MOD_ID);

    public DoomsMarkersNeoForge(IEventBus eventBus) {
        COMMAND_ARGUMENT_TYPES.register(eventBus);

        DoomsMarkers.init();
    }

    @SubscribeEvent
    public static void registerLoginListener(PlayerEvent.PlayerLoggedInEvent event) {
        ServerPlayer player = (ServerPlayer) event.getEntity();
        player.connection.send(new ClientboundCustomPayloadPacket(new ClientboundMarkerSyncPayload(((ServerPlayerInterface) player).getMarkers())));
    }

    @SubscribeEvent
    public static void registerKeybinds(RegisterKeyMappingsEvent event) {
        event.register(DoomsMarkersClient.MARKER_KEY_MAPPING);
        event.register(DoomsMarkersClient.TOGGLE_MARKER_KEY_MAPPING);
        event.register(DoomsMarkersClient.DELETE_MARKER_MAPPING);
    }

    @SubscribeEvent
    public static void registerCommands(RegisterCommandsEvent event) {
        Commands.register(event.getDispatcher(), event.getBuildContext());
    }

    @SubscribeEvent
    public static void registerRenderingLayer(RenderGuiEvent.Post event) {
        DoomsMarkersClient.renderMarkers(event.getGuiGraphics());
    }
}
