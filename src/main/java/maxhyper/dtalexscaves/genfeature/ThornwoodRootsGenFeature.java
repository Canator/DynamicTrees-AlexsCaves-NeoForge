package maxhyper.dtalexscaves.genfeature;

import com.dtteam.dynamictrees.systems.genfeature.RootsGenFeature;
import maxhyper.dtalexscaves.DynamicTreesAlexsCaves;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.state.BlockState;

/** Existing roots are part of the next growth pass, rather than obstacles to it. */
public final class ThornwoodRootsGenFeature extends RootsGenFeature {
    public ThornwoodRootsGenFeature(ResourceLocation name) { super(name); }
    @Override protected boolean isReplaceableWithRoots(LevelAccessor level, BlockState state, BlockPos pos) {
        return state.is(BuiltInRegistries.BLOCK.get(DynamicTreesAlexsCaves.location("thornwood_root")))
                || super.isReplaceableWithRoots(level, state, pos);
    }
}
