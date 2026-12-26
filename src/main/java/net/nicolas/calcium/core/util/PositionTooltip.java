package net.nicolas.calcium.core.util;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;

import java.util.function.Consumer;

public final class PositionTooltip {

    private PositionTooltip() {}

    public static void append(Consumer<Component> builder, BlockPos pos) {
        builder.accept(Component.translatable("tooltip.calcium.position", pos.getX(), pos.getZ(), pos.getY()).withStyle(ChatFormatting.GRAY));
    }

}