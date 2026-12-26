package com.otectus.alexsbutchery.test;

import com.otectus.alexsbutchery.AlexsButchery;
import com.otectus.alexsbutchery.block.AbstractCarcassBlock;
import com.otectus.alexsbutchery.block.entity.CarcassBlockEntity;
import com.otectus.alexsbutchery.def.MobDef;
import com.otectus.alexsbutchery.def.MobDefs;
import com.otectus.alexsbutchery.mixin.compat.CarryOnGate;
import com.otectus.alexsbutchery.registry.ModBlocks;
import net.minecraft.commands.CommandSource;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec2;
import net.minecraft.world.phys.Vec3;
import net.neoforged.fml.ModList;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;
import org.objectweb.asm.ClassWriter;
import org.objectweb.asm.MethodVisitor;
import org.objectweb.asm.Opcodes;

import java.lang.reflect.Constructor;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.BiFunction;

/** Actual Carry On pickup/place and pre-mixin capability gate checks; reflection keeps no-Carry-On runs linkage-free. */
@GameTestHolder(AlexsButchery.MOD_ID)
@PrefixGameTestTemplate(false)
public final class CarryOnCompatibilityTests {
    private record Api(Class<?> carryType, Constructor<?> constructor, Method getData, Method setData, Method getBlock,
                       Method getNbt, Method setKeyPressed, Method isCarrying, Method pickup,
                       Method place, boolean placeTakesHitVec) {}
    private record Carried(CompoundTag serialized, CompoundTag tile) {}

    @GameTest(template = "empty", timeoutTicks = 100)
    public static void actualPickupFailureSessionReloadAndPlacePreserveTwoCarcasses(GameTestHelper h) {
        if (!ModList.get().isLoaded("carryon")) {
            h.succeed();
            return;
        }
        try {
            Api api = api();
            BlockPos firstSource = new BlockPos(1, 1, 1), secondSource = new BlockPos(3, 1, 1);
            BlockPos firstDest = new BlockPos(1, 1, 3), secondDest = new BlockPos(3, 1, 3);
            prepare(h, firstSource, false, true, 0, 0, "first-player-only");
            prepare(h, secondSource, true, false, 123, 2, "second-player-only");
            ServerPlayer firstPlayer = TestSupport.advancementPlayer(h);
            ServerPlayer secondPlayer = TestSupport.advancementPlayer(h);
            firstPlayer.setPos(h.absolutePos(firstSource).getX() + .5, h.absolutePos(firstSource).getY(), h.absolutePos(firstSource).getZ() + 2.5);
            secondPlayer.setPos(h.absolutePos(secondSource).getX() + .5, h.absolutePos(secondSource).getY(), h.absolutePos(secondSource).getZ() + 2.5);

            Carried first = pickUp(h, api, firstPlayer, firstSource);
            Carried second = pickUp(h, api, secondPlayer, secondSource);
            h.assertTrue(h.getBlockState(firstSource).isAir() && h.getBlockState(secondSource).isAir(),
                    "the real pickup handler detached both source blocks");
            h.assertTrue(!first.tile().equals(second.tile()), "two actual players hold independent authoritative payloads");
            assertTile(h, first.tile(), false, 0, 0, "first-player-only");
            assertTile(h, second.tile(), true, 123, 2, "second-player-only");

            reload(h, api, firstPlayer, first.serialized());
            reload(h, api, secondPlayer, second.serialized());
            firstPlayer.setPos(firstPlayer.getX(), firstPlayer.getY() + 10, firstPlayer.getZ());
            secondPlayer.setPos(secondPlayer.getX(), secondPlayer.getY() + 10, secondPlayer.getZ());

            boolean refused = place(h, api, firstPlayer, firstDest, (pos, state) -> false);
            h.assertTrue(!refused && h.getBlockState(firstDest).isAir() && carrying(api, firstPlayer),
                    "a refused placement keeps both world and carried state unchanged");

            h.runAfterDelay(20, () -> {
                try {
                    h.assertTrue(place(h, api, firstPlayer, firstDest, (pos, state) -> true), "first real placement succeeds");
                    h.assertTrue(place(h, api, secondPlayer, secondDest, (pos, state) -> true), "second real placement succeeds");
                    h.assertTrue(!carrying(api, firstPlayer) && !carrying(api, secondPlayer), "successful placement clears each carrier");
                    CarcassBlockEntity one = (CarcassBlockEntity) h.getBlockEntity(firstDest);
                    CarcassBlockEntity two = (CarcassBlockEntity) h.getBlockEntity(secondDest);
                    h.assertTrue(h.getBlockState(firstDest).getValue(AbstractCarcassBlock.BLOCKSTATE_STAGED) == 9,
                            "processed stage survives real pickup and placement");
                    h.assertTrue(!one.mobData().getBoolean("Antlered") && two.mobData().getBoolean("Antlered"),
                            "same-species appearance remains isolated after placement");
                    h.assertTrue(two.isBleeding() && two.bleedTicks() == 123 && two.fills() == 2,
                            "detached processing resumes from its captured values without catch-up");
                    h.assertTrue("first-player-only".equals(one.getPersistentData().getString("CarryUnknown"))
                                    && "second-player-only".equals(two.getPersistentData().getString("CarryUnknown")),
                            "unknown block-entity fields survive the real handler round trip");
                    h.succeed();
                } catch (ReflectiveOperationException e) {
                    throw new AssertionError("Carry On placement API changed", e);
                }
            });
        } catch (ReflectiveOperationException e) {
            throw new AssertionError("Carry On pickup API changed", e);
        }
    }

    @GameTest(template = "empty", timeoutTicks = 1600)
    public static void actualPickupOfHangingCarcassPausesUntilPlacedSupportReturns(GameTestHelper h) {
        if (!ModList.get().isLoaded("carryon")) {
            h.succeed();
            return;
        }
        try {
            Api api = api();
            var def = MobDefs.byId("moose");
            BlockPos sourceGrate = new BlockPos(1, 1, 1);
            BlockPos source = sourceGrate.above();
            BlockPos sourceHook = source.above();
            BlockPos destinationGrate = new BlockPos(3, 1, 3);
            BlockPos destination = destinationGrate.above();
            BlockPos destinationHook = destination.above();
            h.setBlock(sourceGrate, TestSupport.butcheryBlock("blood_grate").defaultBlockState());
            h.setBlock(destinationGrate, TestSupport.butcheryBlock("blood_grate").defaultBlockState());
            h.setBlock(sourceHook, TestSupport.butcheryBlock("hook").defaultBlockState());
            h.setBlock(source, ModBlocks.of(def).carcass().get().defaultBlockState()
                    .setValue(AbstractCarcassBlock.BLOCKSTATE_FRESH, 1));
            ServerPlayer player = TestSupport.advancementPlayer(h);
            player.setPos(h.absolutePos(source).getX() + .5, h.absolutePos(source).getY(), h.absolutePos(source).getZ() + 2.5);
            player.setItemInHand(InteractionHand.MAIN_HAND, TestSupport.butcheryItem("iron_cleaver"));
            TestSupport.use(h, source, player);
            h.assertTrue(((CarcassBlockEntity) h.getBlockEntity(source)).isBleeding(),
                    "a genuinely supported hanging carcass starts bleeding");
            player.setItemInHand(InteractionHand.MAIN_HAND, ItemStack.EMPTY);

            Carried[] carried = new Carried[1];
            int[] pausedTicks = new int[1];
            int[] pausedFills = new int[1];
            h.startSequence()
                    .thenWaitUntil(() -> h.assertTrue(ProcessSafetyTests.grate(h, sourceGrate) >= 100,
                            "the supported source pays at least two fills before pickup"))
                    .thenExecute(() -> {
                        try {
                            carried[0] = pickUp(h, api, player, source);
                            h.assertTrue(h.getBlockState(source).isAir(), "Carry On detached the actively bleeding source");
                            player.setPos(player.getX(), player.getY() + 10, player.getZ());
                        } catch (ReflectiveOperationException e) {
                            throw new AssertionError("Carry On pickup API changed", e);
                        }
                    })
                    .thenIdle(1)
                    .thenExecute(() -> {
                        try {
                            player.tickCount++;
                            h.assertTrue(place(h, api, player, destination, (pos, state) -> true),
                                    "Carry On placed the carried carcass on the floor");
                            h.assertTrue(h.getBlockState(destination).getValue(AbstractCarcassBlock.BLOCKSTATE_FRESH) == 1,
                                    "Carry On preserves the serialized hanging state");
                            h.assertTrue(h.getBlockState(destinationHook).isAir(), "the destination really has no support");
                            var placedBlockEntity = h.getBlockEntity(destination);
                            h.assertTrue(placedBlockEntity instanceof CarcassBlockEntity,
                                    "real Carry On placement installed no carcass block entity; state=" + h.getBlockState(destination));
                            CarcassBlockEntity placed = (CarcassBlockEntity) placedBlockEntity;
                            pausedTicks[0] = placed.bleedTicks();
                            pausedFills[0] = placed.fills();
                            h.assertTrue(placed.isBleeding() && pausedFills[0] >= 2,
                                    "real placement preserved active progress: " + carried[0].tile());
                        } catch (ReflectiveOperationException e) {
                            throw new AssertionError("Carry On placement API changed", e);
                        }
                    })
                    .thenIdle(100)
                    .thenExecute(() -> {
                        var pausedBlockEntity = h.getBlockEntity(destination);
                        h.assertTrue(pausedBlockEntity instanceof CarcassBlockEntity,
                                "paused Carry On placement lost its block entity; state=" + h.getBlockState(destination));
                        CarcassBlockEntity paused = (CarcassBlockEntity) pausedBlockEntity;
                        h.assertTrue(paused.isBleeding() && paused.bleedTicks() == pausedTicks[0]
                                        && paused.fills() == pausedFills[0],
                                "unsupported state=1 placement pauses ticks and fills without clearing progress");
                        h.assertTrue(ProcessSafetyTests.grate(h, destinationGrate) == 0,
                                "the unsupported placement emitted no blood");
                        h.setBlock(destinationHook, TestSupport.butcheryBlock("hook").defaultBlockState());
                    })
                    .thenWaitUntil(() -> h.assertTrue(h.getBlockState(destination).is(ModBlocks.of(def).drained().get()),
                            "adding real support resumes and finishes bleeding"))
                    .thenExecute(() -> {
                        int total = ProcessSafetyTests.grate(h, sourceGrate) + ProcessSafetyTests.grate(h, destinationGrate);
                        h.assertTrue(total == def.blood().millibuckets(),
                                "pickup, pause and resume pay one carcass of blood, got " + total);
                    })
                    .thenSucceed();
        } catch (ReflectiveOperationException e) {
            throw new AssertionError("Carry On API changed", e);
        }
    }

    /** Small, large, variant-bearing, and mid-cut carcasses round-trip through Carry On and pay remaining cuts once. */
    @GameTest(template = "empty", timeoutTicks = 100)
    public static void smallLargeVariantAndPartialCarcassesSurviveCarryRoundTrip(GameTestHelper h) {
        if (!ModList.get().isLoaded("carryon")) {
            h.succeed();
            return;
        }
        try {
            Api api = api();
            record Spec(String mob, boolean drained, int stage, String flag, boolean flagValue, Set<String> remainingStages) {}
            List<Spec> specs = List.of(
                    new Spec("rattlesnake", false, 0, "", false, Set.of()),
                    new Spec("elephant", true, 0, "Tusked", true, Set.of(MobDef.HEAD, "skin", MobDef.CUT_1, MobDef.CUT_2, MobDef.CUT_3)),
                    new Spec("tiger", true, 0, "White", true, Set.of(MobDef.HEAD, "skin", MobDef.CUT_1, MobDef.CUT_2, MobDef.CUT_3)),
                    new Spec("bison", true, 8, "", false, Set.of(MobDef.CUT_2, MobDef.CUT_3))
            );
            ServerPlayer carrier = TestSupport.advancementPlayer(h);
            for (int i = 0; i < specs.size(); i++) {
                Spec spec = specs.get(i);
                MobDef def = MobDefs.byId(spec.mob());
                BlockPos src = new BlockPos(1 + i, 1, 1);
                BlockPos dst = new BlockPos(1 + i, 1, 4);
                CompoundTag look = new CompoundTag();
                if (!spec.flag().isEmpty()) look.putBoolean(spec.flag(), spec.flagValue());
                CompatTestSupport.place(h, def, spec.drained(), src, spec.stage(), look);

                carrier.setPos(h.absolutePos(src).getX() + .5, h.absolutePos(src).getY(), h.absolutePos(src).getZ() + 2.0);
                Carried carried = pickUp(h, api, carrier, src);
                h.assertTrue(h.getBlockState(src).isAir(), spec.mob() + " source detached");
                reload(h, api, carrier, carried.serialized());
                carrier.tickCount++;
                carrier.setPos(h.absolutePos(dst).getX() + .5, h.absolutePos(dst).getY() + 3, h.absolutePos(dst).getZ() + 2.0);
                h.assertTrue(place(h, api, carrier, dst, (pos, state) -> true), spec.mob() + " destination placed");
                h.assertTrue(!carrying(api, carrier), spec.mob() + " carrier cleared");

                BlockState placedState = h.getBlockState(dst);
                h.assertTrue(((AbstractCarcassBlock) placedState.getBlock()).stage(placedState) == spec.stage(),
                        spec.mob() + " stage preserved");
                CarcassBlockEntity placedBe = (CarcassBlockEntity) h.getBlockEntity(dst);
                if (!spec.flag().isEmpty()) {
                    h.assertTrue(placedBe.mobData().getBoolean(spec.flag()) == spec.flagValue(),
                            spec.mob() + " variant preserved");
                }
                if (!spec.remainingStages().isEmpty()) {
                    var butcher = TestSupport.player(h);
                    Map<String, Map<Item, Integer>> stages = CompatTestSupport.process(h, dst, butcher);
                    h.assertTrue(stages.keySet().equals(spec.remainingStages()),
                            spec.mob() + " paid only remaining stages: " + stages.keySet());
                    TestSupport.clearItems(h);
                }
            }
            h.succeed();
        } catch (ReflectiveOperationException e) {
            throw new AssertionError("Carry On round-trip API changed", e);
        }
    }

    /** Pre-mixin gate selects coherent per-version adapters, disables safely on drift, and never leaks client claims on server. */
    @GameTest(template = "empty")
    public static void carryOnCapabilityGateSelectsVerifiedContractsAndRejectsDrift(GameTestHelper h) {
        boolean loaded = ModList.get().isLoaded("carryon");
        CarryOnGate.Result live = CarryOnGate.result();
        if (!loaded) {
            h.assertTrue(live.state() == CarryOnGate.State.ABSENT && !live.active(),
                    "absent Carry On leaves gate inactive: " + live);
        } else {
            h.assertTrue(live.state() == CarryOnGate.State.DEDICATED_SERVER && !live.active(),
                    "dedicated GameTest server never enables client Carry On mixins: " + live);
        }

        List<String> lines = new ArrayList<>();
        CommandSource recorder = new CommandSource() {
            @Override public void sendSystemMessage(Component component) { lines.add(component.getString()); }
            @Override public boolean acceptsSuccess() { return true; }
            @Override public boolean acceptsFailure() { return true; }
            @Override public boolean shouldInformAdmins() { return false; }
        };
        CommandSourceStack stack = new CommandSourceStack(recorder, Vec3.ZERO, Vec2.ZERO,
                h.getLevel(), 4, "Test", Component.literal("Test"), h.getLevel().getServer(), null);
        h.getLevel().getServer().getCommands().performPrefixedCommand(stack, "alexsbutchery compat status");
        h.assertTrue(lines.stream().anyMatch(l -> l.contains("Carry On (carryon):") && l.contains("client-side")),
                "dedicated server status reports server Carry On fact without asserting client state: " + lines);

        // Verify deterministic ASM bytecode contract probe across 2.2.6.13, 2.2.7, 2.2.8, unknown versions, and broken targets.
        Map<String, byte[]> legacyFixture = syntheticCarryOnClasses(false, "getNbt", 0.6F, 1.2F, 2.5F, true);
        Map<String, byte[]> modernFixture = syntheticCarryOnClasses(true, "getNbt", 0.6F, 1.2F, 2.5F, true);

        CarryOnGate.Result v226Toml = CarryOnGate.probe("2.2.6", legacyFixture::get, () -> null);
        CarryOnGate.Result v226 = CarryOnGate.probe("2.2.6.13", legacyFixture::get, () -> null);
        h.assertTrue(v226Toml.active() && v226Toml.adapter() == CarryOnGate.Adapter.V2_2_6
                        && v226.active() && v226.adapter() == CarryOnGate.Adapter.V2_2_6
                        && Math.abs(v226.contract().thirdPersonScale() - 0.6F) < 1.0E-4F,
                "2.2.6 / 2.2.6.13 shape selects V2_2_6: " + v226Toml + ", " + v226);

        CarryOnGate.Result v227 = CarryOnGate.probe("2.2.7", modernFixture::get, () -> null);
        CarryOnGate.Result v228 = CarryOnGate.probe("2.2.8", modernFixture::get, () -> null);
        h.assertTrue(v227.active() && v227.adapter() == CarryOnGate.Adapter.V2_2_8
                        && v228.active() && v228.adapter() == CarryOnGate.Adapter.V2_2_8,
                "2.2.7 and 2.2.8 shapes select V2_2_8: " + v227 + ", " + v228);

        CarryOnGate.Result unknownVer = CarryOnGate.probe("2.2.99", modernFixture::get, () -> null);
        h.assertTrue(!unknownVer.active() && unknownVer.state() == CarryOnGate.State.UNSUPPORTED_VERSION
                        && unknownVer.adapter() == CarryOnGate.Adapter.NONE,
                "unreviewed version stays disabled despite matching bytecode: " + unknownVer);

        CarryOnGate.Result crossMismatch = CarryOnGate.probe("2.2.8", legacyFixture::get, () -> null);
        h.assertTrue(!crossMismatch.active() && crossMismatch.state() == CarryOnGate.State.UNSUPPORTED_SHAPE,
                "2.2.8 missing renderBlock call in drawThirdPerson fails safely before transformation: " + crossMismatch);

        CarryOnGate.Result renamedNbt = CarryOnGate.probe("2.2.8",
                syntheticCarryOnClasses(true, "getPayloadNbt", 0.6F, 1.2F, 2.5F, true)::get, () -> null);
        h.assertTrue(!renamedNbt.active() && renamedNbt.state() == CarryOnGate.State.UNSUPPORTED_SHAPE,
                "CarryOnData.getNbt() rename disables entire adapter cleanly: " + renamedNbt);

        CarryOnGate.Result changedScale = CarryOnGate.probe("2.2.8",
                syntheticCarryOnClasses(true, "getNbt", 0.85F, 1.2F, 2.5F, true)::get, () -> null);
        h.assertTrue(!changedScale.active() && changedScale.state() == CarryOnGate.State.UNSUPPORTED_SHAPE,
                "CarryRenderHelper scale drift disables adapter instead of mis-scaling: " + changedScale);

        CarryOnGate.Result missingPlayerLocal = CarryOnGate.probe("2.2.8",
                syntheticCarryOnClasses(true, "getNbt", 0.6F, 1.2F, 2.5F, false)::get, () -> null);
        h.assertTrue(!missingPlayerLocal.active() && missingPlayerLocal.state() == CarryOnGate.State.UNSUPPORTED_SHAPE,
                "missing Player local in drawThirdPerson disables adapter: " + missingPlayerLocal);

        CarryOnGate.Result noMixinExtras = CarryOnGate.probe("2.2.8", modernFixture::get, () -> "missing MixinExtras");
        h.assertTrue(!noMixinExtras.active() && noMixinExtras.state() == CarryOnGate.State.UNSUPPORTED_SHAPE,
                "missing MixinExtras bootstrap disables adapter without crashing: " + noMixinExtras);

        h.succeed();
    }

    private static Map<String, byte[]> syntheticCarryOnClasses(boolean useRenderBlock, String nbtGetterName,
                                                               float generalScale, float heightDivisor,
                                                               float firstPersonScale, boolean includePlayerLocal) {
        Map<String, byte[]> map = new HashMap<>();
        String player = "net/minecraft/world/entity/player/Player";
        String playerDesc = "L" + player + ";";
        String tagDesc = "Lnet/minecraft/nbt/CompoundTag;";
        String blockDesc = "Lnet/minecraft/world/level/block/Block;";
        String stateDesc = "Lnet/minecraft/world/level/block/state/BlockState;";
        String poseDesc = "Lcom/mojang/blaze3d/vertex/PoseStack;";
        String matrixDesc = "Lorg/joml/Matrix4f;";
        String bufDesc = "Lnet/minecraft/client/renderer/MultiBufferSource;";
        String stackDesc = "Lnet/minecraft/world/item/ItemStack;";
        String modelDesc = "Lnet/minecraft/client/resources/model/BakedModel;";
        String carryData = "tschipp/carryon/common/carry/CarryOnData";
        String carryType = "tschipp/carryon/common/carry/CarryOnData$CarryType";
        String helper = "tschipp/carryon/client/render/CarryRenderHelper";

        ClassWriter cw = new ClassWriter(0);
        cw.visit(Opcodes.V21, Opcodes.ACC_PUBLIC, carryData, null, "java/lang/Object", null);
        emptyMethod(cw, Opcodes.ACC_PUBLIC, nbtGetterName, "()" + tagDesc);
        emptyMethod(cw, Opcodes.ACC_PUBLIC, "getBlock", "()" + stateDesc);
        emptyMethod(cw, Opcodes.ACC_PUBLIC, "getContentNbt", "()" + tagDesc);
        emptyMethod(cw, Opcodes.ACC_PUBLIC, "getActiveScript", "()Ljava/util/Optional;");
        emptyMethod(cw, Opcodes.ACC_PUBLIC, "isCarrying", "(L" + carryType + ";)Z");
        cw.visitEnd();
        map.put(carryData, cw.toByteArray());

        cw = new ClassWriter(0);
        cw.visit(Opcodes.V21, Opcodes.ACC_PUBLIC, carryType, null, "java/lang/Object", null);
        cw.visitField(Opcodes.ACC_PUBLIC | Opcodes.ACC_STATIC, "BLOCK", "L" + carryType + ";", null, null).visitEnd();
        cw.visitEnd();
        map.put(carryType, cw.toByteArray());

        cw = new ClassWriter(0);
        cw.visit(Opcodes.V21, Opcodes.ACC_PUBLIC, "tschipp/carryon/common/carry/CarryOnDataManager", null, "java/lang/Object", null);
        emptyMethod(cw, Opcodes.ACC_PUBLIC | Opcodes.ACC_STATIC, "getCarryData", "(" + playerDesc + ")L" + carryData + ";");
        cw.visitEnd();
        map.put("tschipp/carryon/common/carry/CarryOnDataManager", cw.toByteArray());

        cw = new ClassWriter(0);
        cw.visit(Opcodes.V21, Opcodes.ACC_PUBLIC, "tschipp/carryon/client/modeloverride/ModelOverrideHandler", null, "java/lang/Object", null);
        emptyMethod(cw, Opcodes.ACC_PUBLIC | Opcodes.ACC_STATIC, "getModelOverride", "(" + stateDesc + tagDesc + ")Ljava/util/Optional;");
        cw.visitEnd();
        map.put("tschipp/carryon/client/modeloverride/ModelOverrideHandler", cw.toByteArray());

        String script = "tschipp/carryon/common/scripting/CarryOnScript";
        String scriptRender = "tschipp/carryon/common/scripting/CarryOnScript$ScriptRender";
        cw = new ClassWriter(0);
        cw.visit(Opcodes.V21, Opcodes.ACC_PUBLIC, script, null, "java/lang/Object", null);
        emptyMethod(cw, Opcodes.ACC_PUBLIC, "scriptRender", "()L" + scriptRender + ";");
        cw.visitEnd();
        map.put(script, cw.toByteArray());

        cw = new ClassWriter(0);
        cw.visit(Opcodes.V21, Opcodes.ACC_PUBLIC, scriptRender, null, "java/lang/Object", null);
        emptyMethod(cw, Opcodes.ACC_PUBLIC, "renderNameBlock", "()Ljava/util/Optional;");
        emptyMethod(cw, Opcodes.ACC_PUBLIC, "renderNameEntity", "()Ljava/util/Optional;");
        emptyMethod(cw, Opcodes.ACC_PUBLIC, "renderNBT", "()Ljava/util/Optional;");
        cw.visitEnd();
        map.put(scriptRender, cw.toByteArray());

        cw = new ClassWriter(0);
        cw.visit(Opcodes.V21, Opcodes.ACC_PUBLIC, helper, null, "java/lang/Object", null);
        MethodVisitor mv = cw.visitMethod(Opcodes.ACC_PUBLIC | Opcodes.ACC_STATIC, "applyGeneralTransformations",
                "(" + playerDesc + "F" + poseDesc + ")V", null, null);
        mv.visitCode();
        mv.visitVarInsn(Opcodes.ALOAD, 2);
        mv.visitLdcInsn(generalScale);
        mv.visitLdcInsn(generalScale);
        mv.visitLdcInsn(generalScale);
        mv.visitMethodInsn(Opcodes.INVOKEVIRTUAL, "com/mojang/blaze3d/vertex/PoseStack", "scale", "(FFF)V", false);
        mv.visitInsn(Opcodes.RETURN);
        mv.visitMaxs(4, 3);
        mv.visitEnd();

        mv = cw.visitMethod(Opcodes.ACC_PUBLIC | Opcodes.ACC_STATIC, "applyBlockTransformations",
                "(" + playerDesc + "F" + poseDesc + blockDesc + ")V", null, null);
        mv.visitCode();
        mv.visitVarInsn(Opcodes.ALOAD, 0);
        mv.visitVarInsn(Opcodes.FLOAD, 1);
        mv.visitVarInsn(Opcodes.ALOAD, 2);
        mv.visitMethodInsn(Opcodes.INVOKESTATIC, helper, "applyGeneralTransformations", "(" + playerDesc + "F" + poseDesc + ")V", false);
        mv.visitVarInsn(Opcodes.ALOAD, 0);
        mv.visitMethodInsn(Opcodes.INVOKESTATIC, helper, "getRenderHeight", "(" + playerDesc + ")F", false);
        mv.visitInsn(Opcodes.FCONST_1);
        mv.visitInsn(Opcodes.FSUB);
        mv.visitLdcInsn(heightDivisor);
        mv.visitInsn(Opcodes.FDIV);
        mv.visitInsn(Opcodes.POP);
        mv.visitInsn(Opcodes.RETURN);
        mv.visitMaxs(4, 4);
        mv.visitEnd();

        emptyMethod(cw, Opcodes.ACC_PUBLIC | Opcodes.ACC_STATIC, "getRenderHeight", "(" + playerDesc + ")F");
        emptyMethod(cw, Opcodes.ACC_PUBLIC | Opcodes.ACC_STATIC, "performScriptTransformation", "(" + poseDesc + "L" + script + ";)V");
        emptyMethod(cw, Opcodes.ACC_PUBLIC | Opcodes.ACC_STATIC, "renderBakedModel", "(" + stackDesc + poseDesc + bufDesc + "I" + modelDesc + ")V");
        if (useRenderBlock) {
            emptyMethod(cw, Opcodes.ACC_PUBLIC | Opcodes.ACC_STATIC, "renderBlock", "(" + stateDesc + stackDesc + poseDesc + bufDesc + "I" + modelDesc + ")V");
        }
        cw.visitEnd();
        map.put(helper, cw.toByteArray());

        String carriedRender = "tschipp/carryon/client/render/CarriedObjectRender";
        cw = new ClassWriter(0);
        cw.visit(Opcodes.V21, Opcodes.ACC_PUBLIC, carriedRender, null, "java/lang/Object", null);
        mv = cw.visitMethod(Opcodes.ACC_PRIVATE | Opcodes.ACC_STATIC, "drawFirstPersonBlock",
                "(" + playerDesc + bufDesc + poseDesc + "I" + stateDesc + ")V", null, null);
        mv.visitCode();
        mv.visitVarInsn(Opcodes.ALOAD, 2);
        mv.visitLdcInsn(firstPersonScale);
        mv.visitLdcInsn(firstPersonScale);
        mv.visitLdcInsn(firstPersonScale);
        mv.visitMethodInsn(Opcodes.INVOKEVIRTUAL, "com/mojang/blaze3d/vertex/PoseStack", "scale", "(FFF)V", false);
        mv.visitInsn(Opcodes.RETURN);
        mv.visitMaxs(4, 5);
        mv.visitEnd();

        mv = cw.visitMethod(Opcodes.ACC_PUBLIC | Opcodes.ACC_STATIC, "drawThirdPerson", "(F" + matrixDesc + ")V", null, null);
        mv.visitCode();
        if (includePlayerLocal) {
            mv.visitInsn(Opcodes.ACONST_NULL);
            mv.visitTypeInsn(Opcodes.CHECKCAST, player);
            mv.visitVarInsn(Opcodes.ASTORE, 2);
        }
        mv.visitInsn(Opcodes.ACONST_NULL);
        mv.visitVarInsn(Opcodes.FLOAD, 0);
        mv.visitInsn(Opcodes.ACONST_NULL);
        mv.visitInsn(Opcodes.ACONST_NULL);
        mv.visitMethodInsn(Opcodes.INVOKESTATIC, helper, "applyBlockTransformations", "(" + playerDesc + "F" + poseDesc + blockDesc + ")V", false);
        if (useRenderBlock) {
            mv.visitInsn(Opcodes.ACONST_NULL);
            mv.visitInsn(Opcodes.ACONST_NULL);
            mv.visitInsn(Opcodes.ACONST_NULL);
            mv.visitInsn(Opcodes.ACONST_NULL);
            mv.visitInsn(Opcodes.ICONST_0);
            mv.visitInsn(Opcodes.ACONST_NULL);
            mv.visitMethodInsn(Opcodes.INVOKESTATIC, helper, "renderBlock", "(" + stateDesc + stackDesc + poseDesc + bufDesc + "I" + modelDesc + ")V", false);
        } else {
            mv.visitInsn(Opcodes.ACONST_NULL);
            mv.visitInsn(Opcodes.ACONST_NULL);
            mv.visitInsn(Opcodes.ACONST_NULL);
            mv.visitInsn(Opcodes.ICONST_0);
            mv.visitInsn(Opcodes.ACONST_NULL);
            mv.visitMethodInsn(Opcodes.INVOKESTATIC, helper, "renderBakedModel", "(" + stackDesc + poseDesc + bufDesc + "I" + modelDesc + ")V", false);
        }
        mv.visitInsn(Opcodes.RETURN);
        mv.visitMaxs(7, 4);
        mv.visitEnd();
        cw.visitEnd();
        map.put(carriedRender, cw.toByteArray());
        return map;
    }

    private static void emptyMethod(ClassWriter cw, int access, String name, String desc) {
        MethodVisitor mv = cw.visitMethod(access, name, desc, null, null);
        mv.visitCode();
        if (desc.endsWith(")V")) mv.visitInsn(Opcodes.RETURN);
        else if (desc.endsWith(")Z")) { mv.visitInsn(Opcodes.ICONST_0); mv.visitInsn(Opcodes.IRETURN); }
        else if (desc.endsWith(")F")) { mv.visitInsn(Opcodes.FCONST_1); mv.visitInsn(Opcodes.FRETURN); }
        else { mv.visitInsn(Opcodes.ACONST_NULL); mv.visitInsn(Opcodes.ARETURN); }
        mv.visitMaxs(1, 8);
        mv.visitEnd();
    }

    private static void prepare(GameTestHelper h, BlockPos pos, boolean antlered, boolean processed,
                                int bleedTicks, int fills, String unknown) {
        BlockState state = processed
                ? ModBlocks.of(MobDefs.byId("moose")).drained().get().defaultBlockState()
                        .setValue(AbstractCarcassBlock.BLOCKSTATE_STAGED, 9)
                : ModBlocks.of(MobDefs.byId("moose")).carcass().get().defaultBlockState()
                        .setValue(AbstractCarcassBlock.BLOCKSTATE_FRESH, 1);
        h.setBlock(pos, state);
        CarcassBlockEntity entity = (CarcassBlockEntity) h.getBlockEntity(pos);
        CompoundTag saved = new CompoundTag();
        CompoundTag mob = new CompoundTag();
        mob.putBoolean("Antlered", antlered);
        saved.put(CarcassBlockEntity.MOB_DATA, mob);
        if (!processed) {
            saved.putBoolean("Bleeding", true);
            saved.putInt("BleedTicks", bleedTicks);
            saved.putInt("Fills", fills);
        }
        saved.put("NeoForgeData", new CompoundTag());
        saved.getCompound("NeoForgeData").putString("CarryUnknown", unknown);
        entity.loadWithComponents(saved, h.getLevel().registryAccess());
    }

    private static Carried pickUp(GameTestHelper h, Api api, ServerPlayer player, BlockPos relative) throws ReflectiveOperationException {
        arm(api, player);
        boolean[] callback = {false};
        BiFunction<BlockState, BlockPos, Boolean> allowed = (state, pos) -> { callback[0] = true; return true; };
        boolean picked = (boolean) api.pickup().invoke(null, player, h.absolutePos(relative), h.getLevel(), allowed);
        h.assertTrue(picked && callback[0], "Carry On's real pickup and permission callback succeed");
        Object data = api.getData().invoke(null, player);
        CompoundTag serialized = ((CompoundTag) api.getNbt().invoke(data)).copy();
        return new Carried(serialized, serialized.getCompound("tile").copy());
    }

    private static void reload(GameTestHelper h, Api api, ServerPlayer player, CompoundTag serialized) throws ReflectiveOperationException {
        Object reloaded = api.constructor().getParameterCount() == 2
                ? api.constructor().newInstance(serialized.copy(), h.getLevel().registryAccess())
                : api.constructor().newInstance(serialized.copy());
        api.setData().invoke(null, player, reloaded);
        player.tickCount++;
        h.assertTrue(carrying(api, player), "session-reloaded CarryOnData is still carrying the block");
    }

    private static void arm(Api api, ServerPlayer player) throws ReflectiveOperationException {
        Object data = api.getData().invoke(null, player);
        api.setKeyPressed().invoke(data, true);
        api.setData().invoke(null, player, data);
        player.tickCount++;
    }

    private static boolean place(GameTestHelper h, Api api, ServerPlayer player, BlockPos relative,
                                 BiFunction<BlockPos, BlockState, Boolean> permission) throws ReflectiveOperationException {
        BlockPos abs = h.absolutePos(relative);
        return api.placeTakesHitVec()
                ? (boolean) api.place().invoke(null, player, abs, Direction.UP, Vec3.atCenterOf(abs), permission)
                : (boolean) api.place().invoke(null, player, abs, Direction.UP, permission);
    }

    private static boolean carrying(Api api, ServerPlayer player) throws ReflectiveOperationException {
        return (boolean) api.isCarrying().invoke(api.getData().invoke(null, player));
    }

    private static void assertTile(GameTestHelper h, CompoundTag tile, boolean antlered, int ticks, int fills, String unknown) {
        h.assertTrue(tile.getCompound(CarcassBlockEntity.MOB_DATA).getBoolean("Antlered") == antlered, "captured tile keeps MobData variant");
        if (ticks > 0) h.assertTrue(tile.getInt("BleedTicks") == ticks && tile.getInt("Fills") == fills, "captured tile keeps processing counters");
        h.assertTrue(unknown.equals(tile.getCompound("NeoForgeData").getString("CarryUnknown")), "captured tile keeps unknown fields");
    }

    private static Api api() throws ReflectiveOperationException {
        Class<?> carry = Class.forName("tschipp.carryon.common.carry.CarryOnData");
        Class<?> manager = Class.forName("tschipp.carryon.common.carry.CarryOnDataManager");
        Class<?> pickup = Class.forName("tschipp.carryon.common.carry.PickupHandler");
        Class<?> placement = Class.forName("tschipp.carryon.common.carry.PlacementHandler");
        Constructor<?> ctor;
        try {
            ctor = carry.getConstructor(CompoundTag.class, net.minecraft.core.HolderLookup.Provider.class);
        } catch (NoSuchMethodException e) {
            ctor = carry.getConstructor(CompoundTag.class);
        }
        Method place;
        boolean placeTakesHitVec = false;
        try {
            place = placement.getMethod("tryPlaceBlock", ServerPlayer.class, BlockPos.class, Direction.class, BiFunction.class);
        } catch (NoSuchMethodException e) {
            place = placement.getMethod("tryPlaceBlock", ServerPlayer.class, BlockPos.class, Direction.class, Vec3.class, BiFunction.class);
            placeTakesHitVec = true;
        }
        return new Api(carry, ctor, manager.getMethod("getCarryData", Player.class),
                manager.getMethod("setCarryData", Player.class, carry), carry.getMethod("getBlock"), carry.getMethod("getNbt"),
                carry.getMethod("setKeyPressed", boolean.class), carry.getMethod("isCarrying"),
                pickup.getMethod("tryPickUpBlock", ServerPlayer.class, BlockPos.class, Level.class, BiFunction.class),
                place, placeTakesHitVec);
    }

    private CarryOnCompatibilityTests() {}
}
