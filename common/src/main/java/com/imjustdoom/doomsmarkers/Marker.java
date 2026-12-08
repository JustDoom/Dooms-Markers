package com.imjustdoom.doomsmarkers;

import com.imjustdoom.doomsmarkers.util.ColourUtil;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.UUIDUtil;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public class Marker {
    public static Codec<Marker> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            UUIDUtil.CODEC.fieldOf("uuid").forGetter(Marker::getUuid),
            Codec.STRING.optionalFieldOf("type", "player_made").forGetter(Marker::getType),
            Vec3.CODEC.fieldOf("position").forGetter(Marker::getPosition),
            Codec.FLOAT.listOf().fieldOf("colour").forGetter(Marker::getColour),
            Codec.STRING.optionalFieldOf("icon").forGetter(marker -> Optional.of(marker.getIcon().name())), // Optional field so it is compatible with old worlds (Not actually optional)
            Codec.INT.optionalFieldOf("iconIndex", -1).forGetter(marker -> -1), // Handle the old icon saving system
            ItemStack.OPTIONAL_CODEC.fieldOf("itemIcon").forGetter(Marker::getItemIcon),
            Level.RESOURCE_KEY_CODEC.optionalFieldOf("dimension", Level.OVERWORLD).forGetter(Marker::getDimension),
            Codec.BOOL.optionalFieldOf("canPlayerRemove", true).forGetter(Marker::canPlayerRemove),
            Codec.BOOL.optionalFieldOf("canPlayerCustomise", true).forGetter(Marker::canPlayerCustomise),
            Codec.INT.optionalFieldOf("removeWhenNearby", -1).forGetter(Marker::getRemoveWhenNearby),
            Codec.LONG.optionalFieldOf("creationTime", 0L).forGetter(Marker::getCreationTime)
    ).apply(instance, Marker::createFromCodec));

    private static final StreamCodec<RegistryFriendlyByteBuf, List<Float>> FLOAT_LIST = ByteBufCodecs.collection(ArrayList::new, ByteBufCodecs.FLOAT);

    public static final StreamCodec<RegistryFriendlyByteBuf, Marker> STREAM_CODEC = new StreamCodec<>() {
        @Override
        public Marker decode(@NotNull RegistryFriendlyByteBuf buf) {
            return Marker.createFromCodec(
                    UUIDUtil.STREAM_CODEC.decode(buf),
                    ByteBufCodecs.STRING_UTF8.decode(buf),
                    ByteBufCodecs.fromCodec(Vec3.CODEC).decode(buf),
                    ByteBufCodecs.collection(ArrayList::new, ByteBufCodecs.FLOAT).decode(buf),
                    Optional.of(ByteBufCodecs.STRING_UTF8.decode(buf)),
                    -1,
                    ItemStack.OPTIONAL_STREAM_CODEC.decode(buf),
                    ByteBufCodecs.fromCodec(Level.RESOURCE_KEY_CODEC).decode(buf),
                    ByteBufCodecs.BYTE.decode(buf) != 0,
                    ByteBufCodecs.BOOL.decode(buf),
                    ByteBufCodecs.VAR_INT.decode(buf),
                    ByteBufCodecs.VAR_LONG.decode(buf));
        }

        @Override
        public void encode(@NotNull RegistryFriendlyByteBuf buf, Marker marker) {
            UUIDUtil.STREAM_CODEC.encode(buf, marker.getUuid());
            ByteBufCodecs.STRING_UTF8.encode(buf, marker.getType());
            ByteBufCodecs.fromCodec(Vec3.CODEC).encode(buf, marker.getPosition());
            FLOAT_LIST.encode(buf, marker.getColour());
            ByteBufCodecs.STRING_UTF8.encode(buf, marker.getIcon().name());
            ItemStack.OPTIONAL_STREAM_CODEC.encode(buf, marker.getItemIcon());
            ByteBufCodecs.fromCodec(Level.RESOURCE_KEY_CODEC).encode(buf, marker.getDimension());
            ByteBufCodecs.BYTE.encode(buf, (byte) (marker.canPlayerRemove() ? 1 : 0));
            ByteBufCodecs.BOOL.encode(buf, marker.canPlayerCustomise());
            ByteBufCodecs.VAR_INT.encode(buf, marker.getRemoveWhenNearby());
            ByteBufCodecs.VAR_LONG.encode(buf, marker.getCreationTime());
        }
    };


    private UUID uuid;
    private String type; // This is a manual id/type used mainly for modpack devs. It can specify the type of marker. Does not need to be unique
//    private String title; // TODO: A title that shows up when hovered. Use a nametag to rename
    private Vec3 position;
    private List<Float> colour;
    private MarkerIcon icon;
    private ItemStack itemIcon;
    private ResourceKey<Level> dimension;
    private boolean canPlayerRemove;
    private boolean canPlayerCustomise;
    private int removeWhenNearby;
    private boolean removeArmed = false;
    private long creationTime;

    private int iconIndex; // Only used for scrolling through icons, not stored

    public Marker(String type)  {
        this(type, null, List.of(1f, 1f, 1f, 1f), Markers.DOT, Items.AIR, Level.OVERWORLD, true, true, -1);
    }

    public Marker(String type, Vec3 position, List<Float> colour, MarkerIcon icon, Item itemIcon, ResourceKey<Level> dimension, boolean canPlayerRemove, boolean canPlayerCustomise, int removeWhenNearby) {
        this(UUID.randomUUID(), type, position, colour, icon, new ItemStack(itemIcon), dimension, canPlayerRemove, canPlayerCustomise, removeWhenNearby, System.currentTimeMillis());
    }

    // TODO: Maybe make a builder for this since this is getting a bit much
    public Marker(UUID uuid, String type, Vec3 position, List<Float> colour, MarkerIcon icon, ItemStack itemIcon,
                  ResourceKey<Level> dimension, boolean canPlayerRemove, boolean canPlayerCustomise, int removeWhenNearby,
                  long creationTime) {
        this.uuid = uuid;
        this.type = type;
        this.position = position;
        this.colour = colour;
        this.icon = icon;
        this.itemIcon = itemIcon;
        this.dimension = dimension;
        this.canPlayerRemove = canPlayerRemove;
        this.canPlayerCustomise = canPlayerCustomise;
        this.removeWhenNearby = removeWhenNearby;
        this.creationTime = creationTime;

        this.iconIndex = Markers.MARKER_ICONS.indexOf(icon);
    }

    public UUID getUuid() {
        return this.uuid;
    }

    public String getType() {
        return this.type;
    }

    public void setType(String type) {
        this.type = type;
    }

    public Vec3 getPosition() {
        return this.position;
    }

    public void setPosition(Vec3 position) {
        this.position = position;
    }

    public List<Float> getColour() {
        return this.colour;
    }

    public int getColourInt() {
        return ColourUtil.floatListToRgbInt(getColour());
    }

    public void setColour(List<Float> colour) {
        this.colour = new ArrayList<>(colour);
    }

    public MarkerIcon getIcon() {
        return this.icon;
    }

    public void setIcon(MarkerIcon icon) {
        setIcon(icon, false);
    }

    public void setIcon(MarkerIcon icon, boolean setIndex) {
        this.icon = icon;
        if (setIndex) this.iconIndex = Markers.MARKER_ICONS.indexOf(icon);
    }

    /**
     * Handles changing the built in icon for a marker.
     * If negative is true it will get the previous icon, otherwise the next
     * @param negative
     */
    public void changeIconIndex(boolean negative) {
        if (negative) {
            this.iconIndex--;
            if ((this.iconIndex == 0 && getItemIcon().isEmpty()) || this.iconIndex < 0) {
                this.iconIndex = Markers.MARKER_ICONS.size() - 1;
            }
        } else {
            if (this.iconIndex + 1 >= Markers.MARKER_ICONS.size())
                this.iconIndex = getItemIcon().isEmpty() ? 1 : 0;
            else this.iconIndex++;
        }

        if (this.iconIndex == 0) setIcon(Markers.CUSTOM_ITEM);
        else setIcon(Markers.MARKER_ICONS.get(this.iconIndex));
    }

    public ItemStack getItemIcon() {
        return this.itemIcon;
    }

    private byte getPermissionFlags() {
        return (byte) ((this.canPlayerRemove ? 1 : 0) | (this.canPlayerCustomise ? 2 : 0));
    }

    public void setItemIcon(Item itemIcon) {
        this.itemIcon = new ItemStack(itemIcon);
    }

    public ResourceKey<Level> getDimension() {
        return this.dimension;
    }


    public void setDimension(ResourceKey<Level> dimension) {
        this.dimension = dimension;
    }

    public boolean canPlayerRemove() {
        return this.canPlayerRemove;
    }

    public void setCanPlayerRemove(boolean canPlayerRemove) {
        this.canPlayerRemove = canPlayerRemove;
    }

    public boolean canPlayerCustomise() {
        return this.canPlayerCustomise;
    }

    public void setCanPlayerCustomise(boolean canPlayerCustomise) {
        this.canPlayerCustomise = canPlayerCustomise;
    }

    public int getRemoveWhenNearby() {
        return this.removeWhenNearby;
    }

    public void setRemoveWhenNearby(int removeWhenNearby) {
        this.removeWhenNearby = removeWhenNearby;
    }

    public boolean isRemoveArmed() {
        return this.removeArmed;
    }

    public void setRemoveArmed(boolean removeArmed) {
        this.removeArmed = removeArmed;
    }

    public long getCreationTime() {
        return this.creationTime;
    }

    public double distanceToSqr(Marker marker) {
        double x = getPosition().x() - marker.getPosition().x();
        double y = getPosition().y() - marker.getPosition().y();
        double z = getPosition().z() - marker.getPosition().z();
        return x * x + y * y + z * z;
    }

    public double distanceToSqr(Player player) {
        double x = getPosition().x() - player.getX();
        double y = getPosition().y() - player.getY();
        double z = getPosition().z() - player.getZ();
        return x * x + y * y + z * z;
    }

    @Override
    public boolean equals(Object obj) {
        return obj instanceof Marker marker && getUuid().equals(marker.getUuid());
    }

    @Override
    public String toString() {
        return "Marker{" +
                "uuid=" + this.uuid +
                ", type=" + this.type +
                ", position=" + this.position +
                ", colour=" + this.colour +
                ", icon=" + this.icon +
                ", itemIcon=" + this.itemIcon +
                ", dimension=" + this.dimension +
                ", canPlayerRemove=" + this.canPlayerRemove +
                ", canPlayerCustomise=" + this.canPlayerCustomise +
                ", removeWhenNearby=" + this.removeWhenNearby +
                '}';
    }

    private static Marker createFromCodec(UUID uuid, String type, Vec3 position, List<Float> colour,
                                          Optional<String> icon, int iconIndex, ItemStack itemIcon,
                                          ResourceKey<Level> dimension, boolean canPlayerRemove,
                                          boolean canPlayerCustomise, int removeWhenNearby, long creationTime) {
        MarkerIcon actualIcon = icon.isPresent() ? Markers.getIconByName(icon.get()) : indexToIcon(iconIndex);
        return new Marker(uuid, type, position, colour, actualIcon, itemIcon, dimension, canPlayerRemove, canPlayerCustomise, removeWhenNearby, creationTime);
    }

    private static MarkerIcon indexToIcon(int index) {
        if (index == -1) return Markers.CUSTOM_ITEM;
        if (index < 0 || index >= Markers.MARKER_ICONS.size()) return Markers.DOT;
        return Markers.MARKER_ICONS.get(index);
    }
}
