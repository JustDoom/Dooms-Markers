package com.imjustdoom.doomsmarkers.mixin;

import com.imjustdoom.doomsmarkers.DoomsMarkersClient;
import com.imjustdoom.doomsmarkers.Marker;
import com.imjustdoom.doomsmarkers.network.PayloadSender;
import com.imjustdoom.doomsmarkers.network.payload.BDUpdateMarkerPayload;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.player.Inventory;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Inventory.class)
public class ClientInventoryMixin {

    @Inject(method = "swapPaint", at = @At(value = "HEAD"), cancellable = true)
    public void onHudScroll(double direction, CallbackInfo ci) {
        if (!DoomsMarkersClient.MARKER_KEY_MAPPING.isDown() || Minecraft.getInstance().player == null || DoomsMarkersClient.FOCUSED_MARKER == null) {
            return;
        }

        int index = (int) Math.signum(direction);
        if (index == 0) return;

        Marker marker = DoomsMarkersClient.FOCUSED_MARKER;

        if (!marker.canPlayerCustomise()) return;

        marker.changeIconIndex(index == -1);
        DoomsMarkersClient.KEY_USED_THIS_HOLD = true;

        PayloadSender.sendToServer(new BDUpdateMarkerPayload(marker));

        ci.cancel();
    }
}
