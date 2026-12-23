package net.nicolas.calcium.mixin.gameplay;

import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CompassItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.LodestoneTracker;
import net.minecraft.world.item.component.TooltipDisplay;
import net.nicolas.calcium.core.util.PositionTooltip;
import org.spongepowered.asm.mixin.Mixin;

import java.util.function.Consumer;

@Mixin(CompassItem.class)
public abstract class CompassItemMixin extends Item {

    protected CompassItemMixin(Item.Properties properties) {
        super(properties);
    }

    @SuppressWarnings("deprecation")
    @Override public void appendHoverText(ItemStack stack, Item.TooltipContext context, TooltipDisplay display, Consumer<Component> builder, TooltipFlag tooltipFlag) {
        super.appendHoverText(stack, context, display, builder, tooltipFlag);
        LodestoneTracker tracker = stack.get(DataComponents.LODESTONE_TRACKER);
        if (tracker != null) {
            tracker.target().ifPresent(target -> PositionTooltip.append(builder, target.pos()));
        }
    }

}