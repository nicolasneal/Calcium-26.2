package net.nicolas.calcium.core.client;

import com.google.gson.JsonElement;
import com.google.gson.JsonPrimitive;
import com.mojang.blaze3d.platform.InputConstants;
import com.mojang.serialization.JsonOps;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.core.Holder;
import net.minecraft.core.SectionPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.attribute.EnvironmentAttribute;
import net.minecraft.world.attribute.EnvironmentAttributeMap;
import net.minecraft.world.attribute.EnvironmentAttributes;
import net.minecraft.world.attribute.modifier.AttributeModifier;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.BiomeSpecialEffects;
import net.nicolas.calcium.core.util.CalciumDirtColors;
import net.nicolas.calcium.mixin.accessors.BiomeAccessor;

import java.awt.Color;
import java.io.IOException;
import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.IdentityHashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class BiomeColorScreen extends Screen {

    public static final List<EnvironmentAttribute<?>> ATTRIBUTES = List.of(
        EnvironmentAttributes.SKY_COLOR,
        EnvironmentAttributes.FOG_COLOR,
        EnvironmentAttributes.WATER_FOG_COLOR,
        EnvironmentAttributes.CLOUD_COLOR,
        EnvironmentAttributes.SKY_LIGHT_COLOR,
        EnvironmentAttributes.BLOCK_LIGHT_TINT,
        EnvironmentAttributes.AMBIENT_LIGHT_COLOR,
        EnvironmentAttributes.SKY_LIGHT_FACTOR,
        EnvironmentAttributes.FOG_START_DISTANCE,
        EnvironmentAttributes.FOG_END_DISTANCE,
        EnvironmentAttributes.WATER_FOG_START_DISTANCE,
        EnvironmentAttributes.WATER_FOG_END_DISTANCE,
        EnvironmentAttributes.CLOUD_HEIGHT
    );

    private static final List<String> EFFECTS = List.of("water_color", "grass_color", "foliage_color", "dry_foliage_color", "dirt_color");

    private static final KeyMapping OPEN_KEY = new KeyMapping("Biome Colors", InputConstants.Type.KEYBOARD, InputConstants.KEY_B, KeyMapping.Category.MISC, 0);

    private static final Map<Biome, State> STATES = new IdentityHashMap<>();

    private static final int ROW_HEIGHT = 18;
    private static final int COLUMN_WIDTH = 264;
    private static final int BOX_OFFSET = 128;
    private static final int BOX_WIDTH = 62;
    private static final int SWATCH_OFFSET = BOX_WIDTH + 3;
    private static final int RESET_OFFSET = SWATCH_OFFSET + 17;
    private static final int TOGGLE_OFFSET = RESET_OFFSET + 16;
    private static final int SWATCH_SIZE = 14;
    private static final int PICKER_SIZE = 200;
    private static final int STRIP_WIDTH = 16;
    private static final int PICKER_WIDTH = PICKER_SIZE + 2 * STRIP_WIDTH + 16;
    private static final int PICKER_HEIGHT = PICKER_SIZE + 22;
    private static final long REDRAW_INTERVAL = 250L;

    private static final int NONE = 0;
    private static final int SHADE = 1;
    private static final int HUE = 2;
    private static final int OPACITY = 3;

    private final Identifier id;
    private final Biome biome;
    private final State state;
    private final List<Label> labels = new ArrayList<>();
    private String status = "";
    private final Set<String> originals = new HashSet<>();
    private final Map<String, EditBox> swatches = new LinkedHashMap<>();
    private final Map<String, EditBox> boxes = new LinkedHashMap<>();
    private String picked;
    private int dragging = NONE;
    private float hue;
    private float saturation;
    private float brightness;
    private float opacity;
    private boolean tintsDirty;
    private long lastRedraw;
    private boolean choosing;
    private String query = "";
    private final List<Holder.Reference<Biome>> matches = new ArrayList<>();
    private final List<Button> results = new ArrayList<>();
    private int scroll;
    private String importKey;

    private BiomeColorScreen(Identifier id, Biome biome) {
        super(Component.literal("Biome Colors"));
        this.id = id;
        this.biome = biome;
        this.state = STATES.computeIfAbsent(biome, State::new);
    }

    public static void register() {
        KeyMappingHelper.registerKeyMapping(OPEN_KEY);
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (OPEN_KEY.consumeClick()) {
                open(client);
            }
        });
    }

    private static void open(Minecraft client) {
        if (client.level == null || client.player == null || client.gui.screen() != null) {
            return;
        }
        client.level.getBiome(client.player.blockPosition()).unwrap().ifLeft(key ->
            client.gui.setScreen(new BiomeColorScreen(key.identifier(), client.level.getBiome(client.player.blockPosition()).value())));
    }

    @Override protected void init() {
        this.labels.clear();
        this.swatches.clear();
        this.boxes.clear();
        this.picked = null;
        this.dragging = NONE;
        this.results.clear();
        if (this.choosing) {
            this.initChooser();
            return;
        }

        int rows = Math.max(1, (this.height - 48) / ROW_HEIGHT);
        List<String> keys = keys();

        for (int i = 0; i < keys.size(); i++) {
            String key = keys.get(i);
            int x = 6 + i / rows * COLUMN_WIDTH;
            int y = 20 + i % rows * ROW_HEIGHT;
            this.labels.add(new Label(key.substring(key.indexOf('/') + 1), x, y + 4));

            EditBox box = new EditBox(this.font, x + BOX_OFFSET, y, BOX_WIDTH, 16, Component.literal(key));
            box.setMaxLength(16);
            box.setValue(Objects.requireNonNullElse(this.value(key), ""));
            box.setEditable(!this.originals.contains(key) && !this.state.locked.contains(key));
            box.setResponder(text -> this.edit(box, key, text.trim()));
            this.addRenderableWidget(box);
            this.boxes.put(key, box);
            if (!this.state.locked.contains(key)) {
                this.addRenderableWidget(Button.builder(Component.literal("R"), button -> box.setValue(this.state.saved.getOrDefault(key, ""))).bounds(x + BOX_OFFSET + RESET_OFFSET, y + 1, 14, 14).build()).active = !this.originals.contains(key);
                this.addRenderableWidget(Button.builder(Component.literal(this.originals.contains(key) ? "O" : "C"), button -> this.toggle(key)).bounds(x + BOX_OFFSET + TOGGLE_OFFSET, y + 1, 14, 14).build());
                this.addRenderableWidget(Button.builder(Component.literal("I"), button -> this.choose(true, key)).bounds(x + BOX_OFFSET + TOGGLE_OFFSET + 16, y + 1, 14, 14).build());
            }
            if ((key.endsWith("_color") || key.endsWith("_tint")) && !this.state.locked.contains(key)) {
                this.swatches.put(key, box);
            }
        }

        int bottom = 22 + Math.min(rows, keys.size()) * ROW_HEIGHT;
        boolean original = this.originals.containsAll(keys);
        this.addRenderableWidget(Button.builder(Component.literal("Save"), button -> this.save()).bounds(6, bottom, 60, 18).build()).active = !original;
        this.addRenderableWidget(Button.builder(Component.literal("Reset"), button -> this.reset()).bounds(70, bottom, 60, 18).build()).active = !original;
        this.addRenderableWidget(Button.builder(Component.literal(original ? "Showing: Original" : "Showing: Current"), button -> this.toggleAll(keys)).bounds(134, bottom, 110, 18).build());
        this.addRenderableWidget(Button.builder(Component.literal("Copy From"), button -> this.choose(true)).bounds(248, bottom, 80, 18).build());
    }

    private static List<String> keys() {
        List<String> keys = new ArrayList<>(EFFECTS);
        ATTRIBUTES.forEach(attribute -> keys.add(name(attribute)));
        return keys;
    }

    private void initChooser() {
        EditBox search = new EditBox(this.font, 6, 20, 220, 16, Component.literal("Search"));
        search.setValue(this.query);
        search.setResponder(text -> {
            this.query = text;
            this.filter();
        });
        this.addRenderableWidget(search);
        this.setInitialFocus(search);
        this.addRenderableWidget(Button.builder(Component.literal("Back"), button -> this.choose(false)).bounds(230, 19, 60, 18).build());
        this.filter();
    }

    private void choose(boolean choosing) {
        this.choose(choosing, null);
    }

    private void choose(boolean choosing, String key) {
        this.importKey = key;
        this.choosing = choosing;
        this.query = "";
        this.rebuildWidgets();
    }

    private void filter() {
        String text = this.query.trim().toLowerCase(Locale.ROOT).replace(' ', '_');
        this.matches.clear();
        this.minecraft.level.registryAccess().lookupOrThrow(Registries.BIOME).listElements()
            .filter(other -> other.value() != this.biome && other.key().identifier().toString().contains(text))
            .sorted(Comparator.comparing(other -> other.key().identifier().toString()))
            .forEach(this.matches::add);
        this.scroll = 0;
        this.list();
    }

    private int visibleResults() {
        return Math.max(1, (this.height - 44) / ROW_HEIGHT);
    }

    private void list() {
        this.results.forEach(this::removeWidget);
        this.results.clear();
        for (int i = this.scroll; i < Math.min(this.matches.size(), this.scroll + this.visibleResults()); i++) {
            Holder.Reference<Biome> other = this.matches.get(i);
            this.results.add(this.addRenderableWidget(Button.builder(Component.literal(other.key().identifier().toString()), button -> this.copy(other)).bounds(6, 40 + (i - this.scroll) * ROW_HEIGHT, 220, 16).build()));
        }
    }

    private void copy(Holder.Reference<Biome> other) {
        State source = STATES.computeIfAbsent(other.value(), State::new);
        String only = this.importKey;
        for (String key : keys()) {
            if (only != null && !key.equals(only) || this.state.locked.contains(key) || source.locked.contains(key)) {
                continue;
            }
            String text = source.current.get(key);
            if (text == null) {
                this.state.current.remove(key);
            } else {
                this.state.current.put(key, text);
            }
        }
        if (only == null) {
            this.originals.clear();
        } else {
            this.originals.remove(only);
        }
        this.apply(true);
        this.status = (only == null ? "copied " : "imported " + only.substring(only.indexOf('/') + 1) + " from ") + other.key().identifier();
        this.choose(false);
    }

    @Override public boolean mouseScrolled(double mouseX, double mouseY, double scrollX, double scrollY) {
        if (this.choosing) {
            this.scroll = Math.clamp(this.scroll - (long) Math.signum(scrollY) * 3, 0, Math.max(0, this.matches.size() - this.visibleResults()));
            this.list();
            return true;
        }
        return super.mouseScrolled(mouseX, mouseY, scrollX, scrollY);
    }

    @Override public void onClose() {
        if (this.choosing) {
            this.choose(false);
        } else {
            super.onClose();
        }
    }

    @Override public void extractRenderState(GuiGraphicsExtractor graphics) {
        super.extractRenderState(graphics);
        graphics.text(this.font, this.id + "  " + this.status, 6, 7, 0xFFFFFFFF);
        for (Label label : this.labels) {
            graphics.text(this.font, label.text, label.x, label.y, 0xFFFFFFFF);
        }
        this.swatches.forEach((key, box) -> {
            int x = box.getX() + SWATCH_OFFSET;
            int y = box.getY() + 1;
            String text = this.value(key);
            if (text != null && text.startsWith("#")) {
                graphics.fill(x, y, x + SWATCH_SIZE, y + SWATCH_SIZE, argb(text));
            }
            graphics.outline(x, y, SWATCH_SIZE, SWATCH_SIZE, key.equals(this.picked) ? 0xFFFFFF00 : 0xFFFFFFFF);
        });
        if (this.picked != null) {
            this.drawPicker(graphics);
        }
        if (this.tintsDirty && (this.dragging == NONE || System.currentTimeMillis() - this.lastRedraw >= REDRAW_INTERVAL)) {
            this.redraw();
        }
    }

    @Override public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        if (event.isLeftMouse()) {
            if (this.picked != null && inside(event.x(), event.y(), this.pickerX(), this.pickerY(), PICKER_WIDTH, PICKER_HEIGHT)) {
                this.dragging = this.region(event.x(), event.y());
                this.pick(event.x(), event.y());
                return true;
            }
            for (Map.Entry<String, EditBox> swatch : this.swatches.entrySet()) {
                EditBox box = swatch.getValue();
                if (!this.originals.contains(swatch.getKey()) && inside(event.x(), event.y(), box.getX() + SWATCH_OFFSET, box.getY() + 1, SWATCH_SIZE, SWATCH_SIZE)) {
                    this.picked = swatch.getKey().equals(this.picked) ? null : swatch.getKey();
                    if (this.picked != null) {
                        this.load(box.getValue().trim());
                    }
                    return true;
                }
            }
        }
        return super.mouseClicked(event, doubleClick);
    }

    @Override public boolean mouseDragged(MouseButtonEvent event, double dragX, double dragY) {
        if (this.dragging != NONE) {
            this.pick(event.x(), event.y());
            return true;
        }
        return super.mouseDragged(event, dragX, dragY);
    }

    @Override public boolean mouseReleased(MouseButtonEvent event) {
        if (this.dragging != NONE) {
            this.dragging = NONE;
            return true;
        }
        return super.mouseReleased(event);
    }

    @Override public void removed() {
        if (!this.originals.isEmpty()) {
            this.originals.clear();
            this.apply(true);
        }
        if (this.tintsDirty) {
            this.redraw();
        }
        super.removed();
    }

    private String value(String key) {
        return (this.originals.contains(key) ? this.state.initial : this.state.current).get(key);
    }

    private void toggle(String key) {
        if (!this.originals.remove(key)) {
            this.originals.add(key);
        }
        this.apply(EFFECTS.contains(key));
        this.status = "";
        this.rebuildWidgets();
    }

    private void toggleAll(List<String> keys) {
        if (this.originals.containsAll(keys)) {
            this.originals.clear();
        } else {
            this.originals.addAll(keys);
        }
        this.apply(true);
        this.status = "";
        this.rebuildWidgets();
    }

    private int pickerX() {
        return this.width - PICKER_WIDTH - 4;
    }

    private int pickerY() {
        return 20;
    }

    private static boolean inside(double mouseX, double mouseY, int x, int y, int width, int height) {
        return mouseX >= x && mouseX < x + width && mouseY >= y && mouseY < y + height;
    }

    private int region(double mouseX, double mouseY) {
        int x = this.pickerX() + 4;
        int y = this.pickerY() + 4;
        if (inside(mouseX, mouseY, x, y, PICKER_SIZE, PICKER_SIZE)) {
            return SHADE;
        }
        if (inside(mouseX, mouseY, x + PICKER_SIZE + 4, y, STRIP_WIDTH, PICKER_SIZE)) {
            return HUE;
        }
        if (this.picked.endsWith("cloud_color") && inside(mouseX, mouseY, x + PICKER_SIZE + STRIP_WIDTH + 8, y, STRIP_WIDTH, PICKER_SIZE)) {
            return OPACITY;
        }
        return NONE;
    }

    private void load(String text) {
        boolean set = text.matches("#([0-9a-fA-F]{6}|[0-9a-fA-F]{8})");
        int color = set ? argb(text) : 0xFFFFFFFF;
        float[] hsb = Color.RGBtoHSB(color >> 16 & 0xFF, color >> 8 & 0xFF, color & 0xFF, null);
        this.hue = hsb[0];
        this.saturation = hsb[1];
        this.brightness = hsb[2];
        this.opacity = (color >>> 24) / 255.0F;
    }

    private void pick(double mouseX, double mouseY) {
        if (this.dragging == NONE) {
            return;
        }
        float across = Math.clamp((float) (mouseX - this.pickerX() - 4) / (PICKER_SIZE - 1), 0.0F, 1.0F);
        float down = Math.clamp((float) (mouseY - this.pickerY() - 4) / (PICKER_SIZE - 1), 0.0F, 1.0F);
        if (this.dragging == SHADE) {
            this.saturation = across;
            this.brightness = 1.0F - down;
        } else if (this.dragging == HUE) {
            this.hue = down;
        } else {
            this.opacity = 1.0F - down;
        }

        int rgb = Color.HSBtoRGB(this.hue, this.saturation, this.brightness) & 0xFFFFFF;
        String text = this.picked.endsWith("cloud_color") ? String.format("#%02X%06X", Math.round(this.opacity * 255.0F), rgb) : String.format("#%06X", rgb);
        EditBox box = this.swatches.get(this.picked);
        if (!text.equalsIgnoreCase(box.getValue())) {
            box.setValue(text);
        }
    }

    private static int argb(String text) {
        int color = (int) Long.parseLong(text.substring(1), 16);
        return text.length() > 7 ? color : 0xFF000000 | color;
    }

    private void drawPicker(GuiGraphicsExtractor graphics) {
        int left = this.pickerX();
        int top = this.pickerY();
        int x = left + 4;
        int y = top + 4;
        int hueX = x + PICKER_SIZE + 4;
        graphics.fill(left, top, left + PICKER_WIDTH, top + PICKER_HEIGHT, 0xF0101010);

        for (int i = 0; i < PICKER_SIZE; i += 2) {
            graphics.fillGradient(x + i, y, x + i + 2, y + PICKER_SIZE, Color.HSBtoRGB(this.hue, i / (PICKER_SIZE - 2.0F), 1.0F), 0xFF000000);
        }
        for (int i = 0; i < 6; i++) {
            graphics.fillGradient(hueX, y + i * PICKER_SIZE / 6, hueX + STRIP_WIDTH, y + (i + 1) * PICKER_SIZE / 6, Color.HSBtoRGB(i / 6.0F, 1.0F, 1.0F), Color.HSBtoRGB((i + 1) / 6.0F, 1.0F, 1.0F));
        }

        int across = x + Math.round(this.saturation * (PICKER_SIZE - 1));
        int down = y + Math.round((1.0F - this.brightness) * (PICKER_SIZE - 1));
        graphics.outline(across - 2, down - 2, 5, 5, this.brightness > 0.5F ? 0xFF000000 : 0xFFFFFFFF);
        graphics.outline(hueX - 1, y + Math.round(this.hue * (PICKER_SIZE - 1)) - 1, STRIP_WIDTH + 2, 3, 0xFFFFFFFF);

        if (this.picked.endsWith("cloud_color")) {
            int opacityX = hueX + STRIP_WIDTH + 4;
            int rgb = Color.HSBtoRGB(this.hue, this.saturation, this.brightness) & 0xFFFFFF;
            graphics.fillGradient(opacityX, y, opacityX + STRIP_WIDTH, y + PICKER_SIZE, 0xFF000000 | rgb, rgb);
            graphics.outline(opacityX - 1, y + Math.round((1.0F - this.opacity) * (PICKER_SIZE - 1)) - 1, STRIP_WIDTH + 2, 3, 0xFFFFFFFF);
        }
        graphics.text(this.font, this.picked.substring(this.picked.indexOf('/') + 1), x, y + PICKER_SIZE + 5, 0xFFFFFFFF);
    }

    @Override public void extractBackground(GuiGraphicsExtractor graphics) {
    }

    @Override public boolean isPauseScreen() {
        return false;
    }

    private void edit(EditBox box, String key, String text) {
        boolean effect = EFFECTS.contains(key);
        boolean valid = valid(key, text);
        box.setTextColor(valid ? 0xFFE0E0E0 : 0xFFFF5555);
        if (!valid) {
            return;
        }
        if (text.isEmpty()) {
            this.state.current.remove(key);
        } else {
            this.state.current.put(key, text);
        }
        if (key.equals(this.picked) && this.dragging == NONE) {
            this.load(text);
        }
        this.apply(effect);
    }

    private static boolean valid(String key, String text) {
        if (text.isEmpty()) {
            return !key.equals("water_color");
        }
        if (EFFECTS.contains(key)) {
            return text.matches("#[0-9a-fA-F]{6}");
        }
        return parse(attribute(key), text) != null;
    }

    private void apply(boolean tints) {
        BiomeAccessor accessor = (BiomeAccessor) (Object) this.biome;
        accessor.calcium$setSpecialEffects(this.effects());
        accessor.calcium$setAttributes(this.attributes());

        this.tintsDirty |= tints;
    }

    private void redraw() {
        this.tintsDirty = false;
        this.lastRedraw = System.currentTimeMillis();
        this.minecraft.level.clearTintCaches();

        int x = SectionPos.blockToSectionCoord(this.minecraft.player.getBlockX());
        int z = SectionPos.blockToSectionCoord(this.minecraft.player.getBlockZ());
        int distance = this.minecraft.options.getEffectiveRenderDistance();
        this.minecraft.level.setSectionRangeDirty(x - distance, this.minecraft.level.getMinSectionY(), z - distance, x + distance, this.minecraft.level.getMaxSectionY(), z + distance);
    }

    private BiomeSpecialEffects effects() {
        if (EFFECTS.stream().allMatch(key -> Objects.equals(this.state.saved.get(key), this.value(key)))) {
            return this.state.effects;
        }
        BiomeSpecialEffects effects = new BiomeSpecialEffects(
            this.color("water_color").orElse(this.state.effects.waterColor()),
            this.color("foliage_color"),
            this.color("dry_foliage_color"),
            this.color("grass_color"),
            this.state.effects.grassColorModifier()
        );
        CalciumDirtColors.put(effects, this.color("dirt_color").orElse(CalciumDirtColors.DEFAULT_DIRT_COLOR));
        return effects;
    }

    private Optional<Integer> color(String key) {
        return Optional.ofNullable(this.value(key)).map(text -> Integer.parseInt(text.substring(1), 16));
    }

    @SuppressWarnings({"unchecked", "rawtypes"})
    private EnvironmentAttributeMap attributes() {
        EnvironmentAttributeMap.Builder builder = EnvironmentAttributeMap.builder();
        for (EnvironmentAttribute<?> attribute : this.state.attributes.keySet()) {
            String key = name(attribute);
            if (this.state.saved.containsKey(key) && this.value(key) == null) {
                continue;
            }
            EnvironmentAttributeMap.Entry entry = this.state.attributes.get(attribute);
            builder.modify((EnvironmentAttribute) attribute, (AttributeModifier) entry.modifier(), entry.argument());
        }
        for (EnvironmentAttribute<?> attribute : ATTRIBUTES) {
            String key = name(attribute);
            String text = this.value(key);
            if (text != null && !text.equals(this.state.saved.get(key))) {
                set(builder, attribute, text);
            }
        }
        return builder.build();
    }

    @SuppressWarnings("unchecked")
    private static <Value> void set(EnvironmentAttributeMap.Builder builder, EnvironmentAttribute<Value> attribute, String text) {
        builder.set(attribute, (Value) parse(attribute, text));
    }

    private static <Value> Value parse(EnvironmentAttribute<Value> attribute, String text) {
        try {
            JsonElement element = text.startsWith("#") ? new JsonPrimitive(text) : new JsonPrimitive(new BigDecimal(text));
            return attribute.valueCodec().parse(JsonOps.INSTANCE, element).result().orElse(null);
        } catch (IllegalArgumentException exception) {
            return null;
        }
    }

    private static String name(EnvironmentAttribute<?> attribute) {
        return BuiltInRegistries.ENVIRONMENT_ATTRIBUTE.getKey(attribute).toString();
    }

    private static EnvironmentAttribute<?> attribute(String key) {
        return ATTRIBUTES.stream().filter(attribute -> name(attribute).equals(key)).findFirst().orElseThrow();
    }

    private void reset() {
        this.state.current.clear();
        this.state.current.putAll(this.state.saved);
        this.originals.clear();
        this.apply(true);
        this.status = "reset";
        this.rebuildWidgets();
    }

    private void save() {
        String resource = "data/" + this.id.getNamespace() + "/worldgen/biome/" + this.id.getPath() + ".json";
        Path source = FabricLoader.getInstance().getGameDir().toAbsolutePath().normalize().getParent().resolve("src/main/resources").resolve(resource);
        if (!Files.isRegularFile(source)) {
            this.status = "no file in the project for this biome";
            return;
        }

        if (this.originals.isEmpty()) {
            for (Map.Entry<String, EditBox> entry : this.boxes.entrySet()) {
                if (!valid(entry.getKey(), entry.getValue().getValue().trim())) {
                    this.status = "not saved, invalid " + entry.getKey().substring(entry.getKey().indexOf('/') + 1);
                    return;
                }
            }
        }

        if (!this.originals.isEmpty()) {
            this.originals.clear();
            this.apply(true);
            this.rebuildWidgets();
        }

        Map<String, String> saved = new HashMap<>(this.state.saved);
        try {
            this.write(source, saved);
        } catch (IOException exception) {
            this.status = "save failed: " + exception.getMessage();
            return;
        }

        this.state.effects = this.biome.getSpecialEffects();
        this.state.attributes = this.biome.getAttributes();
        this.state.saved.clear();
        this.state.saved.putAll(this.state.current);
        this.status = "saved";

        try {
            Optional<Path> built = FabricLoader.getInstance().getModContainer("calcium").flatMap(mod -> mod.findPath(resource));
            if (built.isPresent() && built.get().getFileSystem() == source.getFileSystem() && !Files.isSameFile(built.get(), source)) {
                this.write(built.get(), saved);
            }
        } catch (IOException exception) {
            this.status = "saved, but the build copy failed: " + exception.getMessage();
        }
    }

    private void write(Path file, Map<String, String> saved) throws IOException {
        String json = Files.readString(file);
        Map<String, String> keys = new LinkedHashMap<>(saved);
        keys.putAll(this.state.current);

        for (String key : keys.keySet()) {
            String text = this.state.current.get(key);
            if (Objects.equals(saved.get(key), text)) {
                continue;
            }
            String literal = text == null ? null : text.startsWith("#") ? "\"" + text.toUpperCase() + "\"" : text;
            json = replace(json, EFFECTS.contains(key) ? "effects" : "attributes", key, literal);
            if (!holds(json, key, literal)) {
                throw new IOException(key + " did not write");
            }
        }
        Files.writeString(file, json);
    }

    private static boolean holds(String json, String key, String literal) {
        Matcher matcher = Pattern.compile(Pattern.quote("\"" + key + "\"") + "\\s*:\\s*(\"[^\"]*\"|-?[0-9.eE+-]+)").matcher(json);
        if (!matcher.find()) {
            return literal == null;
        }
        return matcher.group(1).equals(literal);
    }

    private static String replace(String json, String section, String key, String literal) throws IOException {
        String name = Pattern.quote("\"" + key + "\"") + "\\s*:\\s*";
        String entry = name + "(?:\"[^\"]*\"|-?[0-9.eE+-]+)";
        Matcher present = Pattern.compile("(" + name + ")(?:\"[^\"]*\"|-?[0-9.eE+-]+)").matcher(json);

        if (present.find()) {
            if (literal != null) {
                return json.substring(0, present.end(1)) + literal + json.substring(present.end());
            }
            for (String removal : List.of("[ \\t]*" + entry + "\\s*,[ \\t]*\\r?\\n", ",\\s*" + entry, "\\s*" + entry)) {
                Matcher matcher = Pattern.compile(removal).matcher(json);
                if (matcher.find()) {
                    return json.substring(0, matcher.start()) + json.substring(matcher.end());
                }
            }
        }
        if (Pattern.compile(name).matcher(json).find()) {
            throw new IOException(key + " is not a plain value");
        }
        if (literal == null) {
            return json;
        }

        String newline = json.contains("\r\n") ? "\r\n" : "\n";
        String line = newline + "    \"" + key + "\": " + literal;
        Matcher block = Pattern.compile("\"" + section + "\"\\s*:\\s*\\{(\\s*\\})?").matcher(json);
        if (block.find()) {
            int brace = json.indexOf('{', block.start()) + 1;
            String after = block.group(1) == null ? "," : newline + "  }";
            return json.substring(0, brace) + line + after + json.substring(block.group(1) == null ? brace : block.end());
        }
        int root = json.indexOf('{') + 1;
        return json.substring(0, root) + newline + "  \"" + section + "\": {" + line + newline + "  }," + json.substring(root);
    }

    private record Label(String text, int x, int y) {
    }

    private static final class State {

        private BiomeSpecialEffects effects;
        private EnvironmentAttributeMap attributes;
        private final Map<String, String> saved = new HashMap<>();
        private final Map<String, String> current = new HashMap<>();
        private final List<String> locked = new ArrayList<>();
        private final Map<String, String> initial = new HashMap<>();

        private State(Biome biome) {
            this.effects = biome.getSpecialEffects();
            this.attributes = biome.getAttributes();

            this.put("water_color", Optional.of(this.effects.waterColor()));
            this.put("grass_color", this.effects.grassColorOverride());
            this.put("foliage_color", this.effects.foliageColorOverride());
            this.put("dry_foliage_color", this.effects.dryFoliageColorOverride());
            this.put("dirt_color", Optional.of(CalciumDirtColors.get(this.effects)));

            for (EnvironmentAttribute<?> attribute : ATTRIBUTES) {
                this.read(attribute);
            }
            this.current.putAll(this.saved);
            this.initial.putAll(this.saved);
        }

        private void put(String key, Optional<Integer> color) {
            color.ifPresent(value -> this.saved.put(key, String.format("#%06X", value & 0xFFFFFF)));
        }

        @SuppressWarnings("unchecked")
        private <Value> void read(EnvironmentAttribute<Value> attribute) {
            EnvironmentAttributeMap.Entry<Value, ?> entry = this.attributes.get(attribute);
            if (entry == null) {
                return;
            }
            if (entry.modifier() != AttributeModifier.<Value>override()) {
                this.locked.add(name(attribute));
                return;
            }
            attribute.valueCodec().encodeStart(JsonOps.INSTANCE, (Value) entry.argument()).result().ifPresent(element ->
                this.saved.put(name(attribute), element.getAsString().replaceAll("\\.0$", "")));
        }

    }

}