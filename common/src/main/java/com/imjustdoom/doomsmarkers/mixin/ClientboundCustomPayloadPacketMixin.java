package com.imjustdoom.doomsmarkers.mixin;

import com.imjustdoom.doomsmarkers.network.payload.BDAddMarkerPayload;
import com.imjustdoom.doomsmarkers.network.payload.BDDeleteMarkerPayload;
import com.imjustdoom.doomsmarkers.network.payload.BDUpdateMarkerPayload;
import com.imjustdoom.doomsmarkers.network.payload.ClientboundMarkerSyncPayload;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.ClientboundCustomPayloadPacket;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

import java.util.HashMap;
import java.util.Map;

@Mixin(ClientboundCustomPayloadPacket.class)
public abstract class ClientboundCustomPayloadPacketMixin {
    @Unique
    private static final Map<ResourceLocation, StreamCodec<?, ?> > doomsMarkers$CODECS = new HashMap<>();

    static {
        doomsMarkers$CODECS.put(BDAddMarkerPayload.PAYLOAD_ID, BDAddMarkerPayload.CODEC);
        doomsMarkers$CODECS.put(BDDeleteMarkerPayload.PAYLOAD_ID, BDDeleteMarkerPayload.CODEC);
        doomsMarkers$CODECS.put(BDUpdateMarkerPayload.PAYLOAD_ID, BDUpdateMarkerPayload.CODEC);
        doomsMarkers$CODECS.put(ClientboundMarkerSyncPayload.PAYLOAD_ID, ClientboundMarkerSyncPayload.CODEC);
    }

    @SuppressWarnings({"rawtypes", "unchecked"})
    @ModifyArg(method = "<clinit>",
            at = @At(value = "INVOKE", ordinal = 0,
                    target = "net/minecraft/network/protocol/common/custom/CustomPacketPayload.codec"
                            + "(Lnet/minecraft/network/protocol/common/custom/CustomPacketPayload$FallbackProvider;"
                            + "Ljava/util/List;)Lnet/minecraft/network/codec/StreamCodec;"),
            index = 0
    )
    private static CustomPacketPayload.FallbackProvider doomsmarkers$wrapFallback(CustomPacketPayload.FallbackProvider original) {
        return id -> (StreamCodec) doomsMarkers$CODECS.getOrDefault(id, (StreamCodec) original.create(id));
    }
}