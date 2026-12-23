package net.nicolas.calcium.core.network;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;

public record SortInventoryPayload(int containerId, int hoveredSlot) implements CustomPacketPayload {

    public static final StreamCodec<FriendlyByteBuf, SortInventoryPayload> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.VAR_INT, SortInventoryPayload::containerId,
            ByteBufCodecs.VAR_INT, SortInventoryPayload::hoveredSlot,
            SortInventoryPayload::new
    );
    public static final CustomPacketPayload.Type<SortInventoryPayload> TYPE = new CustomPacketPayload.Type<>(Identifier.fromNamespaceAndPath("calcium", "sort_inventory"));

    @Override public CustomPacketPayload.Type<SortInventoryPayload> type() {
        return TYPE;
    }

}