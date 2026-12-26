package com.otectus.alexsbutchery.mixin.compat;

import org.objectweb.asm.tree.ClassNode;
import org.spongepowered.asm.mixin.extensibility.IMixinConfigPlugin;
import org.spongepowered.asm.mixin.extensibility.IMixinInfo;

import java.util.List;
import java.util.Set;

/**
 * Selects the verified client-only Carry On visual adapter set before Mixin transformation, or disables the entire
 * optional mixin config when Carry On is absent, on a dedicated server, or on an unverified version/bytecode shape.
 */
public final class CarryOnMixinPlugin implements IMixinConfigPlugin {
    @Override
    public void onLoad(String mixinPackage) {
        CarryOnGate.initialize();
    }

    @Override
    public boolean shouldApplyMixin(String targetClassName, String mixinClassName) {
        return CarryOnGate.shouldApply(mixinClassName);
    }

    @Override public String getRefMapperConfig() { return null; }
    @Override public void acceptTargets(Set<String> myTargets, Set<String> otherTargets) {}
    @Override public List<String> getMixins() { return null; }
    @Override public void preApply(String targetClassName, ClassNode targetClass, String mixinClassName, IMixinInfo mixinInfo) {}
    @Override public void postApply(String targetClassName, ClassNode targetClass, String mixinClassName, IMixinInfo mixinInfo) {}
}
