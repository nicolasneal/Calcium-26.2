package net.nicolas.calcium.core.network;

import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;

import java.util.Optional;

public record ViewfinderViewStatePayload(Optional<BlockPos> viewfinderPos) implements CustomPacketPayload {

    public static final StreamCodec<FriendlyByteBuf, ViewfinderViewStatePayload> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.optional(BlockPos.STREAM_CODEC), ViewfinderViewStatePayload::viewfinderPos,
            ViewfinderViewStatePayload::new
    );
    public static final CustomPacketPayload.Type<ViewfinderViewStatePayload> TYPE = new CustomPacketPayload.Type<>(Identifier.fromNamespaceAndPath("calcium", "viewfinder_view_state"));

    @Override public CustomPacketPayload.Type<ViewfinderViewStatePayload> type() {
        return TYPE;
    }

}