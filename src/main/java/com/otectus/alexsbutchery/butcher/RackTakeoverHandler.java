package com.otectus.alexsbutchery.butcher;

import com.otectus.alexsbutchery.AlexsButchery;
import com.otectus.alexsbutchery.block.SkinRackBlock;
import com.otectus.alexsbutchery.block.entity.SkinRackBlockEntity;
import com.otectus.alexsbutchery.compat.ButcheryHooks;
import com.otectus.alexsbutchery.def.ItemDefs;
import com.otectus.alexsbutchery.registry.ModBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.pattern.BlockInWorld;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.level.block.state.properties.Property;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.common.util.BlockSnapshot;
import net.neoforged.neoforge.common.util.TriState;
import net.neoforged.neoforge.event.EventHooks;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;

/**
 * Hanging one of our skins on Butchery's empty skin rack swaps the rack for ours, which cures it.
 */
@EventBusSubscriber(modid = AlexsButchery.MOD_ID)
public final class RackTakeoverHandler {

    @SubscribeEvent
    public static void onRightClickBlock(PlayerInteractEvent.RightClickBlock event) {
        if (event.getHand() != InteractionHand.MAIN_HAND || event.getUseItem() == TriState.FALSE) return;
        ItemStack stack = event.getItemStack();
        if (!isOurSkin(stack)) return;
        Level level = event.getLevel();
        BlockPos pos = event.getPos();
        BlockState clicked = level.getBlockState(pos);
        if (!clicked.is(ButcheryHooks.skinRack())) return;
        Property<?> stageProperty = clicked.getBlock().getStateDefinition().getProperty("blockstate");
        if (!(stageProperty instanceof IntegerProperty ip) || clicked.getValue(ip) != 0) return;
        Player player = event.getEntity();
        if (player.isSpectator()) return;

        event.setCanceled(true);
        if (!mayTakeOver(player, level, pos, stack)) {
            event.setCancellationResult(InteractionResult.FAIL);
            return;
        }
        if (level.isClientSide) {
            event.setCancellationResult(InteractionResult.SUCCESS);
            return;
        }
        event.setCancellationResult(takeOver(player, level, pos, clicked, stack));
    }

    static boolean mayTakeOver(Player player, Level level, BlockPos pos, ItemStack stack) {
        if (player.isSpectator()) return false;
        if (!player.getAbilities().mayBuild && !stack.canPlaceOnBlockInAdventureMode(new BlockInWorld(level, pos, false))) return false;
        return level.getWorldBorder().isWithinBounds(pos) && level.mayInteract(player, pos);
    }

    private static InteractionResult takeOver(Player player, Level level, BlockPos pos, BlockState clicked, ItemStack stack) {
        BlockSnapshot original = BlockSnapshot.create(level.dimension(), level, pos);
        BlockState ours = ModBlocks.SKIN_RACK.get().defaultBlockState();
        if (clicked.hasProperty(HorizontalDirectionalBlock.FACING)) ours = ours.setValue(SkinRackBlock.FACING, clicked.getValue(HorizontalDirectionalBlock.FACING));
        boolean placed = level.setBlock(pos, ours, Block.UPDATE_ALL);
        if (!placed || !(level.getBlockEntity(pos) instanceof SkinRackBlockEntity rack)) {
            if (placed) original.restore(Block.UPDATE_CLIENTS);
            return InteractionResult.FAIL;
        }
        rack.setSkin(stack);
        if (EventHooks.onBlockPlace(player, original, Direction.UP)) {
            restore(level, original);
            return InteractionResult.FAIL;
        }
        level.playSound(null, pos, SoundEvents.WOOL_PLACE, SoundSource.BLOCKS, 1.0F, 1.0F);
        player.swing(InteractionHand.MAIN_HAND, true);
        if (!player.getAbilities().instabuild) stack.shrink(1);
        if (player instanceof ServerPlayer sp) ButcheryHooks.grantAdvancement(sp, "step_toward_leather");
        return InteractionResult.SUCCESS;
    }

    private static void restore(Level level, BlockSnapshot original) {
        level.restoringBlockSnapshots = true;
        try {
            original.restore(Block.UPDATE_CLIENTS);
        } finally {
            level.restoringBlockSnapshots = false;
        }
    }

    static boolean isOurSkin(ItemStack stack) {
        ResourceLocation id = BuiltInRegistries.ITEM.getKey(stack.getItem());
        if (id == null || !id.getNamespace().equals(AlexsButchery.MOD_ID)) return false;
        ItemDefs.ItemDef def = ItemDefs.byId(id.getPath());
        return def != null && def.kind() == ItemDefs.Kind.SKIN;
    }

    private RackTakeoverHandler() {}
}
