package com.imjustdoom.doomsmarkers.mixin;

import com.imjustdoom.doomsmarkers.network.payload.*;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.ServerboundCustomPayloadPacket;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

import java.util.HashMap;
import java.util.Map;

@Mixin(ServerboundCustomPayloadPacket.class)
public abstract class ServerboundCustomPayloadPacketMixin {
    @Unique
    private static final Map<ResourceLocation, StreamCodec<?, ?> > doomsMarkers$CODECS = new HashMap<>();

    static {
        doomsMarkers$CODECS.put(BDAddMarkerPayload.PAYLOAD_ID, BDAddMarkerPayload.CODEC);
        doomsMarkers$CODECS.put(BDDeleteMarkerPayload.PAYLOAD_ID, BDDeleteMarkerPayload.CODEC);
        doomsMarkers$CODECS.put(BDUpdateMarkerPayload.PAYLOAD_ID, BDUpdateMarkerPayload.CODEC);
        doomsMarkers$CODECS.put(ServerboundCalculateMapPayload.PAYLOAD_ID, ServerboundCalculateMapPayload.CODEC);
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