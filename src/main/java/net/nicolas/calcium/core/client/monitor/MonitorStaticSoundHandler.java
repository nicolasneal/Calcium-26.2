package net.nicolas.calcium.core.client.monitor;

import net.minecraft.client.Minecraft;
import net.minecraft.client.sounds.SoundManager;
import net.minecraft.core.BlockPos;
import net.nicolas.calcium.block.custom.MonitorBlock;
import net.nicolas.calcium.block.entity.MonitorBlockEntity;

import java.util.HashMap;
import java.util.Map;

public final class MonitorStaticSoundHandler {

    private static final int CHECK_INTERVAL = 20;
    private static final Map<BlockPos, MonitorStaticSound> ACTIVE = new HashMap<>();

    private MonitorStaticSoundHandler() {}

    public static void tick(MonitorBlockEntity monitor) {
        SoundManager soundManager = Minecraft.getInstance().getSoundManager();
        BlockPos pos = monitor.getBlockPos();
        boolean shouldPlay = MonitorBlock.showsStatic(monitor.getBlockState());

        MonitorStaticSound existing = ACTIVE.get(pos);
        if (existing != null && (existing.isStopped() || isDueForCheck(monitor) && !soundManager.isActive(existing))) {
            ACTIVE.remove(pos);
            existing = null;
        }

        if (shouldPlay && existing == null) {
            MonitorStaticSound sound = new MonitorStaticSound(pos);
            ACTIVE.put(pos, sound);
            soundManager.play(sound);
        }
    }

    private static boolean isDueForCheck(MonitorBlockEntity monitor) {
        return monitor.getLevel() != null && monitor.getLevel().getGameTime() % CHECK_INTERVAL == 0;
    }

    public static void reset() {
        ACTIVE.clear();
    }

}