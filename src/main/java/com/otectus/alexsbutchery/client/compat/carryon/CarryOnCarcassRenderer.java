package com.otectus.alexsbutchery.client.compat.carryon;

import com.mojang.blaze3d.vertex.PoseStack;
import com.otectus.alexsbutchery.AlexsButchery;
import com.otectus.alexsbutchery.block.entity.CarcassBlockEntity;
import com.otectus.alexsbutchery.block.MobBlock;
import com.otectus.alexsbutchery.client.compat.carryon.mixin.CarryOnDataAccessor;
import com.otectus.alexsbutchery.client.render.CarcassModels;
import com.otectus.alexsbutchery.client.render.CarcassPresentation;
import com.otectus.alexsbutchery.client.render.CarcassVisualState;
import com.otectus.alexsbutchery.config.ClientConfig;
import com.otectus.alexsbutchery.mixin.compat.CarryOnGate;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;
import org.joml.Matrix3f;
import org.joml.Matrix4f;
import tschipp.carryon.client.modeloverride.ModelOverrideHandler;
import tschipp.carryon.client.render.CarryRenderHelper;
import tschipp.carryon.common.carry.CarryOnData;
import tschipp.carryon.common.carry.CarryOnDataManager;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicBoolean;

/**
 * Client-only boundary around verified Carry On 1.20.1 contracts (2.1.2.7 and 2.1.5/2.1.6).
 * All mixin callers are gated before class transformation by {@link CarryOnGate}.
 */
public final class CarryOnCarcassRenderer {
    private static final CompoundTag EMPTY_TAG = new CompoundTag();
    private static final AtomicBoolean WARNED = new AtomicBoolean();

    private record Candidate(CarryOnData data, CarcassVisualState visual) {}
    private record Cached(int levelIdentity, CompoundTag block, CompoundTag appearance, CarcassVisualState visual) {}
    private record SavedPose(PoseStack.Pose frame, Matrix4f pose, Matrix3f normal) {
        static SavedPose capture(PoseStack stack) {
            PoseStack.Pose top = stack.last();
            return new SavedPose(top, new Matrix4f(top.pose()), new Matrix3f(top.normal()));
        }

        void restore(PoseStack stack) {
            while (stack.last() != frame) stack.popPose();
            frame.pose().set(pose);
            frame.normal().set(normal);
        }
    }
    private record ThirdPersonContext(Player player, @Nullable Candidate candidate,
                                      @Nullable Matrix4f nativePose, @Nullable Matrix3f nativeNormal) {}

    private static final Map<UUID, Cached> VISUALS = new LinkedHashMap<>(16, .75F, true) {
        @Override protected boolean removeEldestEntry(Map.Entry<UUID, Cached> entry) { return size() > 64; }
    };
    private static final ThreadLocal<ThirdPersonContext> ACTIVE_THIRD_PERSON = new ThreadLocal<>();

    static {
        CarcassModels.addClearListener(CarryOnCarcassRenderer::clear);
    }

    /** Replaces the camera-frame icon render. Carry On's 2.5 scale existed to undo ordinary item icon fitting. */
    public static boolean renderFirstPerson(Player player, MultiBufferSource buffers, PoseStack pose, int light) {
        Candidate candidate = candidate(player);
        if (candidate == null) return false;
        SavedPose saved = SavedPose.capture(pose);
        try {
            pose.pushPose();
            // The presentation anchors its measured torso at this camera-space grip. No selection bounds participate.
            pose.translate(0, -0.52, -1.15);
            candidate.data().getActiveScript().ifPresent(script -> CarryRenderHelper.performScriptTransformation(pose, script));
            CarcassPresentation.renderCarry(candidate.visual(), true, pose, buffers, light, OverlayTexture.NO_OVERLAY);
            return true;
        } catch (RuntimeException error) {
            warn(error);
            return false;
        } finally {
            saved.restore(pose);
        }
    }

    /**
     * Retains Carry On's player position, interpolated yaw, crouch, swimming and fall-flying transforms. It then
     * removes the generic selection-height adjustment and item scale from the verified contract, leaving one grip frame,
     * while recording the exact native block transform in case {@link #renderThirdPerson} later falls back.
     */
    public static boolean applyThirdPersonTransform(Player player, float partialTick, PoseStack pose, Block renderedBlock) {
        ACTIVE_THIRD_PERSON.remove();
        Candidate candidate = candidate(player);
        if (candidate == null) {
            ACTIVE_THIRD_PERSON.set(new ThirdPersonContext(player, null, null, null));
            return false;
        }
        CarryOnGate.Contract contract = CarryOnGate.result().contract();
        SavedPose saved = SavedPose.capture(pose);
        try {
            CarryRenderHelper.applyBlockTransformations(player, partialTick, pose, renderedBlock);
            Matrix4f nativePose = new Matrix4f(pose.last().pose());
            Matrix3f nativeNormal = new Matrix3f(pose.last().normal());
            float genericHeight = CarryRenderHelper.getRenderHeight(player);
            pose.translate(0, (genericHeight - 1F) / contract.heightDivisor(), 0);
            float inverseScale = 1F / contract.thirdPersonScale();
            pose.scale(inverseScale, inverseScale, inverseScale);
            ACTIVE_THIRD_PERSON.set(new ThirdPersonContext(player, candidate, nativePose, nativeNormal));
            return true;
        } catch (RuntimeException error) {
            saved.restore(pose);
            ACTIVE_THIRD_PERSON.set(new ThirdPersonContext(player, null, null, null));
            warn(error);
            return false;
        }
    }

    /**
     * Called at the per-player block draw invocation, after Carry On's cosmetic script transform. Consumes the exact
     * {@link Candidate} resolved during {@link #applyThirdPersonTransform}; if rendering fails mid-draw, restores
     * Carry On's native block+script matrix on {@code pose} before returning {@code false} to {@code original.call}.
     */
    public static boolean renderThirdPerson(Player player, MultiBufferSource buffers, PoseStack pose, int light) {
        ThirdPersonContext context = ACTIVE_THIRD_PERSON.get();
        ACTIVE_THIRD_PERSON.remove();
        Candidate candidate;
        if (context != null && context.player() == player) {
            candidate = context.candidate();
        } else {
            candidate = candidate(player);
        }
        if (candidate == null) return false;
        SavedPose saved = SavedPose.capture(pose);
        boolean succeeded = false;
        try {
            CarcassPresentation.renderCarry(candidate.visual(), false, pose, buffers, light, OverlayTexture.NO_OVERLAY);
            succeeded = true;
            return true;
        } catch (RuntimeException error) {
            warn(error);
            return false;
        } finally {
            saved.restore(pose);
            if (!succeeded && context != null && context.player() == player && context.nativePose() != null && context.nativeNormal() != null) {
                pose.last().pose().set(context.nativePose());
                pose.last().normal().set(context.nativeNormal());
                try {
                    candidate.data().getActiveScript().ifPresent(script -> CarryRenderHelper.performScriptTransformation(pose, script));
                } catch (RuntimeException ignored) {
                    pose.last().pose().set(context.nativePose());
                    pose.last().normal().set(context.nativeNormal());
                }
            }
        }
    }

    public static int cachedPlayerVisuals() {
        return VISUALS.size();
    }

    private static CarryOnData data(Player player) {
        return player != null && ClientConfig.CARRY_ON_PRESENTATION.get() ? CarryOnDataManager.getCarryData(player) : null;
    }

    private static Candidate candidate(Player player) {
        try {
            CarryOnData data = data(player);
            CarcassVisualState visual = visual(player, data);
            return visual == null || hasIntentionalOverride(data, visual.state()) ? null : new Candidate(data, visual);
        } catch (RuntimeException error) {
            warn(error);
            return null;
        }
    }

    private static CarcassVisualState visual(Player player, CarryOnData data) {
        if (player == null) return null;
        UUID playerId = player.getUUID();
        if (data == null || !data.isCarrying(CarryOnData.CarryType.BLOCK)) {
            VISUALS.remove(playerId);
            return null;
        }
        CompoundTag raw = ((CarryOnDataAccessor) (Object) data).alexsbutchery$getRawCarryData();
        if (raw == null) {
            VISUALS.remove(playerId);
            return null;
        }
        int levelId = System.identityHashCode(player.level());
        CompoundTag blockTag = raw.contains("block", Tag.TAG_COMPOUND) ? raw.getCompound("block") : EMPTY_TAG;
        CompoundTag tile = raw.contains("tile", Tag.TAG_COMPOUND) ? raw.getCompound("tile") : EMPTY_TAG;
        CompoundTag appearance = tile.contains(CarcassBlockEntity.MOB_DATA, Tag.TAG_COMPOUND)
                ? tile.getCompound(CarcassBlockEntity.MOB_DATA) : EMPTY_TAG;
        Cached cached = VISUALS.get(playerId);
        // Carry On 2.1.5+ mutates CarryOnData.nbt in place inside CarryOnDataCapability; compare against owned
        // defensive copies of block+MobData so in-place pickups or drops never serve a stale visual, while tick-counter
        // writes on raw NBT do not thrash the cache.
        if (cached != null && cached.levelIdentity() == levelId
                && cached.block().equals(blockTag) && cached.appearance().equals(appearance)) {
            return cached.visual();
        }
        BlockState state = data.getBlock(); // Unlike CarryRenderHelper.getRenderState(), retains the captured properties.
        if (!(state.getBlock() instanceof MobBlock)) {
            VISUALS.remove(playerId);
            return null;
        }
        CarcassVisualState visual = CarcassVisualState.from(state, tile);
        if (visual != null) {
            VISUALS.put(playerId, new Cached(levelId, blockTag.copy(), appearance.copy(), visual));
        } else {
            VISUALS.remove(playerId);
        }
        return visual;
    }

    /** Explicit block/item model substitutions win. Pure script transforms remain composable with this adapter. */
    private static boolean hasIntentionalOverride(CarryOnData data, BlockState actual) {
        if (ModelOverrideHandler.getModelOverride(actual, data.getContentNbt()).isPresent()) return true;
        return data.getActiveScript().map(script -> {
            var render = script.scriptRender();
            return render.renderNameBlock().isPresent() || render.renderNameEntity().isPresent() || render.renderNBT().isPresent();
        }).orElse(false);
    }

    private static void warn(RuntimeException error) {
        if (WARNED.compareAndSet(false, true)) {
            AlexsButchery.LOGGER.warn("Carry On carcass presentation failed; falling back to Carry On's renderer", error);
        }
    }

    private static void clear() {
        VISUALS.clear();
        ACTIVE_THIRD_PERSON.remove();
        WARNED.set(false);
    }

    private CarryOnCarcassRenderer() {}
}
