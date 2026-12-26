package net.nicolas.calcium.core;

import net.fabricmc.loader.api.FabricLoader;
import org.objectweb.asm.Opcodes;
import org.objectweb.asm.tree.ClassNode;
import org.objectweb.asm.tree.InsnList;
import org.objectweb.asm.tree.InsnNode;
import org.objectweb.asm.tree.JumpInsnNode;
import org.objectweb.asm.tree.LabelNode;
import org.objectweb.asm.tree.MethodInsnNode;
import org.objectweb.asm.tree.MethodNode;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.spongepowered.asm.mixin.extensibility.IMixinConfigPlugin;
import org.spongepowered.asm.mixin.extensibility.IMixinInfo;

import java.util.List;
import java.util.Map;
import java.util.Set;

public final class CalciumMixinPlugin implements IMixinConfigPlugin {

    private static final Logger LOGGER = LoggerFactory.getLogger("calcium");
    private static final String MIXIN_PACKAGE = "net.nicolas.calcium.mixin.";
    private static final String PERFORMANCE_PACKAGE = MIXIN_PACKAGE + "performance.";
    private static final Map<String, String> REQUIRED_MODS = Map.of(
        MIXIN_PACKAGE + "client.biomeblend.SodiumLevelColorCacheMixin", "sodium",
        MIXIN_PACKAGE + "client.compat.StandardOverlayQuadProcessorMixin", "continuity"
    );
    private static final String MENU_POSE_MIXIN = PERFORMANCE_PACKAGE + "fancymenu.PoseStackMixin";
    private static final String MENU_POSE_TRACKER = "$fancymenu$after_";

    @Override public void onLoad(String mixinPackage) {}

    @Override public String getRefMapperConfig() {
        return null;
    }

    @Override public boolean shouldApplyMixin(String targetClassName, String mixinClassName) {
        String requiredMod = REQUIRED_MODS.get(mixinClassName);

        if (requiredMod != null) {
            return isModLoaded(requiredMod);
        }

        int nameStart = mixinClassName.lastIndexOf('.') + 1;

        if (!mixinClassName.startsWith(PERFORMANCE_PACKAGE) || nameStart == PERFORMANCE_PACKAGE.length()) {
            return true;
        }

        String modId = mixinClassName.substring(PERFORMANCE_PACKAGE.length(), nameStart - 1);
        return modId.equals("vanilla") ? !isModLoaded("sodium") : isModLoaded(modId);
    }

    @Override public void acceptTargets(Set<String> myTargets, Set<String> otherTargets) {}

    @Override public List<String> getMixins() {
        return null;
    }

    @Override public void preApply(String targetClassName, ClassNode targetClass, String mixinClassName, IMixinInfo mixinInfo) {}

    @Override public void postApply(String targetClassName, ClassNode targetClass, String mixinClassName, IMixinInfo mixinInfo) {
        if (mixinClassName.equals(MENU_POSE_MIXIN)) {
            List<MethodNode> trackers = targetClass.methods.stream().filter(method -> method.name.contains(MENU_POSE_TRACKER) && method.desc.endsWith(")V")).toList();
            trackers.forEach(CalciumMixinPlugin::skipOutsideMenus);

            if (trackers.isEmpty()) {
                LOGGER.warn("FancyMenu no longer tracks poses in {}", targetClassName);
            }
        }
    }

    private static void skipOutsideMenus(MethodNode tracker) {
        LabelNode start = new LabelNode();
        InsnList guard = new InsnList();
        guard.add(new MethodInsnNode(Opcodes.INVOKESTATIC, "net/nicolas/calcium/core/client/performance/MenuPoseTracking", "isNeeded", "()Z"));
        guard.add(new JumpInsnNode(Opcodes.IFNE, start));
        guard.add(new InsnNode(Opcodes.RETURN));
        guard.add(start);
        tracker.instructions.insert(guard);
    }

    private static boolean isModLoaded(String modId) {
        return FabricLoader.getInstance().isModLoaded(modId);
    }

}