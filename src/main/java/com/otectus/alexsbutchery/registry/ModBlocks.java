package com.otectus.alexsbutchery.registry;

import com.otectus.alexsbutchery.AlexsButchery;
import com.otectus.alexsbutchery.block.CarcassBlock;
import com.otectus.alexsbutchery.block.DrainedCarcassBlock;
import com.otectus.alexsbutchery.block.HeadBlock;
import com.otectus.alexsbutchery.block.HeadMountBlock;
import com.otectus.alexsbutchery.block.RugBlock;
import com.otectus.alexsbutchery.block.SkeletonBlock;
import com.otectus.alexsbutchery.block.SkinRackBlock;
import com.otectus.alexsbutchery.block.StagedCarcassBlock;
import com.otectus.alexsbutchery.def.MobDef;
import com.otectus.alexsbutchery.def.MobDefs;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.block.Block;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import org.jetbrains.annotations.Nullable;

import java.util.Collection;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Stream;

/**
 * One set of blocks per mob in the table: fresh carcass, drained carcass (bleeding mobs), head and head mount, the
 * skeleton acid leaves (mobs with bones) and a pelt rug (the few mobs whose pelt makes one).
 */
public final class ModBlocks {
    public static final DeferredRegister<Block> BLOCKS = DeferredRegister.create(Registries.BLOCK, AlexsButchery.MOD_ID);

    public record Entries(MobDef def, DeferredHolder<Block, CarcassBlock> carcass,
                          @Nullable DeferredHolder<Block, DrainedCarcassBlock> drained,
                          @Nullable DeferredHolder<Block, HeadBlock> head,
                          @Nullable DeferredHolder<Block, HeadMountBlock> mount,
                          @Nullable DeferredHolder<Block, SkeletonBlock> skeleton,
                          @Nullable DeferredHolder<Block, RugBlock> rug) {

        /** Every block of this mob that exists, for tags, loot and the shared block entity type. */
        public Stream<DeferredHolder<Block, ? extends Block>> all() {
            return Stream.<DeferredHolder<Block, ? extends Block>>of(carcass, drained, head, mount, skeleton, rug).filter(Objects::nonNull);
        }
    }

    private static final Map<MobDef, Entries> BY_DEF = new LinkedHashMap<>();

    /** Butchery's skin rack while one of our skins cures on it; never an item, it swaps back to Butchery's rack. */
    public static final DeferredHolder<Block, SkinRackBlock> SKIN_RACK = BLOCKS.register("skin_rack", SkinRackBlock::new);

    static {
        for (MobDef def : MobDefs.all()) {
            DeferredHolder<Block, CarcassBlock> carcass = BLOCKS.register(def.carcassId().getPath(),
                    () -> def.bleeds() ? new CarcassBlock(def) : new StagedCarcassBlock(def));
            DeferredHolder<Block, DrainedCarcassBlock> drained = def.bleeds()
                    ? BLOCKS.register(def.drainedId().getPath(), () -> new DrainedCarcassBlock(def)) : null;
            DeferredHolder<Block, HeadBlock> head = def.hasHead() ? BLOCKS.register(def.headId().getPath(), () -> new HeadBlock(def)) : null;
            DeferredHolder<Block, HeadMountBlock> mount = def.hasHead() ? BLOCKS.register(def.mountId().getPath(), () -> new HeadMountBlock(def)) : null;
            DeferredHolder<Block, SkeletonBlock> skeleton = def.hasSkeleton()
                    ? BLOCKS.register(def.skeletonId().getPath(), () -> new SkeletonBlock(def)) : null;
            DeferredHolder<Block, RugBlock> rug = def.hasRug() ? BLOCKS.register(def.rugId().getPath(), () -> new RugBlock(def)) : null;
            BY_DEF.put(def, new Entries(def, carcass, drained, head, mount, skeleton, rug));
        }
    }

    public static Entries of(MobDef def) {
        return BY_DEF.get(def);
    }

    public static Collection<Entries> all() {
        return Collections.unmodifiableCollection(BY_DEF.values());
    }

    /** Every mob block, resolved; only valid after block registration. */
    public static Block[] allBlocks() {
        return BY_DEF.values().stream().flatMap(Entries::all).map(DeferredHolder::get).toArray(Block[]::new);
    }

    private ModBlocks() {}
}
