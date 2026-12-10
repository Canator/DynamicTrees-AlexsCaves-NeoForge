package maxhyper.dtalexscaves.block;

import com.dtteam.dynamictrees.block.branch.BranchBlock;
import com.dtteam.dynamictrees.block.soil.SoilBlock;
import com.dtteam.dynamictrees.block.soil.SoilProperties;
import com.dtteam.dynamictrees.tree.species.Species;
import maxhyper.dtalexscaves.DynamicTreesAlexsCaves;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;

public final class HangingSoilBlock extends SoilBlock {
    public HangingSoilBlock(SoilProperties soil, BlockBehaviour.Properties properties) { super(soil, properties); }

    @Override public Direction getTrunkDirection(BlockGetter level, BlockPos pos) { return Direction.DOWN; }

    @Override public int branchSupport(BlockState state, BlockGetter level, BranchBlock branch,
                                       BlockPos pos, Direction dir, int radius) {
        return dir == Direction.UP ? BranchBlock.setSupport(1, 1) : 0;
    }

    @Override public Species getSpecies(BlockState state, LevelAccessor level, BlockPos pos) {
        var species = Species.REGISTRY.get(DynamicTreesAlexsCaves.location("hanging_thornwood"));
        return getFamily(state, level, pos) == species.getFamily() ? species : Species.NULL_SPECIES;
    }
}
