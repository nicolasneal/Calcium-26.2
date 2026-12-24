package net.nicolas.calcium.core.client.particle;

import net.minecraft.util.Mth;

import java.util.Map;

public record ParticleFadeProfile(float entranceDecay, int entranceStyle, float exitDuration, int exitStyle) {

    public static final int SIZE = 1;
    public static final int FADE = 2;
    private static final int BOTH = SIZE | FADE;
    private static final double FINISHED_DECAY = Math.log(0.04F);
    private static final float NEGLIGIBLE_DECAY = -9.0F;
    private static final int DECAY_STEPS = 1024;
    private static final float DECAY_SCALE = DECAY_STEPS / NEGLIGIBLE_DECAY;
    private static final float[] DECAY_TABLE = createDecayTable();
    private static final ParticleFadeProfile NONE = create(0.0F, SIZE, 0.0F, SIZE);

    private static final Map<String, ParticleFadeProfile> PROFILES = Map.ofEntries(
            Map.entry("BaseAshSmokeParticle", create(0.25F, SIZE, 0.2F, FADE)),
            Map.entry("BreakingItemParticle", create(0.0F, SIZE, 0.35F, FADE)),
            Map.entry("BubbleColumnUpParticle", create(0.2F, SIZE, 0.0F, SIZE)),
            Map.entry("BubbleParticle", create(0.35F, SIZE, 0.0F, SIZE)),
            Map.entry("CampfireSmokeParticle", create(0.15F, SIZE, 0.0F, SIZE)),
            Map.entry("CritParticle", create(0.45F, SIZE, 0.3F, FADE)),
            Map.entry("DragonBreathParticle", create(0.2F, SIZE, 0.2F, FADE)),
            Map.entry("DripParticle$CoolingDripHangParticle", create(0.15F, SIZE, 0.0F, SIZE)),
            Map.entry("DripParticle$DripHangParticle", create(0.5F, SIZE, 0.0F, SIZE)),
            Map.entry("DripParticle$DripLandParticle", create(0.0F, SIZE, 0.075F, FADE)),
            Map.entry("DustParticleBase", create(0.25F, SIZE, 0.2F, FADE)),
            Map.entry("EmissiveRisingParticle", create(0.75F, SIZE, 0.5F, FADE)),
            Map.entry("ExplodeParticle", create(0.2F, SIZE, 0.35F, FADE)),
            Map.entry("FallingParticle", create(0.25F, SIZE, 0.1F, FADE)),
            Map.entry("FlameParticle", create(0.15F, SIZE, 0.0F, SIZE)),
            Map.entry("FlyStraightTowardsParticle", create(0.3F, SIZE, 0.3F, FADE)),
            Map.entry("GeyserBaseParticle", create(0.75F, SIZE, 0.65F, SIZE)),
            Map.entry("GeyserPlumeParticle", create(0.75F, SIZE, 0.375F, SIZE)),
            Map.entry("GlowParticle", create(0.375F, SIZE, 0.25F, FADE)),
            Map.entry("GustParticle", create(0.675F, SIZE, 0.35F, BOTH)),
            Map.entry("HeartParticle", create(0.25F, SIZE, 0.15F, FADE)),
            Map.entry("NoteParticle", create(0.375F, SIZE, 0.4F, FADE)),
            Map.entry("PlayerCloudParticle", create(0.675F, SIZE, 0.25F, FADE)),
            Map.entry("PortalParticle", create(0.25F, FADE, 0.35F, BOTH)),
            Map.entry("SculkChargeParticle", create(0.375F, SIZE, 0.3F, FADE)),
            Map.entry("SculkChargePopParticle", create(0.35F, SIZE, 0.3F, FADE)),
            Map.entry("SimpleVerticalParticle", create(0.25F, SIZE, 0.15F, FADE)),
            Map.entry("SnowflakeParticle", create(0.45F, SIZE, 0.25F, FADE)),
            Map.entry("SpellParticle", create(0.35F, SIZE, 0.375F, FADE)),
            Map.entry("SquidInkParticle", create(0.25F, SIZE, 0.175F, FADE)),
            Map.entry("SulfurBubbleParticle", create(0.35F, SIZE, 0.0F, SIZE)),
            Map.entry("SuspendedParticle", create(0.15F, SIZE, 0.3F, FADE)),
            Map.entry("TerrainParticle", create(0.0F, SIZE, 0.35F, FADE)),
            Map.entry("TrailParticle", create(0.35F, SIZE, 0.35F, FADE)),
            Map.entry("TrialSpawnerDetectionParticle", create(0.15F, SIZE, 0.35F, FADE)),
            Map.entry("VibrationSignalParticle", create(0.75F, SIZE, 0.0F, SIZE)),
            Map.entry("WakeParticle", create(0.3F, SIZE, 0.65F, FADE)),
            Map.entry("WaterCurrentDownParticle", create(0.35F, SIZE, 0.0F, SIZE)),
            Map.entry("WaterDropParticle", create(0.3F, SIZE, 0.85F, FADE))
    );

    private static final ClassValue<ParticleFadeProfile> BY_CLASS = new ClassValue<>() {

        @Override protected ParticleFadeProfile computeValue(Class<?> type) {
            return find(type);
        }

    };

    public static ParticleFadeProfile of(Class<?> type) {
        return BY_CLASS.get(type);
    }

    public boolean hasEntrance() {
        return this.entranceDecay < 0.0F;
    }

    public boolean hasExit() {
        return this.exitDuration > 0.0F;
    }

    public float entranceScale(float lived) {
        float decay = this.entranceDecay * lived;
        return decay < NEGLIGIBLE_DECAY ? 1.0F : 1.0F - exp(decay);
    }

    public static float exitScale(float progress) {
        return exp((float) FINISHED_DECAY * progress);
    }

    private static float exp(float decay) {
        float position = Math.min(decay * DECAY_SCALE, DECAY_STEPS - 1);
        int index = (int) position;
        return Mth.lerp(position - index, DECAY_TABLE[index], DECAY_TABLE[index + 1]);
    }

    private static float[] createDecayTable() {
        float[] table = new float[DECAY_STEPS + 1];

        for (int i = 0; i < table.length; i++) {
            table[i] = (float) Math.exp(i / DECAY_SCALE);
        }

        return table;
    }

    private static ParticleFadeProfile create(float entranceRate, int entranceStyle, float exitRate, int exitStyle) {
        float entranceDecay = (float) Math.log(1.0F - entranceRate);
        float exitDuration = exitRate > 0.0F ? (float) (FINISHED_DECAY / Math.log(1.0F - exitRate)) : 0.0F;
        return new ParticleFadeProfile(entranceDecay, entranceStyle, exitDuration, exitStyle);
    }

    private static ParticleFadeProfile find(Class<?> type) {
        for (Class<?> current = type; current != null; current = current.getSuperclass()) {
            String name = current.getName();
            ParticleFadeProfile profile = PROFILES.get(name.substring(name.lastIndexOf('.') + 1));
            if (profile != null) {
                return profile;
            }
        }

        return NONE;
    }

}