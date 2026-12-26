package com.otectus.alexsbutchery.client.compat.carryon.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import com.mojang.blaze3d.vertex.PoseStack;
import com.otectus.alexsbutchery.client.compat.carryon.CarryOnCarcassRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import tschipp.carryon.client.render.CarriedObjectRender;

/**
 * Carry On 2.2.8+ visual adapter: {@code CarriedObjectRender#drawThirdPerson(float, org.joml.Matrix4f)} delegates
 * block drawing through {@code CarryRenderHelper.renderBlock(BlockState, ItemStack, PoseStack, MultiBufferSource, int, BakedModel)}.
 * Gated before Mixin application by {@code CarryOnGate}.
 */
@Mixin(value = CarriedObjectRender.class, remap = false)
public abstract class CarriedObjectRenderBlockMixin {
    @Inject(method = "drawFirstPersonBlock", at = @At("HEAD"), cancellable = true)
    private static void alexsbutchery$firstPerson(Player player, MultiBufferSource buffers, PoseStack pose,
                                                  int light, BlockState state, CallbackInfo callback) {
        if (CarryOnCarcassRenderer.renderFirstPerson(player, buffers, pose, light)) callback.cancel();
    }

    @WrapOperation(method = "drawThirdPerson", at = @At(value = "INVOKE",
            target = "Ltschipp/carryon/client/render/CarryRenderHelper;applyBlockTransformations("
                    + "Lnet/minecraft/world/entity/player/Player;FLcom/mojang/blaze3d/vertex/PoseStack;"
                    + "Lnet/minecraft/world/level/block/Block;)V"))
    private static void alexsbutchery$thirdPersonTransform(Player player, float partialTick, PoseStack pose,
                                                           Block block, Operation<Void> original) {
        if (!CarryOnCarcassRenderer.applyThirdPersonTransform(player, partialTick, pose, block)) {
            original.call(player, partialTick, pose, block);
        }
    }

    @WrapOperation(method = "drawThirdPerson", at = @At(value = "INVOKE",
            target = "Ltschipp/carryon/client/render/CarryRenderHelper;renderBlock("
                    + "Lnet/minecraft/world/level/block/state/BlockState;"
                    + "Lnet/minecraft/world/item/ItemStack;Lcom/mojang/blaze3d/vertex/PoseStack;"
                    + "Lnet/minecraft/client/renderer/MultiBufferSource;I"
                    + "Lnet/minecraft/client/resources/model/BakedModel;)V"))
    private static void alexsbutchery$thirdPersonDraw(BlockState state, ItemStack stack, PoseStack pose,
                                                      MultiBufferSource buffers, int light, BakedModel model,
                                                      Operation<Void> original, @Local Player player) {
        if (!CarryOnCarcassRenderer.renderThirdPerson(player, buffers, pose, light)) {
            original.call(state, stack, pose, buffers, light, model);
        }
    }
}
