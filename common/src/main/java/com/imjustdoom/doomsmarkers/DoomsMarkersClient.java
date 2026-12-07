package com.imjustdoom.doomsmarkers;

import com.imjustdoom.doomsmarkers.network.PayloadSender;
import com.imjustdoom.doomsmarkers.network.payload.BDDeleteMarkerPayload;
import com.imjustdoom.doomsmarkers.util.ClientUtil;
import com.mojang.blaze3d.platform.InputConstants;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.*;
import com.mojang.math.Axis;
import net.minecraft.client.Camera;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.DyeItem;
import net.minecraft.world.level.Level;
import org.joml.Matrix4f;
import org.joml.Vector3f;
import org.joml.Vector4d;
import org.lwjgl.glfw.GLFW;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

/**
 * Handles the client side only part of the mod
 */
public class DoomsMarkersClient {
    public static final KeyMapping MARKER_KEY_MAPPING = new KeyMapping("category.doomsmarkers.use", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_GRAVE_ACCENT, "key.categories.doomsmarkers");
    public static final KeyMapping TOGGLE_MARKER_KEY_MAPPING = new KeyMapping("category.doomsmarkers.toggle", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_M, "key.categories.doomsmarkers");
    public static final KeyMapping DELETE_MARKER_MAPPING = new KeyMapping("category.doomsmarkers.delete", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_DELETE, "key.categories.doomsmarkers");

    // List of focused markers. Used by other classes/mixins to check what marker is focused. Does support multiple in
    // focus. Maybe change it to just one
    public static Marker FOCUSED_MARKER;
    public static final List<Marker> MARKERS = new ArrayList<>();

    public static boolean KEY_USED_THIS_HOLD = false;
    public static boolean TOGGLED_MARKERS = true; // True displays them

    /**
     * Called every frame to render the UI layer of the mod.
     * It is done through a mixin and a weird way on Forge. Probably figure out how to do it properly
     * @param context
     */
    public static void renderMarkers(GuiGraphics context) {
        Minecraft minecraft = Minecraft.getInstance();

        // Make sure the player exists and is in a world
        if (minecraft.level == null || minecraft.player == null) return;

        // Clear focused markers before checking for a toggle so that they won't ever be focused when toggled off
        FOCUSED_MARKER = null;

        if (!TOGGLED_MARKERS) return;

        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        RenderSystem.disableDepthTest();

        ResourceKey<Level> currentDimension = minecraft.level.dimension();
        Camera camera = minecraft.gameRenderer.getMainCamera();
        Vector3f cameraPos = camera.getPosition().toVector3f();

        Matrix4f modelView = new Matrix4f()
                .rotate(Axis.XP.rotationDegrees(camera.getXRot()))
                .rotate(Axis.YP.rotationDegrees(camera.getYRot() + 180.0f))
                .translate(-cameraPos.x, -cameraPos.y, -cameraPos.z);

        // Get the projection matrix from fov without any fov modifier. Having it causes the sprinting state change look bad with marker positions
        Matrix4f projectionMatrix = minecraft.gameRenderer.getProjectionMatrix(minecraft.options.fov().get()); // * minecraft.player.getFieldOfViewModifier();

        long currentTime = System.currentTimeMillis();

        Iterator<Marker> it = MARKERS.iterator();
        while (it.hasNext()) {
            renderMarker(it, context, currentDimension, minecraft, modelView, projectionMatrix, currentTime);
        }

        RenderSystem.setShaderColor(1, 1, 1, 1);

        RenderSystem.enableDepthTest();
        RenderSystem.disableBlend();
    }

    private static void renderMarker(Iterator<Marker> it, GuiGraphics context, ResourceKey<Level> currentDimension,
                                     Minecraft minecraft, Matrix4f modelView, Matrix4f projectionMatrix, long currentTime) {
        final Marker marker = it.next();
        if (!marker.getDimension().equals(currentDimension)) {
            return;
        }

        Vector4d clipPos = new Vector4d(marker.getPosition().x, marker.getPosition().y, marker.getPosition().z, 1.0f);
        clipPos.mul(modelView);
        clipPos.mul(projectionMatrix);

        if (clipPos.w < 0.0f) {
            return;
        }

        float screenX = (float) ((context.guiWidth() / 2.0f) * (1.0f + clipPos.x / clipPos.w));
        float screenY = (float) ((context.guiHeight() / 2.0f) * (1.0f - clipPos.y / clipPos.w));

        double distance = Math.round(Math.sqrt(minecraft.player.distanceToSqr(marker.getPosition().x, marker.getPosition().y, marker.getPosition().z)));
        String distanceText = Config.get().compressUnit && distance >= 1000
                ? String.format("%.1fkm", distance / 1000f)
                : String.format("%dm", (int) distance);

        if (marker.getRemoveWhenNearby() != -1) {
            if (distance > marker.getRemoveWhenNearby()) {
                marker.setRemoveArmed(true);
            } else if (marker.isRemoveArmed()) {
                it.remove();
                PayloadSender.sendToServer(new BDDeleteMarkerPayload(marker));
                return;
            }
        }

        float scale = 1f;
        if (distance <= 10) {
            scale += (1f - (float) (distance / 10));
        }

        // Don't render if off screen
        float size = 16 * scale;
        if (screenX < -size || screenX > context.guiWidth() + size || screenY < -size || screenY > context.guiHeight() + size) {
            return;
        }

        // Check if the crosshair is over a marker
        float focusArea = 16 * scale / 1.5f;
        boolean focused = screenX > context.guiWidth() / 2f - focusArea && screenX < context.guiWidth() / 2f + focusArea
                && screenY > context.guiHeight() / 2f - focusArea && screenY < context.guiHeight() / 2f + focusArea;

        if (focused) {
            FOCUSED_MARKER = marker;
            if (MARKER_KEY_MAPPING.isDown()) {
                if (minecraft.options.keyAttack.consumeClick()) {
                    if (!marker.canPlayerRemove()) return;

                    KEY_USED_THIS_HOLD = true;

                    it.remove();
                    PayloadSender.sendToServer(new BDDeleteMarkerPayload(marker));
                    return;
                } else if (minecraft.options.keyPickItem.consumeClick()) {
                    if (!marker.canPlayerCustomise()) {
                        return;
                    }

                    ClientUtil.sendUpdateIcon(minecraft, marker);
                } else if (minecraft.options.keyUse.consumeClick() && minecraft.player.getItemInHand(minecraft.player.getUsedItemHand()).getItem() instanceof DyeItem dye) {
                    if (!marker.canPlayerCustomise()) {
                        return;
                    }

                    ClientUtil.sendUpdateColour(marker, dye);
                }
            } else if (DELETE_MARKER_MAPPING.isDown() && DELETE_MARKER_MAPPING.consumeClick() && marker.canPlayerRemove()) {
                it.remove();
                PayloadSender.sendToServer(new BDDeleteMarkerPayload(marker));
                return;
            }
        }

        PoseStack pose = context.pose();
        pose.pushPose();
        pose.translate(screenX - size / 2f, screenY - size / 2f, 0);
        pose.scale(scale, scale, 1f);

        final Config config = Config.get();
        final float focusedOpacity = (float) config.focusedOpacity;
        final float unfocusedOpacity = (float) config.unfocusedOpacity;
        final float startFadeFrom = (float) config.startFadeFrom;
        final float finishFadeFrom = (float) config.finishFadeFrom;

        final float activeFadeDistance = startFadeFrom - finishFadeFrom;

        // Handle the alpha level of the marker. Focused is always fully visible
        // Distance or creation time can affect the visibility level
        float alpha;
        if (focused) alpha = focusedOpacity;
        else if (distance >= startFadeFrom) alpha = unfocusedOpacity;
        else if (distance <= finishFadeFrom) {
            alpha = (float) config.minimumFade;
            final long timeSinceCreation = currentTime - marker.getCreationTime();
            final int fadeOverTime = config.fadeNewMarkerOverTime * 1000;
            if (timeSinceCreation < fadeOverTime && distance < 3) {
                alpha = Math.max(1 - (float) timeSinceCreation / fadeOverTime, alpha);
            }
        } else {
            float fade = (float) ((distance - finishFadeFrom) / activeFadeDistance);
            alpha = (float) ((fade * (unfocusedOpacity - config.minimumFade)) + config.minimumFade);
            final long timeSinceCreation = currentTime - marker.getCreationTime();
            final int fadeOverTime = config.fadeNewMarkerOverTime * 1000;
            if (timeSinceCreation < fadeOverTime && distance < 3) {
                alpha = Math.max(1 - (float) timeSinceCreation / fadeOverTime, alpha);
            }
        }

        RenderSystem.setShader(GameRenderer::getPositionTexShader);
        RenderSystem.setShaderColor(marker.getColour().get(0), marker.getColour().get(1), marker.getColour().get(2), alpha); // Still needed to text colour
        if (marker.getIcon().equals(Markers.CUSTOM_ITEM)) {
            context.renderItem(marker.getItemIcon(), 0, 0);
        } else {
            ResourceLocation icon = marker.getIcon().resourceLocation();

            float r = marker.getColour().get(0);
            float g = marker.getColour().get(1);
            float b = marker.getColour().get(2);

            RenderSystem.setShader(GameRenderer::getPositionTexColorShader);
            RenderSystem.setShaderTexture(0, icon);
            RenderSystem.enableBlend();
            RenderSystem.defaultBlendFunc();
            RenderSystem.disableDepthTest();

            // Normal texture rendering does not properly respect the shader colour
            Matrix4f matrix = pose.last().pose();
            BufferBuilder buffer = Tesselator.getInstance().begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_TEX_COLOR);
            buffer.addVertex(matrix, 0, 16, 0).setUv(0, 1).setColor(r, g, b, alpha);
            buffer.addVertex(matrix, 16, 16, 0).setUv(1, 1).setColor(r, g, b, alpha);
            buffer.addVertex(matrix, 16, 0, 0).setUv(1, 0).setColor(r, g, b, alpha);
            buffer.addVertex(matrix, 0, 0, 0).setUv(0, 0).setColor(r, g, b, alpha);
            BufferUploader.drawWithShader(buffer.build());
        }

        Font font = minecraft.font;
        int textWidth = font.width(distanceText);
        pose.translate(8 - textWidth / 2.0, 16, 0);
        context.drawString(font, distanceText, 0, 0, 0xFFFFFF);

        pose.popPose();
    }
}
