package com.otectus.alexsbutchery.compat;

import com.otectus.alexsbutchery.AlexsButchery;
import it.unimi.dsi.fastutil.objects.Object2IntMap;
import net.mcreator.butchery.configuration.ButcheryconfigConfiguration;
import net.mcreator.butchery.init.ButcheryModBlocks;
import net.mcreator.butchery.init.ButcheryModItems;
import net.mcreator.butchery.procedures.BlooddrippingProcedure;
import net.mcreator.butchery.procedures.FillbloodgrateProcedure;
import net.mcreator.butchery.procedures.PlacebloodpuddleProcedure;
import net.mcreator.butchery.procedures.SmallblooddrippingProcedure;
import net.mcreator.butchery.procedures.SmallfillbloodgrateProcedure;
import net.mcreator.butchery.procedures.TaxidermytableOnTickUpdateProcedure;
import net.minecraft.advancements.AdvancementHolder;
import net.minecraft.advancements.AdvancementProgress;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.PlayerAdvancements;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.tags.ItemTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.ItemEnchantments;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.neoforged.fml.ModList;
import net.neoforged.neoforge.common.ModConfigSpec;
import org.apache.maven.artifact.versioning.ArtifactVersion;
import org.apache.maven.artifact.versioning.DefaultArtifactVersion;
import org.jetbrains.annotations.Nullable;

/**
 * Every Butchery member this mod touches, in one place: its config, its tool tags, its blocks and items, and the
 * public static procedure entry points that implement the shared behaviours (grate filling, blood drips, puddles).
 */
public final class ButcheryHooks {
    public static final TagKey<Item> FORGE_CLEAVER = ItemTags.create(ResourceLocation.fromNamespaceAndPath("forge", "cleaver"));
    public static final TagKey<Item> C_CLEAVER = ItemTags.create(ResourceLocation.fromNamespaceAndPath("c", "cleaver"));
    /** Butchery's own cleavers (5.3+), which its kill rule reads; unlike the two above it holds no knives. */
    public static final TagKey<Item> BUTCHERY_CLEAVER = ItemTags.create(ResourceLocation.fromNamespaceAndPath("butchery", "cleaver"));
    /** Farmer's Delight's knives. Butchery includes {@code farmersdelight:tools/knives} in {@code forge:cleaver} and {@code c:cleaver}. */
    public static final TagKey<Item> FARMERS_DELIGHT_KNIVES = ItemTags.create(ResourceLocation.fromNamespaceAndPath("farmersdelight", "tools/knives"));
    public static final TagKey<Item> C_TOOLS_KNIFE = ItemTags.create(ResourceLocation.fromNamespaceAndPath("c", "tools/knife"));
    public static final TagKey<Item> FORGE_SKINNING_KNIVES = ItemTags.create(ResourceLocation.fromNamespaceAndPath("forge", "skinning_knives"));
    public static final TagKey<Item> C_SKINNING_KNIVES = ItemTags.create(ResourceLocation.fromNamespaceAndPath("c", "skinning_knives"));
    public static final TagKey<Item> FORGE_HAMMER = ItemTags.create(ResourceLocation.fromNamespaceAndPath("forge", "hammer"));
    public static final TagKey<Item> C_HAMMER = ItemTags.create(ResourceLocation.fromNamespaceAndPath("c", "hammer"));
    public static final TagKey<Item> BOSS_TOOL = ItemTags.create(ResourceLocation.fromNamespaceAndPath("butchery", "boss_tool"));

    public static final TagKey<Item> FORGE_ACID_BOTTLE = ItemTags.create(ResourceLocation.fromNamespaceAndPath("forge", "acid_bottle"));
    public static final TagKey<Item> C_ACID_BOTTLE = ItemTags.create(ResourceLocation.fromNamespaceAndPath("c", "acid_bottle"));

    public static final ResourceKey<Enchantment> BUTCHERS_TOUCH =
            ResourceKey.create(Registries.ENCHANTMENT, ResourceLocation.fromNamespaceAndPath("butchery", "butcherstouch"));
    public static final ResourceKey<Enchantment> HUNTER =
            ResourceKey.create(Registries.ENCHANTMENT, ResourceLocation.fromNamespaceAndPath("butchery", "hunter"));

    public static final ResourceLocation ROPE_SOUND = ResourceLocation.fromNamespaceAndPath("butchery", "rope");
    public static final ResourceLocation ACID_SOUND = ResourceLocation.fromNamespaceAndPath("butchery", "acid");

    // --- config -------------------------------------------------------------------------------------------------

    public static boolean cleaverOnlyKills() { return ButcheryconfigConfiguration.SPECIFIC_TOOLS.get(); }
    public static boolean instantBleed() { return ButcheryconfigConfiguration.INSTANT_BLEED.get(); }
    public static boolean organs() { return ButcheryconfigConfiguration.ORGANS.get(); }
    public static boolean lootingEnabled() { return ButcheryconfigConfiguration.LOOTING_ENCHANT.get(); }

    public static boolean farmersDelightKnivesButcher() { return FarmersDelightKnives.allowed(); }

    public static void resolveOptionalConfig() { FarmersDelightKnives.allowed(); }

    public static boolean taxidermyBridged() {
        for (java.lang.reflect.Method method : TaxidermytableOnTickUpdateProcedure.class.getDeclaredMethods()) {
            if (method.getName().endsWith("keepHeadAppearance")) return true;
        }
        return false;
    }

    public static void verifyTaxidermyBridge() {
        if (!taxidermyBridged()) AlexsButchery.LOGGER.error("This Butchery's taxidermy table has no result write Alex's Butchery recognises; "
                + "head mounts made there will show the default look instead of the mounted head's");
    }

    public static double skinDryingTime() {
        return SkinDrying.ticks();
    }

    private static final class SkinDrying {
        @Nullable private static final ModConfigSpec.ConfigValue<?> OPTION;

        static {
            Object value = null;
            try {
                value = ButcheryconfigConfiguration.class.getField("SKIN_DRYING_TIME").get(null);
            } catch (ReflectiveOperationException | RuntimeException | LinkageError ignored) {
            }
            OPTION = value instanceof ModConfigSpec.ConfigValue<?> option ? option : null;
        }

        static double ticks() {
            if (OPTION == null) return -1;
            try {
                return OPTION.get() instanceof Number n ? n.doubleValue() : -1;
            } catch (IllegalStateException e) {
                return -1;
            }
        }
    }

    // --- tools --------------------------------------------------------------------------------------------------

    public static boolean isCleaver(ItemStack stack) {
        return !stack.isEmpty() && (stack.is(FORGE_CLEAVER) || stack.is(C_CLEAVER));
    }

    public static boolean isSkinningKnife(ItemStack stack) {
        return !stack.isEmpty() && (stack.is(FORGE_SKINNING_KNIVES) || stack.is(C_SKINNING_KNIVES));
    }

    public static boolean isHammer(ItemStack stack) {
        return !stack.isEmpty() && (stack.is(FORGE_HAMMER) || stack.is(C_HAMMER));
    }

    public static boolean isAcidBottle(ItemStack stack) {
        return !stack.isEmpty() && (stack.is(FORGE_ACID_BOTTLE) || stack.is(C_ACID_BOTTLE));
    }

    /**
     * In Butchery 5.3.1 for 1.21.1, {@code butchery:butcherstouch} is a data-driven enchantment stored in the stack's
     * {@link DataComponents#ENCHANTMENTS} component.
     */
    public static boolean hasButchersTouch(ItemStack stack) {
        if (stack.isEmpty()) return false;
        ItemEnchantments enchantments = stack.getOrDefault(DataComponents.ENCHANTMENTS, ItemEnchantments.EMPTY);
        for (Object2IntMap.Entry<Holder<Enchantment>> entry : enchantments.entrySet()) {
            if (entry.getIntValue() > 0 && (entry.getKey().is(BUTCHERS_TOUCH) || entry.getKey().is(HUNTER))) return true;
        }
        return false;
    }

    public static boolean allowsCarcassKill(ItemStack weapon) {
        if (!cleaverOnlyKills() || hasButchersTouch(weapon) || weapon.is(BUTCHERY_CLEAVER)) return true;
        if (weapon.is(FARMERS_DELIGHT_KNIVES) || weapon.is(C_TOOLS_KNIFE)) return farmersDelightKnivesButcher();
        return isCleaver(weapon);
    }

    // --- blocks and items ---------------------------------------------------------------------------------------

    public static Block hook() { return ButcheryModBlocks.HOOK.get(); }
    public static Block rope() { return ButcheryModBlocks.ROPE.get(); }
    public static Block bloodGrate() { return ButcheryModBlocks.BLOOD_GRATE.get(); }
    public static Block skinRack() { return ButcheryModBlocks.SKIN_RACK.get(); }
    public static Item meatScraps() { return ButcheryModItems.MEAT_SCRAPS.get(); }

    public static final TagKey<Item> FORGE_SALT = ItemTags.create(ResourceLocation.fromNamespaceAndPath("forge", "salt"));
    public static final TagKey<Item> C_SALT = ItemTags.create(ResourceLocation.fromNamespaceAndPath("c", "salt"));

    public static boolean isSalt(ItemStack stack) {
        return !stack.isEmpty() && (stack.is(ButcheryModItems.SALT.get()) || stack.is(FORGE_SALT) || stack.is(C_SALT));
    }

    /** Butchery's sponge, wetted in a cauldron; its {@code spongeWetness} in {@code minecraft:custom_data} counts the uses left. */
    public static boolean isWetSponge(ItemStack stack) {
        if (stack.isEmpty() || !stack.is(ButcheryModItems.SPONGE.get())) return false;
        CustomData data = stack.get(DataComponents.CUSTOM_DATA);
        return data != null && data.copyTag().getDouble("spongeWetness") >= 1.0;
    }

    public static void wringSponge(ItemStack stack) {
        CustomData.update(DataComponents.CUSTOM_DATA, stack,
                tag -> tag.putDouble("spongeWetness", tag.getDouble("spongeWetness") - 1.0));
    }

    public static Block emptyMount(String butcheryMount) {
        ResourceLocation id = ResourceLocation.fromNamespaceAndPath("butchery", butcheryMount);
        if (!BuiltInRegistries.BLOCK.containsKey(id)) return ButcheryModBlocks.EMPTY_HEAD_MOUNT.get();
        Block block = BuiltInRegistries.BLOCK.get(id);
        return block == Blocks.AIR ? ButcheryModBlocks.EMPTY_HEAD_MOUNT.get() : block;
    }

    @Nullable
    public static SoundEvent ropeSound() {
        return BuiltInRegistries.SOUND_EVENT.get(ROPE_SOUND);
    }

    @Nullable
    public static SoundEvent acidSound() {
        return BuiltInRegistries.SOUND_EVENT.get(ACID_SOUND);
    }

    // --- advancements -------------------------------------------------------------------------------------------

    public static void grantAdvancement(ServerPlayer player, String id) {
        AdvancementHolder advancement = player.server.getAdvancements()
                .get(ResourceLocation.fromNamespaceAndPath("butchery", id));
        if (advancement == null) return;
        PlayerAdvancements progress = player.getAdvancements();
        AdvancementHolder parent = advancement.value().parent().map(player.server.getAdvancements()::get).orElse(null);
        if (parent != null && !progress.getOrStartProgress(parent).isDone()) return;
        AdvancementProgress state = progress.getOrStartProgress(advancement);
        if (state.isDone()) return;
        for (String criterion : state.getRemainingCriteria()) progress.award(advancement, criterion);
    }

    public static ResourceLocation organsTable(int cut) {
        return ResourceLocation.fromNamespaceAndPath("butchery", "blocks/organs_drop_" + cut);
    }

    // --- shared procedures --------------------------------------------------------------------------------------

    public static void fillGrate(LevelAccessor level, BlockPos pos, boolean small) {
        if (small) SmallfillbloodgrateProcedure.execute(level, pos.getX(), pos.getY(), pos.getZ());
        else FillbloodgrateProcedure.execute(level, pos.getX(), pos.getY(), pos.getZ());
    }

    public static void drip(LevelAccessor level, BlockPos pos, boolean small) {
        if (small) SmallblooddrippingProcedure.execute(level, pos.getX(), pos.getY(), pos.getZ());
        else BlooddrippingProcedure.execute(level, pos.getX(), pos.getY(), pos.getZ());
    }

    public static void puddle(LevelAccessor level, BlockPos pos) {
        PlacebloodpuddleProcedure.execute(level, pos.getX(), pos.getY(), pos.getZ());
    }

    public static TagKey<Item> itemTag(String id) {
        return TagKey.create(Registries.ITEM, ResourceLocation.parse(id));
    }

    private static final class FarmersDelightKnives {
        private static final String FIELD = "FD_CARCASS_DROP";
        @Nullable private static final ModConfigSpec.ConfigValue<?> OPTION;
        private static final boolean WITHOUT_OPTION;
        private static boolean reported;

        static {
            ArtifactVersion version = ModList.get().getModContainerById("butchery").map(c -> c.getModInfo().getVersion()).orElse(null);
            boolean expected = version == null || version.compareTo(new DefaultArtifactVersion("5.3")) >= 0;
            Object value = null;
            Throwable failure = null;
            try {
                value = ButcheryconfigConfiguration.class.getField(FIELD).get(null);
            } catch (NoSuchFieldException e) {
                if (expected) failure = e;
            } catch (ReflectiveOperationException | RuntimeException | LinkageError e) {
                failure = e;
            }
            if (value instanceof ModConfigSpec.ConfigValue<?> option) {
                OPTION = option;
                WITHOUT_OPTION = false;
                AlexsButchery.LOGGER.info("Farmer's Delight knives follow Butchery {}'s \"Farmers Delight Knives Drop Carcasses\" option", version);
            } else if (failure == null && value == null) {
                OPTION = null;
                WITHOUT_OPTION = true;
                AlexsButchery.LOGGER.info("Butchery {} has no Farmer's Delight knife option; its knives butcher as cleavers", version);
            } else {
                OPTION = null;
                WITHOUT_OPTION = false;
                reported = true;
                AlexsButchery.LOGGER.error("Butchery {} should provide ButcheryconfigConfiguration.{} but it could not be read ({}). "
                        + "Farmer's Delight knives will not drop Alex's Mobs carcasses until Alex's Butchery supports this Butchery version.",
                        version, FIELD, failure != null ? failure : "not a config value: " + value);
            }
        }

        static boolean allowed() {
            if (OPTION == null) return WITHOUT_OPTION;
            Object value;
            try {
                value = OPTION.get();
            } catch (IllegalStateException e) {
                value = e;
            }
            if (value instanceof Boolean allowed) return allowed;
            if (!reported) {
                reported = true;
                AlexsButchery.LOGGER.error("Butchery's {} option is unreadable ({}); refusing Farmer's Delight knife carcasses", FIELD, value);
            }
            return false;
        }
    }

    private ButcheryHooks() {}
}
