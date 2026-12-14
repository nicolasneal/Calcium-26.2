package net.nicolas.calcium.mixin.screens.guis;

import net.minecraft.client.gui.screens.inventory.MerchantScreen;
import net.minecraft.world.item.trading.MerchantOffer;
import net.nicolas.calcium.screen.TradeButtonAccess;
import net.nicolas.calcium.screen.TradeSelectionAccess;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

@Mixin(targets = "net.minecraft.client.gui.screens.inventory.MerchantScreen$TradeOfferButton")
public abstract class TradeOfferButtonMixin implements TradeButtonAccess {

    @Shadow @Final MerchantScreen this$0;
    @Shadow @Final private MerchantOffer offer;

    @Override public boolean calcium$isSelected() {
        TradeSelectionAccess selection = (TradeSelectionAccess) this.this$0;
        return selection.calcium$hasSelectedTrade() && this.this$0.getMenu().getOffers().indexOf(this.offer) == selection.calcium$getShopItem();
    }

    @ModifyVariable(method = "extractContents", at = @At("STORE"), ordinal = 0)
    private int calcium$raiseOfferContents(int y) {
        return y - 1;
    }

    @ModifyArg(method = {"extractContents", "extractAndDecorateCostA"}, at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/GuiGraphicsExtractor;itemDecorations(Lnet/minecraft/client/gui/Font;Lnet/minecraft/world/item/ItemStack;II)V"), index = 3)
    private int calcium$raiseOfferCounts(int y) {
        return y - 1;
    }

    @ModifyArg(method = "extractAndDecorateCostA", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/GuiGraphicsExtractor;itemDecorations(Lnet/minecraft/client/gui/Font;Lnet/minecraft/world/item/ItemStack;IILjava/lang/String;)V"), index = 3)
    private int calcium$raiseDiscountCounts(int y) {
        return y - 1;
    }

}