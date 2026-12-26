package net.nicolas.calcium.sound;

import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.item.JukeboxSong;
import net.minecraft.world.level.block.sounds.BlockSoundSet;

    // This class stores the mod's sound event and sound group registrations.

public final class ModSoundGroups {

    // BLOCKS

    public static final SoundEvent CHORUS_PLANKS_BREAK = register("block.chorus_planks.break");
    public static final SoundEvent CHORUS_PLANKS_STEP = register("block.chorus_planks.step");
    public static final ResourceKey<BlockSoundSet> CHORUS_PLANKS = soundSet("chorus_planks");

    public static final SoundEvent CHORUS_DOOR_OPEN = register("block.chorus_door.open");
    public static final SoundEvent CHORUS_DOOR_CLOSE = register("block.chorus_door.close");

    public static final SoundEvent CHORUS_TRAPDOOR_OPEN = register("block.chorus_trapdoor.open");
    public static final SoundEvent CHORUS_TRAPDOOR_CLOSE = register("block.chorus_trapdoor.close");

    public static final SoundEvent CHORUS_FENCE_GATE_OPEN = register("block.chorus_fence_gate.open");

    public static final SoundEvent ALGAL_SAND_BREAK = register("block.algal_sand.break");
    public static final SoundEvent ALGAL_SAND_PLACE = register("block.algal_sand.place");
    public static final ResourceKey<BlockSoundSet> ALGAL_SAND = soundSet("algal_sand");

    public static final SoundEvent SILT_BREAK = register("block.silt.break");
    public static final SoundEvent SILT_STEP = register("block.silt.step");
    public static final ResourceKey<BlockSoundSet> SILT = soundSet("silt");

    public static final SoundEvent BLACKSTONE_BREAK = registerVanilla("block.blackstone.break");
    public static final SoundEvent BLACKSTONE_STEP = registerVanilla("block.blackstone.step");
    public static final ResourceKey<BlockSoundSet> BLACKSTONE = soundSet("blackstone");

    public static final SoundEvent SOULSLATE_PLACE = register("block.soulslate.place");
    public static final SoundEvent SOULSLATE_BREAK = register("block.soulslate.break");
    public static final SoundEvent SOULSLATE_STEP = register("block.soulslate.step");
    public static final ResourceKey<BlockSoundSet> SOULSLATE = soundSet("soulslate");

    public static final SoundEvent QUARTZ_BREAK = registerVanilla("block.quartz.break");
    public static final ResourceKey<BlockSoundSet> QUARTZ = soundSet("quartz");

    public static final SoundEvent END_STONE_BREAK = registerVanilla("block.end_stone.break");
    public static final SoundEvent END_STONE_STEP = registerVanilla("block.end_stone.step");
    public static final ResourceKey<BlockSoundSet> END_STONE = soundSet("end_stone");

    public static final SoundEvent MIRESTONE_PLACE = register("block.mirestone.place");
    public static final SoundEvent MIRESTONE_BREAK = register("block.mirestone.break");
    public static final SoundEvent MIRESTONE_STEP = register("block.mirestone.step");
    public static final ResourceKey<BlockSoundSet> MIRESTONE = soundSet("mirestone");

    public static final SoundEvent VERADITE_BREAK = register("block.veradite.break");
    public static final SoundEvent VERADITE_STEP = register("block.veradite.step");
    public static final ResourceKey<BlockSoundSet> VERADITE = soundSet("veradite");

    public static final SoundEvent VERADITE_BRICKS_BREAK = register("block.veradite_bricks.break");
    public static final SoundEvent VERADITE_BRICKS_STEP = register("block.veradite_bricks.step");
    public static final ResourceKey<BlockSoundSet> VERADITE_BRICKS = soundSet("veradite_bricks");

    public static final SoundEvent KURODITE_BREAK = register("block.kurodite.break");
    public static final SoundEvent KURODITE_STEP = register("block.kurodite.step");
    public static final ResourceKey<BlockSoundSet> KURODITE = soundSet("kurodite");

    public static final SoundEvent KURODITE_BRICKS_BREAK = register("block.kurodite_bricks.break");
    public static final SoundEvent KURODITE_BRICKS_STEP = register("block.kurodite_bricks.step");
    public static final ResourceKey<BlockSoundSet> KURODITE_BRICKS = soundSet("kurodite_bricks");

    public static final SoundEvent BLOODSTONE_BREAK = register("block.bloodstone.break");
    public static final SoundEvent BLOODSTONE_STEP = register("block.bloodstone.step");
    public static final ResourceKey<BlockSoundSet> BLOODSTONE = soundSet("bloodstone");

    public static final SoundEvent BLOODSTONE_BRICKS_BREAK = register("block.bloodstone_bricks.break");
    public static final ResourceKey<BlockSoundSet> BLOODSTONE_BRICKS = soundSet("bloodstone_bricks");

    public static final SoundEvent PURPUR_BREAK = registerVanilla("block.purpur.break");
    public static final SoundEvent PURPUR_STEP = registerVanilla("block.purpur.step");
    public static final ResourceKey<BlockSoundSet> PURPUR = soundSet("purpur");

    public static final SoundEvent GOLD_CHAIN_BREAK = register("block.gold_chain.break");
    public static final SoundEvent GOLD_CHAIN_STEP = register("block.gold_chain.step");
    public static final ResourceKey<BlockSoundSet> GOLD_CHAIN = soundSet("gold_chain");

    public static final SoundEvent SHADOLINE_BREAK = register("block.shadoline.break");
    public static final SoundEvent SHADOLINE_PLACE = register("block.shadoline.place");
    public static final SoundEvent SHADOLINE_STEP = register("block.shadoline.step");
    public static final ResourceKey<BlockSoundSet> SHADOLINE = soundSet("shadoline");

    public static final SoundEvent SHADOLINE_CHAIN_BREAK = register("block.shadoline_chain.break");
    public static final SoundEvent SHADOLINE_CHAIN_STEP = register("block.shadoline_chain.step");
    public static final ResourceKey<BlockSoundSet> SHADOLINE_CHAIN = soundSet("shadoline_chain");

    public static final SoundEvent OBSIDIAN_BREAK = registerVanilla("block.obsidian.break");
    public static final SoundEvent OBSIDIAN_PLACE = registerVanilla("block.obsidian.place");
    public static final SoundEvent OBSIDIAN_STEP = registerVanilla("block.obsidian.step");
    public static final ResourceKey<BlockSoundSet> OBSIDIAN = soundSet("obsidian");

    public static final SoundEvent MAGMA_BREAK = registerVanilla("block.magma.break");
    public static final SoundEvent MAGMA_STEP = registerVanilla("block.magma.step");
    public static final ResourceKey<BlockSoundSet> MAGMA = soundSet("magma");

    public static final SoundEvent GLOWSTONE_BREAK = registerVanilla("block.glowstone.break");
    public static final SoundEvent GLOWSTONE_PLACE = registerVanilla("block.glowstone.place");
    public static final ResourceKey<BlockSoundSet> GLOWSTONE = soundSet("glowstone");

    public static final SoundEvent END_STONE_SHADOLINE_ORE_BREAK = register("block.end_stone_shadoline_ore.break");
    public static final SoundEvent END_STONE_SHADOLINE_ORE_STEP = register("block.end_stone_shadoline_ore.step");
    public static final ResourceKey<BlockSoundSet> END_STONE_SHADOLINE_ORE = soundSet("end_stone_shadoline_ore");

    public static final SoundEvent MIRESTONE_SHADOLINE_ORE_PLACE = register("block.mirestone_shadoline_ore.place");
    public static final SoundEvent MIRESTONE_SHADOLINE_ORE_BREAK = register("block.mirestone_shadoline_ore.break");
    public static final SoundEvent MIRESTONE_SHADOLINE_ORE_STEP = register("block.mirestone_shadoline_ore.step");
    public static final ResourceKey<BlockSoundSet> MIRESTONE_SHADOLINE_ORE = soundSet("mirestone_shadoline_ore");

    public static final SoundEvent PALLID_MAGNIA_PLACE = register("block.pallid_magnia.place");
    public static final SoundEvent PALLID_MAGNIA_BREAK = register("block.pallid_magnia.break");
    public static final SoundEvent PALLID_MAGNIA_STEP = register("block.pallid_magnia.step");
    public static final ResourceKey<BlockSoundSet> PALLID_MAGNIA = soundSet("pallid_magnia");

    public static final SoundEvent UMBRAL_MAGNIA_PLACE = register("block.umbral_magnia.place");
    public static final SoundEvent UMBRAL_MAGNIA_BREAK = register("block.umbral_magnia.break");
    public static final SoundEvent UMBRAL_MAGNIA_STEP = register("block.umbral_magnia.step");
    public static final ResourceKey<BlockSoundSet> UMBRAL_MAGNIA = soundSet("umbral_magnia");

    public static final SoundEvent END_GROWTH_BREAK = register("block.end_growth.break");
    public static final ResourceKey<BlockSoundSet> END_GROWTH = soundSet("end_growth");

    public static final SoundEvent WISP_BREAK = register("block.wisp.break");
    public static final ResourceKey<BlockSoundSet> WISP = soundSet("wisp");

    public static final SoundEvent FLOWERING_WISP_BREAK = register("block.flowering_wisp.break");
    public static final ResourceKey<BlockSoundSet> FLOWERING_WISP = soundSet("flowering_wisp");

    public static final SoundEvent BLINKVINE_PLACE = register("block.blinkvine.place");
    public static final ResourceKey<BlockSoundSet> BLINKVINE = soundSet("blinkvine");

    public static final SoundEvent CHORUS_FLOWER_BREAK = registerVanilla("block.chorus_flower.break");
    public static final SoundEvent CHORUS_FLOWER_IDLE = registerVanilla("block.chorus_flower.idle");
    public static final ResourceKey<BlockSoundSet> CHORUS_FLOWER = soundSet("chorus_flower");

    public static final SoundEvent CHORUS_STALK_BREAK = registerVanilla("block.chorus_stalk.break");
    public static final SoundEvent CHORUS_STALK_STEP = registerVanilla("block.chorus_stalk.step");
    public static final ResourceKey<BlockSoundSet> CHORUS_STALK = soundSet("chorus_stalk");

    public static final SoundEvent END_ROD_PLACE = registerVanilla("block.end_rod.place");
    public static final ResourceKey<BlockSoundSet> END_ROD = soundSet("end_rod");

    public static final SoundEvent END_GATEWAY_BREAK = registerVanilla("block.end_gateway.break");
    public static final ResourceKey<BlockSoundSet> END_GATEWAY = soundSet("end_gateway");

    public static final SoundEvent CHORUS_HANGING_SIGN_BREAK = register("block.chorus_hanging_sign.break");
    public static final SoundEvent CHORUS_HANGING_SIGN_STEP = register("block.chorus_hanging_sign.step");
    public static final ResourceKey<BlockSoundSet> CHORUS_HANGING_SIGN = soundSet("chorus_hanging_sign");

    public static final SoundEvent CAKE_ROLL_EAT = register("block.cake_roll.eat");
    public static final SoundEvent CAKE_ROLL_PLACE = register("block.cake_roll.place");
    public static final SoundEvent CAKE_ROLL_STEP = register("block.cake_roll.step");
    public static final ResourceKey<BlockSoundSet> CAKE_ROLL = soundSet("cake_roll");

    public static final SoundEvent MONITOR_STATIC = register("block.monitor.static");

    public static final SoundEvent TNT_BREAK = registerVanilla("block.tnt.break");
    public static final SoundEvent TNT_STEP = registerVanilla("block.tnt.step");
    public static final ResourceKey<BlockSoundSet> TNT = soundSet("tnt");

    public static final SoundEvent LAMP_BREAK = registerVanilla("block.lamp.break");
    public static final SoundEvent LAMP_PLACE = registerVanilla("block.lamp.place");
    public static final ResourceKey<BlockSoundSet> LAMP = soundSet("lamp");

    public static final SoundEvent LAMP_ON = registerVanilla("block.lamp.on");
    public static final SoundEvent LAMP_OFF = registerVanilla("block.lamp.off");

    // ITEMS

    public static final SoundEvent WRENCH_SELECT = register("item.wrench.select");
    public static final SoundEvent WRENCH_USE = register("item.wrench.use");

    public static final SoundEvent ECTOPLASM_BUCKET_EMPTY = register("item.bucket.empty_ectoplasm");
    public static final SoundEvent ECTOPLASM_BUCKET_FILL = register("item.bucket.fill_ectoplasm");
    public static final SoundEvent ECTOPLASM_AMBIENT = register("block.ectoplasm.whispering");

    public static final SoundEvent SIGNAL_CARD_INSERT = register("item.signal_card.insert");
    public static final SoundEvent SIGNAL_CARD_EJECT = register("item.signal_card.eject");

    // ENTITIES

    public static final SoundEvent SEA_COW_AMBIENT = register("entity.sea_cow.ambient");
    public static final SoundEvent SEA_COW_AMBIENT_LAND = register("entity.sea_cow.ambient_land");
    public static final SoundEvent SEA_COW_BABY_AMBIENT = register("entity.sea_cow.baby_ambient");
    public static final SoundEvent SEA_COW_BABY_AMBIENT_LAND = register("entity.sea_cow.baby_ambient_land");
    public static final SoundEvent SEA_COW_HURT = register("entity.sea_cow.hurt");
    public static final SoundEvent SEA_COW_HURT_LAND = register("entity.sea_cow.hurt_land");
    public static final SoundEvent SEA_COW_BABY_HURT = register("entity.sea_cow.baby_hurt");
    public static final SoundEvent SEA_COW_BABY_HURT_LAND = register("entity.sea_cow.baby_hurt_land");
    public static final SoundEvent SEA_COW_DEATH = register("entity.sea_cow.death");
    public static final SoundEvent SEA_COW_DEATH_LAND = register("entity.sea_cow.death_land");
    public static final SoundEvent SEA_COW_BABY_DEATH = register("entity.sea_cow.baby_death");
    public static final SoundEvent SEA_COW_BABY_DEATH_LAND = register("entity.sea_cow.baby_death_land");
    public static final SoundEvent SEA_COW_STEP = register("entity.sea_cow.step");
    public static final SoundEvent SEA_COW_MILK = register("entity.sea_cow.milk");

    public static final SoundEvent GIANT_CLAM_HURT = register("entity.giant_clam.hurt");
    public static final SoundEvent GIANT_CLAM_HURT_LAND = register("entity.giant_clam.hurt_land");
    public static final SoundEvent GIANT_CLAM_DEATH = register("entity.giant_clam.death");
    public static final SoundEvent GIANT_CLAM_DEATH_LAND = register("entity.giant_clam.death_land");
    public static final SoundEvent GIANT_CLAM_BUBBLES = register("entity.giant_clam.bubbles");

    public static final SoundEvent SHULKER_BULLET_LOOP = registerVanilla("entity.shulker_bullet.loop");

    // MUSIC DISCS

    public static final SoundEvent MUSIC_DISC_BLISS = register("music.jukebox.bliss");
    public static final SoundEvent MUSIC_DISC_DECAY = register("music.jukebox.decay");
    public static final SoundEvent MUSIC_DISC_GLARE = register("music.jukebox.glare");
    public static final SoundEvent MUSIC_DISC_EPILOGUE = register("music.jukebox.epilogue");

    public static final ResourceKey<JukeboxSong> BLISS = ResourceKey.create(Registries.JUKEBOX_SONG, Identifier.fromNamespaceAndPath("calcium", "bliss"));
    public static final ResourceKey<JukeboxSong> DECAY = ResourceKey.create(Registries.JUKEBOX_SONG, Identifier.fromNamespaceAndPath("calcium", "decay"));
    public static final ResourceKey<JukeboxSong> GLARE = ResourceKey.create(Registries.JUKEBOX_SONG, Identifier.fromNamespaceAndPath("calcium", "glare"));
    public static final ResourceKey<JukeboxSong> EPILOGUE = ResourceKey.create(Registries.JUKEBOX_SONG, Identifier.fromNamespaceAndPath("calcium", "epilogue"));

    private ModSoundGroups() {}

    private static ResourceKey<BlockSoundSet> soundSet(String name) {
        return ResourceKey.create(Registries.BLOCK_SOUND_SET, Identifier.fromNamespaceAndPath("calcium", name));
    }

    private static SoundEvent register(String name) {
        Identifier id = Identifier.fromNamespaceAndPath("calcium", name);
        return Registry.register(BuiltInRegistries.SOUND_EVENT, id, SoundEvent.createVariableRangeEvent(id));
    }

    private static SoundEvent registerVanilla(String name) {
        Identifier id = Identifier.withDefaultNamespace(name);
        return Registry.register(BuiltInRegistries.SOUND_EVENT, id, SoundEvent.createVariableRangeEvent(id));
    }

    public static void initialize() {}

}