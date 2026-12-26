package com.otectus.alexsbutchery.mixin.compat;

import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.loading.FMLEnvironment;
import net.minecraftforge.fml.loading.FMLLoader;
import net.minecraftforge.fml.loading.moddiscovery.ModFileInfo;
import org.objectweb.asm.ClassReader;
import org.objectweb.asm.Opcodes;
import org.objectweb.asm.tree.AbstractInsnNode;
import org.objectweb.asm.tree.ClassNode;
import org.objectweb.asm.tree.FieldNode;
import org.objectweb.asm.tree.LdcInsnNode;
import org.objectweb.asm.tree.LocalVariableNode;
import org.objectweb.asm.tree.MethodInsnNode;
import org.objectweb.asm.tree.MethodNode;
import org.objectweb.asm.tree.TypeInsnNode;
import org.objectweb.asm.tree.VarInsnNode;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Map;
import java.util.Set;
import java.util.function.Function;
import java.util.function.Supplier;

/**
 * Early-loading capability gate and bytecode shape probe for optional Carry On client presentation.
 *
 * <p>Evaluated once during {@link CarryOnMixinPlugin#onLoad(String)} using loader metadata and raw {@code .class} bytes
 * from Carry On's mod file, never loading or initializing Carry On or Minecraft classes before Mixin transformation.
 * Unrecognized versions or drifted target bytecode disable the entire mixin set cleanly and leave Carry On's native
 * rendering active.
 */
public final class CarryOnGate {
    private static final Logger LOGGER = LoggerFactory.getLogger("alexsbutchery");

    private static final String ACCESSOR_MIXIN = "com.otectus.alexsbutchery.client.compat.carryon.mixin.CarryOnDataAccessor";
    private static final String LEGACY_RENDER_MIXIN = "com.otectus.alexsbutchery.client.compat.carryon.mixin.CarriedObjectRenderMixin";
    private static final String BLOCK_RENDER_MIXIN = "com.otectus.alexsbutchery.client.compat.carryon.mixin.CarriedObjectRenderBlockMixin";

    private static final String PLAYER_INTERNAL = "net/minecraft/world/entity/player/Player";
    private static final String PLAYER_DESC = "L" + PLAYER_INTERNAL + ";";
    private static final String COMPOUND_TAG_DESC = "Lnet/minecraft/nbt/CompoundTag;";
    private static final String BLOCK_DESC = "Lnet/minecraft/world/level/block/Block;";
    private static final String BLOCK_STATE_DESC = "Lnet/minecraft/world/level/block/state/BlockState;";
    private static final String POSE_STACK_DESC = "Lcom/mojang/blaze3d/vertex/PoseStack;";
    private static final String MULTI_BUFFER_DESC = "Lnet/minecraft/client/renderer/MultiBufferSource;";
    private static final String ITEM_STACK_DESC = "Lnet/minecraft/world/item/ItemStack;";
    private static final String BAKED_MODEL_DESC = "Lnet/minecraft/client/resources/model/BakedModel;";
    private static final String OPTIONAL_DESC = "Ljava/util/Optional;";

    private static final String CARRY_DATA_INTERNAL = "tschipp/carryon/common/carry/CarryOnData";
    private static final String CARRY_TYPE_INTERNAL = "tschipp/carryon/common/carry/CarryOnData$CarryType";
    private static final String CARRY_TYPE_DESC = "L" + CARRY_TYPE_INTERNAL + ";";
    private static final String CARRY_MANAGER_INTERNAL = "tschipp/carryon/common/carry/CarryOnDataManager";
    private static final String MODEL_OVERRIDE_INTERNAL = "tschipp/carryon/client/modeloverride/ModelOverrideHandler";
    private static final String SCRIPT_INTERNAL = "tschipp/carryon/common/scripting/CarryOnScript";
    private static final String SCRIPT_DESC = "L" + SCRIPT_INTERNAL + ";";
    private static final String SCRIPT_RENDER_INTERNAL = "tschipp/carryon/common/scripting/CarryOnScript$ScriptRender";
    private static final String SCRIPT_RENDER_DESC = "L" + SCRIPT_RENDER_INTERNAL + ";";
    private static final String RENDER_HELPER_INTERNAL = "tschipp/carryon/client/render/CarryRenderHelper";
    private static final String CARRIED_RENDER_INTERNAL = "tschipp/carryon/client/render/CarriedObjectRender";

    private static final String APPLY_GENERAL_DESC = "(" + PLAYER_DESC + "F" + POSE_STACK_DESC + ")V";
    private static final String APPLY_BLOCK_DESC = "(" + PLAYER_DESC + "F" + POSE_STACK_DESC + BLOCK_DESC + ")V";
    private static final String RENDER_BAKED_MODEL_DESC = "(" + ITEM_STACK_DESC + POSE_STACK_DESC + MULTI_BUFFER_DESC + "I" + BAKED_MODEL_DESC + ")V";
    private static final String RENDER_BLOCK_DESC = "(" + BLOCK_STATE_DESC + ITEM_STACK_DESC + POSE_STACK_DESC + MULTI_BUFFER_DESC + "I" + BAKED_MODEL_DESC + ")V";
    private static final String DRAW_FIRST_PERSON_BLOCK_DESC = "(" + PLAYER_DESC + MULTI_BUFFER_DESC + POSE_STACK_DESC + "I" + BLOCK_STATE_DESC + ")V";
    private static final String DRAW_THIRD_PERSON_DESC = "(F" + POSE_STACK_DESC + ")V";

    private static final String NATIVE_FALLBACK = "Carry On native block renderer";

    /** Explicitly reviewed Carry On Forge 1.20.1 version-to-adapter table. Unknown versions fall back safely. */
    private static final Map<String, Adapter> REVIEWED_VERSIONS = Map.of(
            "2.1.2.7", Adapter.V2_1_2,
            "2.1.5", Adapter.V2_1_5,
            "2.1.6", Adapter.V2_1_5
    );

    public enum Adapter {
        NONE("none", Set.of()),
        V2_1_2("2.1.2.7-baked-model", Set.of(ACCESSOR_MIXIN, LEGACY_RENDER_MIXIN)),
        V2_1_5("2.1.5-render-block", Set.of(ACCESSOR_MIXIN, BLOCK_RENDER_MIXIN));

        private final String id;
        private final Set<String> mixins;

        Adapter(String id, Set<String> mixins) {
            this.id = id;
            this.mixins = mixins;
        }

        public String id() { return id; }
        boolean enables(String mixinClassName) { return mixins.contains(mixinClassName); }
    }

    public enum State {
        ABSENT("absent"),
        DEDICATED_SERVER("dedicated-server"),
        ACTIVE("active"),
        UNSUPPORTED_VERSION("unsupported-version"),
        UNSUPPORTED_SHAPE("unsupported-shape");

        private final String label;
        State(String label) { this.label = label; }
        public String label() { return label; }
    }

    public record Contract(float thirdPersonScale, float heightDivisor, float firstPersonScale) {
        public static final Contract DEFAULT = new Contract(0.6F, 1.2F, 2.5F);
    }

    public record Result(State state, String version, Adapter adapter, Contract contract, String reason, String fallback) {
        public boolean active() { return state == State.ACTIVE && adapter != Adapter.NONE; }
        public boolean installed() { return state != State.ABSENT; }
    }

    private static volatile Result current = new Result(State.ABSENT, "", Adapter.NONE, Contract.DEFAULT, "not evaluated", "not applicable");

    public static Result result() {
        return current;
    }

    static synchronized Result initialize() {
        var loading = FMLLoader.getLoadingModList();
        ModFileInfo modFile = loading == null ? null : loading.getModFileById("carryon");
        if (modFile == null) {
            current = new Result(State.ABSENT, "", Adapter.NONE, Contract.DEFAULT, "Carry On not installed", "not applicable");
            return current;
        }
        String version = modFile.getMods().isEmpty() ? "unknown" : modFile.getMods().get(0).getVersion().toString();
        if (FMLEnvironment.dist != Dist.CLIENT) {
            current = new Result(State.DEDICATED_SERVER, version, Adapter.NONE, Contract.DEFAULT,
                    "dedicated server skips client visual mixins", "server carry data preserved natively");
            return current;
        }
        Result evaluated = probe(version, internalName -> readModClassBytes(modFile, internalName), CarryOnGate::bootstrapMixinExtras);
        current = evaluated;
        if (evaluated.active()) {
            LOGGER.info("Carry On {} verified: adapter={}, gate={}, scale={}, heightDivisor={}, fallback={}",
                    evaluated.version(), evaluated.adapter().id(), evaluated.state().label(),
                    evaluated.contract().thirdPersonScale(), evaluated.contract().heightDivisor(), evaluated.fallback());
        } else {
            LOGGER.warn("Carry On {} visual adapter disabled (gate={}: {}); using {}",
                    evaluated.version(), evaluated.state().label(), evaluated.reason(), evaluated.fallback());
        }
        return evaluated;
    }

    static boolean shouldApply(String mixinClassName) {
        return current.adapter().enables(mixinClassName);
    }

    /**
     * Pure deterministic contract check against Carry On's version and raw class bytes, without classloading targets.
     *
     * @param version          installed Carry On version string
     * @param classBytes       returns raw {@code .class} bytes for an internal class name (without {@code .class}), or null
     * @param mixinExtrasCheck bootstraps MixinExtras and returns {@code null} on success or a failure reason
     */
    public static Result probe(String version, Function<String, byte[]> classBytes, Supplier<String> mixinExtrasCheck) {
        String normalizedVersion = version == null ? "unknown" : version.trim();
        Adapter candidate = REVIEWED_VERSIONS.get(normalizedVersion);
        if (candidate == null) {
            return new Result(State.UNSUPPORTED_VERSION, normalizedVersion, Adapter.NONE, Contract.DEFAULT,
                    "unverified Carry On version " + normalizedVersion + " (tested: 2.1.2.7, 2.1.5, 2.1.6)", NATIVE_FALLBACK);
        }

        ClassNode carryData = readNode(classBytes, CARRY_DATA_INTERNAL);
        if (carryData == null) return shapeFailure(normalizedVersion, "missing CarryOnData");
        if (!hasField(carryData, "nbt", COMPOUND_TAG_DESC)) return shapeFailure(normalizedVersion, "missing CarryOnData.nbt");
        if (!hasMethod(carryData, "getBlock", "()" + BLOCK_STATE_DESC)
                || !hasMethod(carryData, "getContentNbt", "()" + COMPOUND_TAG_DESC)
                || !hasMethod(carryData, "getActiveScript", "()" + OPTIONAL_DESC)
                || !hasMethod(carryData, "isCarrying", "(" + CARRY_TYPE_DESC + ")Z")) {
            return shapeFailure(normalizedVersion, "CarryOnData method signature drift");
        }

        ClassNode carryType = readNode(classBytes, CARRY_TYPE_INTERNAL);
        if (carryType == null || !hasStaticField(carryType, "BLOCK", CARRY_TYPE_DESC)) {
            return shapeFailure(normalizedVersion, "missing CarryOnData$CarryType.BLOCK");
        }

        ClassNode manager = readNode(classBytes, CARRY_MANAGER_INTERNAL);
        if (manager == null || !hasStaticMethod(manager, "getCarryData", "(" + PLAYER_DESC + ")L" + CARRY_DATA_INTERNAL + ";")) {
            return shapeFailure(normalizedVersion, "missing CarryOnDataManager.getCarryData(Player)");
        }

        ClassNode overrides = readNode(classBytes, MODEL_OVERRIDE_INTERNAL);
        if (overrides == null || !hasStaticMethod(overrides, "getModelOverride", "(" + BLOCK_STATE_DESC + COMPOUND_TAG_DESC + ")" + OPTIONAL_DESC)) {
            return shapeFailure(normalizedVersion, "missing ModelOverrideHandler.getModelOverride");
        }

        ClassNode script = readNode(classBytes, SCRIPT_INTERNAL);
        ClassNode scriptRender = readNode(classBytes, SCRIPT_RENDER_INTERNAL);
        if (script == null || !hasMethod(script, "scriptRender", "()" + SCRIPT_RENDER_DESC)
                || scriptRender == null
                || !hasMethod(scriptRender, "renderNameBlock", "()" + OPTIONAL_DESC)
                || !hasMethod(scriptRender, "renderNameEntity", "()" + OPTIONAL_DESC)
                || !hasMethod(scriptRender, "renderNBT", "()" + OPTIONAL_DESC)) {
            return shapeFailure(normalizedVersion, "CarryOnScript render override signature drift");
        }

        ClassNode helper = readNode(classBytes, RENDER_HELPER_INTERNAL);
        if (helper == null) return shapeFailure(normalizedVersion, "missing CarryRenderHelper");
        MethodNode applyGeneral = findStaticMethod(helper, "applyGeneralTransformations", APPLY_GENERAL_DESC);
        MethodNode applyBlock = findStaticMethod(helper, "applyBlockTransformations", APPLY_BLOCK_DESC);
        if (applyGeneral == null || applyBlock == null
                || !hasStaticMethod(helper, "getRenderHeight", "(" + PLAYER_DESC + ")F")
                || !hasStaticMethod(helper, "performScriptTransformation", "(" + POSE_STACK_DESC + SCRIPT_DESC + ")V")) {
            return shapeFailure(normalizedVersion, "CarryRenderHelper transform method drift");
        }
        Float thirdPersonScale = extractGeneralScale(applyGeneral);
        if (thirdPersonScale == null || Math.abs(thirdPersonScale - 0.6F) > 1.0E-4F) {
            return shapeFailure(normalizedVersion, "CarryRenderHelper general scale changed (" + thirdPersonScale + ")");
        }
        Float heightDivisor = extractBlockHeightDivisor(applyBlock);
        if (heightDivisor == null || Math.abs(heightDivisor - 1.2F) > 1.0E-4F) {
            return shapeFailure(normalizedVersion, "CarryRenderHelper block height divisor changed (" + heightDivisor + ")");
        }
        String drawHelperMethod = candidate == Adapter.V2_1_2 ? "renderBakedModel" : "renderBlock";
        String drawHelperDesc = candidate == Adapter.V2_1_2 ? RENDER_BAKED_MODEL_DESC : RENDER_BLOCK_DESC;
        if (!hasStaticMethod(helper, drawHelperMethod, drawHelperDesc)) {
            return shapeFailure(normalizedVersion, "missing CarryRenderHelper." + drawHelperMethod + drawHelperDesc);
        }

        ClassNode render = readNode(classBytes, CARRIED_RENDER_INTERNAL);
        if (render == null) return shapeFailure(normalizedVersion, "missing CarriedObjectRender");
        MethodNode firstPerson = findStaticMethod(render, "drawFirstPersonBlock", DRAW_FIRST_PERSON_BLOCK_DESC);
        if (firstPerson == null) return shapeFailure(normalizedVersion, "missing CarriedObjectRender.drawFirstPersonBlock");
        Float firstPersonScale = extractFirstPersonScale(firstPerson);
        if (firstPersonScale == null || Math.abs(firstPersonScale - 2.5F) > 1.0E-4F) {
            return shapeFailure(normalizedVersion, "CarriedObjectRender first-person scale changed (" + firstPersonScale + ")");
        }
        MethodNode thirdPerson = findStaticMethod(render, "drawThirdPerson", DRAW_THIRD_PERSON_DESC);
        if (thirdPerson == null) return shapeFailure(normalizedVersion, "missing CarriedObjectRender.drawThirdPerson");
        String thirdPersonFailure = verifyThirdPersonBody(thirdPerson, drawHelperMethod, drawHelperDesc);
        if (thirdPersonFailure != null) return shapeFailure(normalizedVersion, thirdPersonFailure);

        String bootstrapFailure = mixinExtrasCheck.get();
        if (bootstrapFailure != null) return shapeFailure(normalizedVersion, bootstrapFailure);

        return new Result(State.ACTIVE, normalizedVersion, candidate,
                new Contract(thirdPersonScale, heightDivisor, firstPersonScale),
                "verified " + candidate.id(), NATIVE_FALLBACK);
    }

    private static Result shapeFailure(String version, String reason) {
        return new Result(State.UNSUPPORTED_SHAPE, version, Adapter.NONE, Contract.DEFAULT, reason, NATIVE_FALLBACK);
    }

    private static byte[] readModClassBytes(ModFileInfo modFile, String internalName) {
        try {
            Path resource = modFile.getFile().findResource(internalName + ".class");
            return resource != null && Files.isRegularFile(resource) ? Files.readAllBytes(resource) : null;
        } catch (IOException | RuntimeException e) {
            return null;
        }
    }

    private static String bootstrapMixinExtras() {
        ClassLoader loader = CarryOnGate.class.getClassLoader();
        for (String required : new String[]{
                "com/llamalad7/mixinextras/MixinExtrasBootstrap.class",
                "com/llamalad7/mixinextras/injector/wrapoperation/WrapOperation.class",
                "com/llamalad7/mixinextras/injector/wrapoperation/Operation.class",
                "com/llamalad7/mixinextras/sugar/Local.class"}) {
            if (loader.getResource(required) == null) return "missing MixinExtras class " + required;
        }
        try {
            Class.forName("com.llamalad7.mixinextras.MixinExtrasBootstrap", true, loader)
                    .getMethod("init").invoke(null);
            return null;
        } catch (ReflectiveOperationException | LinkageError | RuntimeException e) {
            return "MixinExtras bootstrap failed: " + e.getClass().getSimpleName();
        }
    }

    private static ClassNode readNode(Function<String, byte[]> classBytes, String internalName) {
        byte[] bytes = classBytes.apply(internalName);
        if (bytes == null || bytes.length == 0) return null;
        try {
            ClassNode node = new ClassNode();
            new ClassReader(bytes).accept(node, ClassReader.SKIP_FRAMES);
            return node;
        } catch (RuntimeException e) {
            return null;
        }
    }

    private static boolean hasField(ClassNode node, String name, String desc) {
        if (node.fields == null) return false;
        for (FieldNode f : node.fields) {
            if ((f.access & Opcodes.ACC_STATIC) == 0 && name.equals(f.name) && desc.equals(f.desc)) return true;
        }
        return false;
    }

    private static boolean hasStaticField(ClassNode node, String name, String desc) {
        if (node.fields == null) return false;
        for (FieldNode f : node.fields) {
            if ((f.access & Opcodes.ACC_STATIC) != 0 && name.equals(f.name) && desc.equals(f.desc)) return true;
        }
        return false;
    }

    private static boolean hasMethod(ClassNode node, String name, String desc) {
        if (node.methods == null) return false;
        for (MethodNode m : node.methods) {
            if ((m.access & Opcodes.ACC_STATIC) == 0 && name.equals(m.name) && desc.equals(m.desc)) return true;
        }
        return false;
    }

    private static boolean hasStaticMethod(ClassNode node, String name, String desc) {
        return findStaticMethod(node, name, desc) != null;
    }

    private static MethodNode findStaticMethod(ClassNode node, String name, String desc) {
        if (node.methods == null) return null;
        for (MethodNode m : node.methods) {
            if ((m.access & Opcodes.ACC_STATIC) != 0 && name.equals(m.name) && desc.equals(m.desc)) return m;
        }
        return null;
    }

    /** Extracts the uniform scale constant applied right before PoseStack#scale(FFF)V in applyGeneralTransformations. */
    private static Float extractGeneralScale(MethodNode applyGeneral) {
        return extractUniformPoseScale(applyGeneral);
    }

    private static Float extractFirstPersonScale(MethodNode drawFirstPersonBlock) {
        return extractUniformPoseScale(drawFirstPersonBlock);
    }

    private static Float extractUniformPoseScale(MethodNode method) {
        if (method.instructions == null) return null;
        for (AbstractInsnNode insn = method.instructions.getFirst(); insn != null; insn = insn.getNext()) {
            if (insn instanceof MethodInsnNode call && call.getOpcode() == Opcodes.INVOKEVIRTUAL
                    && "com/mojang/blaze3d/vertex/PoseStack".equals(call.owner)
                    && ("scale".equals(call.name) || "m_85841_".equals(call.name))
                    && "(FFF)V".equals(call.desc)) {
                Float z = prevFloatConstant(call.getPrevious());
                AbstractInsnNode p2 = prevReal(call.getPrevious());
                Float y = p2 == null ? null : prevFloatConstant(p2.getPrevious());
                AbstractInsnNode p1 = p2 == null ? null : prevReal(p2.getPrevious());
                Float x = p1 == null ? null : prevFloatConstant(p1.getPrevious());
                if (x != null && x.equals(y) && x.equals(z) && x > 0.05F && Float.isFinite(x)) return x;
            }
        }
        return null;
    }

    /** Verifies applyBlockTransformations invokes applyGeneralTransformations, getRenderHeight, and divides by 1.2F. */
    private static Float extractBlockHeightDivisor(MethodNode applyBlock) {
        if (applyBlock.instructions == null) return null;
        boolean callsGeneral = false;
        boolean callsHeight = false;
        Float divisor = null;
        for (AbstractInsnNode insn = applyBlock.instructions.getFirst(); insn != null; insn = insn.getNext()) {
            if (insn instanceof MethodInsnNode call && call.getOpcode() == Opcodes.INVOKESTATIC
                    && RENDER_HELPER_INTERNAL.equals(call.owner)) {
                if ("applyGeneralTransformations".equals(call.name) && APPLY_GENERAL_DESC.equals(call.desc)) callsGeneral = true;
                if ("getRenderHeight".equals(call.name) && ("(" + PLAYER_DESC + ")F").equals(call.desc)) callsHeight = true;
            }
            if (insn.getOpcode() == Opcodes.FDIV) {
                Float constant = prevFloatConstant(insn.getPrevious());
                if (constant != null && constant > 0.05F && Float.isFinite(constant)) divisor = constant;
            }
        }
        return callsGeneral && callsHeight ? divisor : null;
    }

    /** Verifies exact injection sites and a single unambiguous Player local in CarriedObjectRender#drawThirdPerson. */
    private static String verifyThirdPersonBody(MethodNode thirdPerson, String drawMethod, String drawDesc) {
        if (thirdPerson.instructions == null) return "empty CarriedObjectRender.drawThirdPerson";
        int applyBlockCalls = 0;
        int drawCalls = 0;
        int playerSlot = -1;
        boolean applyBeforeDraw = false;
        for (AbstractInsnNode insn = thirdPerson.instructions.getFirst(); insn != null; insn = insn.getNext()) {
            if (insn instanceof TypeInsnNode cast && cast.getOpcode() == Opcodes.CHECKCAST
                    && PLAYER_INTERNAL.equals(cast.desc)) {
                AbstractInsnNode next = nextReal(cast.getNext());
                if (next instanceof VarInsnNode store && store.getOpcode() == Opcodes.ASTORE) {
                    playerSlot = store.var;
                }
            }
            if (insn instanceof MethodInsnNode call && call.getOpcode() == Opcodes.INVOKESTATIC
                    && RENDER_HELPER_INTERNAL.equals(call.owner)) {
                if ("applyBlockTransformations".equals(call.name) && APPLY_BLOCK_DESC.equals(call.desc)) {
                    applyBlockCalls++;
                    if (drawCalls == 0) applyBeforeDraw = true;
                } else if (drawMethod.equals(call.name) && drawDesc.equals(call.desc)) {
                    drawCalls++;
                }
            }
        }
        if (applyBlockCalls != 1) return "expected 1 applyBlockTransformations call in drawThirdPerson, found " + applyBlockCalls;
        if (drawCalls != 1) return "expected 1 " + drawMethod + " call in drawThirdPerson, found " + drawCalls;
        if (!applyBeforeDraw) return "applyBlockTransformations does not precede " + drawMethod + " in drawThirdPerson";
        if (playerSlot < 0) return "missing Player local in drawThirdPerson";
        if (thirdPerson.localVariables != null && !thirdPerson.localVariables.isEmpty()) {
            int playerLocals = 0;
            for (LocalVariableNode local : thirdPerson.localVariables) {
                if (PLAYER_DESC.equals(local.desc)) playerLocals++;
            }
            if (playerLocals != 1) return "expected 1 Player local entry in drawThirdPerson LVT, found " + playerLocals;
        }
        return null;
    }

    private static AbstractInsnNode prevReal(AbstractInsnNode insn) {
        while (insn != null && insn.getOpcode() < 0) insn = insn.getPrevious();
        return insn;
    }

    private static AbstractInsnNode nextReal(AbstractInsnNode insn) {
        while (insn != null && insn.getOpcode() < 0) insn = insn.getNext();
        return insn;
    }

    private static Float prevFloatConstant(AbstractInsnNode insn) {
        AbstractInsnNode real = prevReal(insn);
        if (real == null) return null;
        if (real.getOpcode() == Opcodes.FCONST_0) return 0F;
        if (real.getOpcode() == Opcodes.FCONST_1) return 1F;
        if (real.getOpcode() == Opcodes.FCONST_2) return 2F;
        if (real instanceof LdcInsnNode ldc && ldc.cst instanceof Float f) return f;
        return null;
    }

    private CarryOnGate() {}
}
