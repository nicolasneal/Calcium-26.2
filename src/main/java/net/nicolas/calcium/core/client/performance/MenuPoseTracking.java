package net.nicolas.calcium.core.client.performance;

import com.mojang.blaze3d.systems.RenderSystem;

public final class MenuPoseTracking {

    private static boolean renderingWorld;

    private MenuPoseTracking() {}

    public static boolean isNeeded() {
        return !renderingWorld && RenderSystem.isOnRenderThread();
    }

    public static void setRenderingWorld(boolean renderingWorld) {
        MenuPoseTracking.renderingWorld = renderingWorld;
    }

}