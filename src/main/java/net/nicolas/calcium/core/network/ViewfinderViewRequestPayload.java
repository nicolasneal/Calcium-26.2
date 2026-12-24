package net.nicolas.calcium.core.network;

import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;

import java.util.Optional;

public record ViewfinderViewRequestPayload(Optional<BlockPos> monitorPos) implements CustomPacketPayload {

    public static final StreamCodec<FriendlyByteBuf, ViewfinderViewRequestPayload> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.optional(BlockPos.STREAM_CODEC), ViewfinderViewRequestPayload::monitorPos,
            ViewfinderViewRequestPayload::new
    );
    public static final CustomPacketPayload.Type<ViewfinderViewRequestPayload> TYPE = new CustomPacketPayload.Type<>(Identifier.fromNamespaceAndPath("calcium", "viewfinder_view_request"));

    @Override public CustomPacketPayload.Type<ViewfinderViewRequestPayload> type() {
        return TYPE;
    }

}