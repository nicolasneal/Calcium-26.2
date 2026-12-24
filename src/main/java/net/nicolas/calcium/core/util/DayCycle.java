package net.nicolas.calcium.core.util;

import net.minecraft.network.protocol.game.ClientboundUpdateMobEffectPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.level.gamerules.GameRules;
import net.minecraft.world.level.saveddata.WeatherData;
import net.nicolas.calcium.mixin.accessors.LivingEntityInvoker;

public final class DayCycle {

    public static final int DAY_TICKS = 24000;
    public static final int MORNING_START = 23000;

    public static final float BASE_RATE = 1.0F / 3.0F;

    public static final float SLEEP_RATE = 100.0F;
    public static final int SLEEP_RAMP_TICKS = 60;
    public static final int WAKE_TICK = 23480;
    public static final int SLEEP_EASE_OUT_TICKS = 60;
    private static final float EASE_OUT_DISTANCE = (float) (SLEEP_EASE_OUT_TICKS * Math.sqrt(BASE_RATE * (SLEEP_RATE - BASE_RATE)) / Math.atan(Math.sqrt((SLEEP_RATE - BASE_RATE) / BASE_RATE)));

    public static final boolean WEATHER_EFFECT = true;
    public static final boolean POTION_EFFECT = true;
    public static final boolean HUNGER_EFFECT = true;
    public static final boolean BLOCK_ENTITY_EFFECT = true;

    private DayCycle() {
    }

    public static float sleepRate(int asleepTicks, long timeOfDay) {
        float easeIn = SLEEP_RAMP_TICKS <= 0 ? 1.0F : smooth((float) asleepTicks / SLEEP_RAMP_TICKS);
        float remaining = Math.floorMod(WAKE_TICK - timeOfDay, (long) DAY_TICKS) / EASE_OUT_DISTANCE;
        float easeOut = SLEEP_EASE_OUT_TICKS <= 0 ? 1.0F : Math.min(1.0F, remaining) * Math.min(1.0F, remaining);
        return BASE_RATE + (SLEEP_RATE - BASE_RATE) * Math.min(easeIn, easeOut);
    }

    private static float smooth(float progress) {
        float clamped = Math.max(0.0F, Math.min(1.0F, progress));
        return clamped * clamped * (3.0F - 2.0F * clamped);
    }

    public static void applyEffects(ServerLevel level, int extraTicks) {
        if (WEATHER_EFFECT) {
            progressWeather(level, extraTicks);
        }
        if (POTION_EFFECT || HUNGER_EFFECT) {
            for (ServerPlayer player : level.players()) {
                if (!player.isSleeping()) {
                    continue;
                }
                if (POTION_EFFECT) {
                    progressPotions(player, extraTicks);
                }
                if (HUNGER_EFFECT) {
                    for (int i = 0; i < extraTicks; i++) {
                        player.getFoodData().tick(player);
                    }
                }
            }
        }
        if (BLOCK_ENTITY_EFFECT) {
            for (int i = 0; i < extraTicks; i++) {
                level.tickBlockEntities();
            }
        }
    }

    public static void clearWeatherAtMorning(ServerLevel level) {
        if (level.getGameRules().get(GameRules.ADVANCE_WEATHER) && level.isRaining()) {
            level.resetWeatherCycle();
        }
    }

    private static void progressWeather(ServerLevel level, int extraTicks) {
        if (!level.getGameRules().get(GameRules.ADVANCE_WEATHER)) {
            return;
        }
        WeatherData weather = level.getWeatherData();
        if (weather.getClearWeatherTime() > 0) {
            weather.setClearWeatherTime(Math.max(1, weather.getClearWeatherTime() - extraTicks));
            return;
        }
        if (weather.getThunderTime() > 0) {
            weather.setThunderTime(Math.max(1, weather.getThunderTime() - extraTicks));
        }
        if (weather.getRainTime() > 0) {
            weather.setRainTime(Math.max(1, weather.getRainTime() - extraTicks));
        }
    }

    private static void progressPotions(ServerPlayer player, int extraTicks) {
        LivingEntityInvoker invoker = (LivingEntityInvoker) (Object) player;
        for (int i = 0; i < extraTicks; i++) {
            invoker.calcium$tickEffects();
        }
        for (MobEffectInstance effect : player.getActiveEffects()) {
            player.connection.send(new ClientboundUpdateMobEffectPacket(player.getId(), effect, false));
        }
    }

}