package com.imjustdoom.doomsmarkers;

import com.imjustdoom.doomsmarkers.command.Commands;
import com.imjustdoom.doomsmarkers.command.argument.MarkerArgument;
import com.imjustdoom.doomsmarkers.command.argument.MarkerArgumentInfo;
import com.imjustdoom.doomsmarkers.command.argument.MarkerLiteArgument;
import com.imjustdoom.doomsmarkers.command.argument.MarkerLiteArgumentInfo;
import com.imjustdoom.doomsmarkers.network.BiDirectionalCustomPacketPayload;
import com.imjustdoom.doomsmarkers.network.payload.*;
import net.minecraft.commands.synchronization.ArgumentTypeInfo;
import net.minecraft.commands.synchronization.ArgumentTypeInfos;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;
import net.neoforged.neoforge.event.RegisterCommandsEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.registration.PayloadRegistrar;
import net.neoforged.neoforge.registries.DeferredRegister;

@Mod(DoomsMarkers.MOD_ID)
@EventBusSubscriber(modid = DoomsMarkers.MOD_ID)
public class DoomsMarkersNeoForge {
    private static final DeferredRegister<ArgumentTypeInfo<?, ?>> COMMAND_ARGUMENT_TYPES = DeferredRegister.create(Registries.COMMAND_ARGUMENT_TYPE, DoomsMarkers.MOD_ID);

    private static final MarkerArgumentInfo MARKER_ARGUMENT_INFO = new MarkerArgumentInfo();
    private static final MarkerLiteArgumentInfo MARKER_LITE_ARGUMENT_INFO = new MarkerLiteArgumentInfo();

    static {
        COMMAND_ARGUMENT_TYPES.register("marker", () -> MARKER_ARGUMENT_INFO);
        COMMAND_ARGUMENT_TYPES.register("marker_lite", () -> MARKER_LITE_ARGUMENT_INFO);
    }

    public DoomsMarkersNeoForge(IEventBus eventBus) {
        COMMAND_ARGUMENT_TYPES.register(eventBus);
        eventBus.addListener((FMLCommonSetupEvent event) -> event.enqueueWork(() -> {
            ArgumentTypeInfos.registerByClass(MarkerArgument.class, MARKER_ARGUMENT_INFO);
            ArgumentTypeInfos.registerByClass(MarkerLiteArgument.class, MARKER_LITE_ARGUMENT_INFO);
        }));

        DoomsMarkers.init();
    }


    @SubscribeEvent
    public static void registerLoginListener(PlayerEvent.PlayerLoggedInEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) return;
        PacketDistributor.sendToPlayer(player, new ClientboundMarkerSyncPayload(((ServerPlayerInterface) player).getMarkers()));
    }

    @SubscribeEvent
    public static void registerCommands(RegisterCommandsEvent event) {
        Commands.register(event.getDispatcher(), event.getBuildContext());
    }

    @SubscribeEvent
    public static void registerPayloads(RegisterPayloadHandlersEvent event) {
        PayloadRegistrar registrar = event.registrar("1").optional();

        bidirectional(registrar, BDAddMarkerPayload.ID, BDAddMarkerPayload.CODEC);
        bidirectional(registrar, BDDeleteMarkerPayload.ID, BDDeleteMarkerPayload.CODEC);
        bidirectional(registrar, BDUpdateMarkerPayload.ID, BDUpdateMarkerPayload.CODEC);
        bidirectional(registrar, ClientboundMarkerSyncPayload.ID, ClientboundMarkerSyncPayload.CODEC);
        bidirectional(registrar, ServerboundCalculateMapPayload.ID, ServerboundCalculateMapPayload.CODEC);
    }

    private static <T extends BiDirectionalCustomPacketPayload> void bidirectional(PayloadRegistrar registrar, CustomPacketPayload.Type<T> type, StreamCodec<RegistryFriendlyByteBuf, T> codec) {
        registrar.playBidirectional(type, codec, (payload, context) -> {
            if (context.player() instanceof ServerPlayer player) payload.handleServer(player);
            else payload.handleClient();
        });
    }
}
