package com.otectus.alexsbutchery.test;

import com.mojang.authlib.GameProfile;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ClientInformation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.common.util.FakePlayer;

import java.util.List;
import java.util.UUID;
import java.util.function.Consumer;

final class TestSupport {
    static final BlockPos ORIGIN = new BlockPos(2, 1, 2);
    /** The empty.nbt template is a cube of this many blocks. */
    static final int STRUCTURE_SIZE = 5;

    static FakePlayer player(GameTestHelper h) {
        FakePlayer player = new FakePlayer(h.getLevel(), new GameProfile(UUID.randomUUID(), "ButcherTest")) {
            @Override
            public boolean hasDisconnected() {
                return false;
            }
        };
        BlockPos pos = h.absolutePos(ORIGIN);
        player.setPos(pos.getX() + 0.5, pos.getY(), pos.getZ() + 2.5);
        return player;
    }

    static ItemStack butcheryItem(String path) {
        ResourceLocation id = ResourceLocation.fromNamespaceAndPath("butchery", path);
        Item item = BuiltInRegistries.ITEM.getOptional(id).orElse(Items.AIR);
        if (item == Items.AIR) throw new IllegalStateException("Butchery item missing: " + path);
        return new ItemStack(item);
    }

    static Block butcheryBlock(String path) {
        ResourceLocation id = ResourceLocation.fromNamespaceAndPath("butchery", path);
        Block block = BuiltInRegistries.BLOCK.getOptional(id).orElse(Blocks.AIR);
        if (block == Blocks.AIR) throw new IllegalStateException("Butchery block missing: " + path);
        return block;
    }

    static EntityType<?> alexsMob(String path) {
        ResourceLocation id = ResourceLocation.fromNamespaceAndPath("alexsmobs", path);
        return BuiltInRegistries.ENTITY_TYPE.getOptional(id)
                .orElseThrow(() -> new IllegalStateException("Alex's Mobs entity missing: " + path));
    }

    /**
     * A real server player for tests that check advancements: NeoForge's PlayerAdvancements never awards anything to a
     * FakePlayer. Standing south of the origin in survival.
     */
    static ServerPlayer advancementPlayer(GameTestHelper h) {
        ServerPlayer player = new ServerPlayer(h.getLevel().getServer(), h.getLevel(),
                new GameProfile(UUID.randomUUID(), "ButcherRecords"), ClientInformation.createDefault());
        player.connection = player(h).connection;
        player.setGameMode(GameType.SURVIVAL);
        BlockPos pos = h.absolutePos(ORIGIN);
        player.setPos(pos.getX() + 0.5, pos.getY(), pos.getZ() + 2.5);
        return player;
    }

    /** Kills the mob with the player's main-hand item, the way a melee kill would. */
    static void kill(GameTestHelper h, LivingEntity victim, Player player) {
        victim.hurt(h.getLevel().damageSources().playerAttack(player), 10_000F);
    }

    /** Right-clicks the block at {@code rel} with the player's main hand. */
    static InteractionResult use(GameTestHelper h, BlockPos rel, Player player) {
        BlockPos pos = h.absolutePos(rel);
        Vec3 hitVec = new Vec3(pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.99);
        BlockHitResult hit = new BlockHitResult(hitVec, Direction.SOUTH, pos, false);
        BlockState state = h.getLevel().getBlockState(pos);
        ItemStack held = player.getItemInHand(InteractionHand.MAIN_HAND);
        ItemInteractionResult itemResult = state.useItemOn(held, h.getLevel(), player, InteractionHand.MAIN_HAND, hit);
        if (itemResult.consumesAction() || itemResult == ItemInteractionResult.FAIL) {
            return itemResult.result();
        }
        if (itemResult == ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION) {
            return state.useWithoutItem(h.getLevel(), player, hit);
        }
        return InteractionResult.PASS;
    }

    static void enchant(GameTestHelper h, ItemStack stack, ResourceKey<Enchantment> key, int level) {
        Holder<Enchantment> holder = h.getLevel().registryAccess().lookupOrThrow(Registries.ENCHANTMENT).getOrThrow(key);
        stack.enchant(holder, level);
    }

    static void setCustomTag(ItemStack stack, Consumer<CompoundTag> edit) {
        CustomData.update(DataComponents.CUSTOM_DATA, stack, edit);
    }

    static CompoundTag customTag(ItemStack stack) {
        return stack.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY).copyTag();
    }

    static List<ItemEntity> items(GameTestHelper h) {
        // Only this test's structure: neighbouring tests in the batch drop their own items a few blocks away.
        BlockPos min = h.absolutePos(BlockPos.ZERO);
        BlockPos max = h.absolutePos(new BlockPos(STRUCTURE_SIZE - 1, STRUCTURE_SIZE - 1, STRUCTURE_SIZE - 1));
        return h.getLevel().getEntitiesOfClass(ItemEntity.class, new AABB(min).minmax(new AABB(max)));
    }

    static long count(GameTestHelper h, Item item) {
        return items(h).stream().filter(e -> e.getItem().is(item)).mapToLong(e -> e.getItem().getCount()).sum();
    }

    static long count(GameTestHelper h, ResourceLocation item) {
        Item resolved = BuiltInRegistries.ITEM.getOptional(item).orElse(Items.AIR);
        return resolved == Items.AIR ? 0 : count(h, resolved);
    }

    static void clearItems(GameTestHelper h) {
        items(h).forEach(ItemEntity::discard);
    }

    private TestSupport() {}
}
