package com.ludwici.cri.mixin.diorama;

import org.objectweb.asm.tree.ClassNode;
import org.spongepowered.asm.mixin.extensibility.IMixinConfigPlugin;
import org.spongepowered.asm.mixin.extensibility.IMixinInfo;
import org.spongepowered.asm.service.MixinService;

import java.io.IOException;
import java.util.List;
import java.util.Set;

public final class DioramaMixinPlugin implements IMixinConfigPlugin {
    private static Boolean addonApiAvailable;

    public static boolean hasAddonApi() {
        if (addonApiAvailable == null) {
            try {
                MixinService.getService().getBytecodeProvider().getClassNode("dev.diorama.api.MapLayer");
                addonApiAvailable = true;
            } catch (ClassNotFoundException | IOException | LinkageError e) {
                addonApiAvailable = false;
            }
        }
        return addonApiAvailable;
    }

    @Override
    public void onLoad(String mixinPackage) {}

    @Override
    public String getRefMapperConfig() {
        return null;
    }

    @Override
    public boolean shouldApplyMixin(String targetClassName, String mixinClassName) {
        if (mixinClassName.startsWith("com.ludwici.cri.mixin.diorama.") && hasAddonApi()) {
            return false;
        }
        if (mixinClassName.endsWith(".FtbWaypointMapIconMixin")) {
            try {
                MixinService.getService().getBytecodeProvider().getClassNode(targetClassName);
                return true;
            } catch (ClassNotFoundException | IOException | LinkageError e) {
                return false;
            }
        }
        if (!mixinClassName.endsWith(".DioramaWaypointStoreModernMixin")) {
            return true;
        }
        try {
            ClassNode target = MixinService.getService().getBytecodeProvider().getClassNode(targetClassName);
            return target.methods.stream().anyMatch(method -> method.name.equals("mapChanged") && method.desc.equals("(Ljava/lang/String;)V"));
        } catch (ClassNotFoundException | IOException | LinkageError e) {
            return false;
        }
    }

    @Override
    public void acceptTargets(Set<String> myTargets, Set<String> otherTargets) {}

    @Override
    public List<String> getMixins() {
        return null;
    }

    @Override
    public void preApply(String targetClassName, ClassNode targetClass, String mixinClassName, IMixinInfo mixinInfo) {}

    @Override
    public void postApply(String targetClassName, ClassNode targetClass, String mixinClassName, IMixinInfo mixinInfo) {}
}
