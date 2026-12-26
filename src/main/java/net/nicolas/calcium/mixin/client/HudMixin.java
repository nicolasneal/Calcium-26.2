package net.nicolas.calcium.mixin.client;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.mojang.blaze3d.platform.Window;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.GuiPipeline;
import net.minecraft.client.gui.Hud;
import net.minecraft.client.gui.components.PlayerTabOverlay;
import net.minecraft.client.gui.screens.LevelLoadingScreen;
import net.minecraft.client.gui.screens.PauseScreen;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.options.OptionsScreen;
import net.minecraft.client.gui.screens.options.OptionsSubScreen;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.util.Util;
import net.nicolas.calcium.core.client.HudModeAccess;
import net.nicolas.calcium.core.client.viewfinder.ViewfinderController;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyConstant;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Hud.class)
public abstract class HudMixin implements HudModeAccess {

    @Shadow private boolean isHidden;

    @Shadow private void extractHotbarAndDecorations(GuiGraphicsExtractor graphics) {}

    @Shadow private void extractChat(GuiGraphicsExtractor graphics) {}

    @Shadow private void extractCameraOverlays(GuiGraphicsExtractor graphics) {}

    @Shadow @Final private PlayerTabOverlay tabList;

    @Unique private static final int NORMAL_MODE = 0;
    @Unique private static final int HAND_MODE = 1;
    @Unique private static final int MODE_COUNT = 3;
    @Unique private int calcium$hudMode;

    @Override public boolean calcium$isHandMode() {
        return this.calcium$hudMode == HAND_MODE;
    }

    @ModifyConstant(method = "extractSleepOverlay", constant = @Constant(floatValue = 220.0F))
    private float calcium$lighterSleepOverlay(float original) {
        return 153.0F;
    }

    @Inject(method = "toggle", at = @At("HEAD"), cancellable = true)
    private void calcium$cycleHudModes(CallbackInfo ci) {
        this.calcium$hudMode = (this.calcium$hudMode + 1) % MODE_COUNT;
        this.isHidden = this.calcium$hudMode != NORMAL_MODE;
        ci.cancel();
    }

    @Inject(method = "isHidden", at = @At("HEAD"), cancellable = true)
    private void calcium$showDebugInHandMode(CallbackInfoReturnable<Boolean> cir) {
        if (this.calcium$hudMode == HAND_MODE) {
            cir.setReturnValue(false);
        }
    }

    @Inject(method = "extractRenderState", at = @At("TAIL"))
    private void calcium$showHandInHandMode(GuiGraphicsExtractor graphics, CallbackInfo ci) {
        if (this.calcium$hudMode == HAND_MODE) {
            Minecraft minecraft = Minecraft.getInstance();
            minecraft.gameRenderer.gameRenderState().guiRenderState.isHudHidden = false;
            if (!(minecraft.gui.screen() instanceof LevelLoadingScreen)) {
                this.extractCameraOverlays(graphics);
                graphics.nextStratum();
                this.extractHotbarAndDecorations(graphics);
                this.extractChat(graphics);
                this.tabList.extractRenderState(graphics);
            }
        }
    }

    // Hide Crosshair in Pause Menu

    @Inject(method = "extractCrosshair", at = @At("HEAD"), cancellable = true)
    private void calcium$hideCrosshairInMenus(GuiGraphicsExtractor graphics, CallbackInfo ci) {
        Screen screen = Minecraft.getInstance().gui.screen();
        if (screen instanceof PauseScreen || screen instanceof OptionsScreen || screen instanceof OptionsSubScreen) {
            ci.cancel();
        }
    }

    // Sub-Pixel Centered Crosshair

    @Redirect(method = "extractCrosshair", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/GuiGraphicsExtractor;blitSprite(Lnet/minecraft/client/gui/GuiPipeline;Lnet/minecraft/resources/Identifier;IIII)V", ordinal = 0))
    private void calcium$centerCrosshair(GuiGraphicsExtractor instance, GuiPipeline pipeline, Identifier sprite, int x, int y, int width, int height) {
        float guiScale = (float) Minecraft.getInstance().getWindow().getGuiScale();
        float centerX = Minecraft.getInstance().getWindow().getWidth() / guiScale / 2.0F;
        float centerY = Minecraft.getInstance().getWindow().getHeight() / guiScale / 2.0F;
        float preciseX = Math.round((centerX - width / 2.0F) * 4.0F) / 4.0F;
        float preciseY = Math.round((centerY - height / 2.0F) * 4.0F) / 4.0F;
        int baseX = Mth.floor(preciseX);
        int baseY = Mth.floor(preciseY);
        instance.pose().pushMatrix();
        instance.pose().translate(preciseX - baseX, preciseY - baseY);
        instance.blitSprite(pipeline, sprite, baseX, baseY, width, height);
        instance.pose().popMatrix();
    }

    @WrapMethod(method = "extractHotbarAndDecorations")
    private void calcium$hideHotbarInViewfinder(GuiGraphicsExtractor graphics, Operation<Void> original) {
        if (!ViewfinderController.isActive()) {
            original.call(graphics);
        }
    }

    @Unique private static final Identifier VIEWFINDER_SCOPE_LOCATION = Identifier.fromNamespaceAndPath("calcium", "textures/misc/viewfinder_scope.png");

    @Inject(method = "extractCameraOverlays", at = @At("TAIL"))
    private void calcium$viewfinderScopeOverlay(GuiGraphicsExtractor graphics, CallbackInfo ci) {
        if (!ViewfinderController.isActive()) {
            return;
        }
        int guiWidth = graphics.guiWidth();
        int guiHeight = graphics.guiHeight();
        int width = Mth.floor(Math.min(guiWidth, guiHeight) * 1.125F);
        int height = width;
        int left = (guiWidth - width) / 2;
        int top = (guiHeight - height) / 2;
        int right = left + width;
        int bottom = top + height;
        this.calcium$extractVhsLines(graphics);
        graphics.blit(GuiPipeline.TEXTURED, VIEWFINDER_SCOPE_LOCATION, left, top, 0.0F, 0.0F, width, height, width, height);
        graphics.fill(GuiPipeline.DEFAULT, 0, bottom, guiWidth, guiHeight, 0xFF000000);
        graphics.fill(GuiPipeline.DEFAULT, 0, 0, guiWidth, top, 0xFF000000);
        graphics.fill(GuiPipeline.DEFAULT, 0, top, left, bottom, 0xFF000000);
        graphics.fill(GuiPipeline.DEFAULT, right, top, guiWidth, bottom, 0xFF000000);
    }

    @Unique private void calcium$extractVhsLines(GuiGraphicsExtractor graphics) {
        Window window = Minecraft.getInstance().getWindow();
        float guiScale = (float) window.getGuiScale();
        int width = window.getWidth();
        int height = window.getHeight();
        int spacing = Math.max(3, height / 270);
        long millis = Util.getMillis();
        graphics.pose().pushMatrix();
        graphics.pose().scale(1.0F / guiScale, 1.0F / guiScale);
        for (int y = 0; y < height; y += spacing) {
            graphics.fill(GuiPipeline.DEFAULT, 0, y, width, y + spacing / 2, 0x30000000);
        }
        RandomSource random = RandomSource.create(millis / 80L);
        for (int i = 0; i < 4; i++) {
            int x = random.nextInt(width);
            int y = random.nextInt(height);
            int length = width / 8 + random.nextInt(width / 4 + 1);
            graphics.fill(GuiPipeline.DEFAULT, x, y, x + length, y + Math.max(1, spacing / 3), 0x16FFFFFF);
        }
        graphics.pose().popMatrix();
    }

}