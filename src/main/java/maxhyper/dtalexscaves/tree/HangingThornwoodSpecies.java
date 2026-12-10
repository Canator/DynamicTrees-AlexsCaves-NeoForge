package maxhyper.dtalexscaves.tree;

import com.dtteam.dynamictrees.api.registry.TypedRegistry;
import com.dtteam.dynamictrees.block.leaves.LeavesProperties;
import com.dtteam.dynamictrees.block.soil.SoilProperties;
import com.dtteam.dynamictrees.tree.TreeHelper;
import com.dtteam.dynamictrees.tree.family.Family;
import com.dtteam.dynamictrees.tree.species.Species;
import com.dtteam.dynamictrees.worldgen.DynamicTreeGenerationContext;
import com.dtteam.dynamictrees.worldgen.JoCode;
import com.dtteam.dynamictrees.worldgen.JoCodeRegistry;
import com.dtteam.dynamictrees.api.network.MapSignal;
import com.dtteam.dynamictrees.api.treedata.TreePart;
import com.dtteam.dynamictrees.config.DTConfigs;
import com.dtteam.dynamictrees.systems.nodemapper.DiseaseNode;
import maxhyper.dtalexscaves.DynamicTreesAlexsCaves;
import maxhyper.dtalexscaves.worldgen.HangingJoCode;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.Level;
import net.minecraft.util.RandomSource;

public final class HangingThornwoodSpecies extends Species {
    public static final TypedRegistry.EntryType<Species> TYPE = Species.createDefaultType(HangingThornwoodSpecies::new);

    public HangingThornwoodSpecies(ResourceLocation name, Family family, LeavesProperties leaves) {
        super(name, family, leaves);
    }

    public static boolean validCeiling(LevelAccessor level, BlockPos pos) {
        var state = level.getBlockState(pos);
        return !TreeHelper.isRooty(state) && !TreeHelper.isBranch(state) && !state.hasBlockEntity()
                && state.getFluidState().isEmpty() && state.isFaceSturdy(level, pos, Direction.DOWN);
    }

    @Override public boolean doesRequireTileEntity(LevelAccessor level, BlockPos pos) { return false; }

    @Override public boolean placeRootyDirtBlock(LevelAccessor level, BlockPos pos, int fertility) {
        if (!validCeiling(level, pos)) return false;
        var soil = SoilProperties.REGISTRY.get(DynamicTreesAlexsCaves.location("hanging_thornwood"));
        return soil.getBlock().map(block -> level.setBlock(pos,
                soil.getSoilState(level.getBlockState(pos), fertility, false), 3)).orElse(false);
    }

    @Override public JoCode getJoCode(String code) { return new HangingJoCode(code); }

    @Override public boolean handleDisease(Level level, TreePart base, BlockPos treePos, RandomSource random, int fertility) {
        if (fertility == 0 && random.nextFloat() < DTConfigs.SERVER.diseaseChance.get()) {
            base.analyse(level.getBlockState(treePos), level, treePos, Direction.UP, new MapSignal(new DiseaseNode(this)));
            return true;
        }
        return false;
    }

    @Override public boolean generate(DynamicTreeGenerationContext context) {
        var code = JoCodeRegistry.getRandomCode(getRegistryName(), context.radius(), context.random());
        // A fresh object keeps rotations local to this generation task.
        return code != null && new HangingJoCode(code.toString()).generateTree(context);
    }

    /** A seed starts as a living twig with fertility, instead of an upside-down vanilla sapling. */
    public boolean plantAtCeiling(LevelAccessor level, BlockPos root) {
        if (!validCeiling(level, root) || !level.isEmptyBlock(root.below())) return false;
        for (var dir : Direction.values()) {
            if (dir == Direction.UP) continue;
            var state = level.getBlockState(root.below().relative(dir));
            if (TreeHelper.isBranch(state) || TreeHelper.isRooty(state)) return false;
        }
        var branch = getFamily().getBranch().orElseThrow();
        var previous = level.getBlockState(root);
        if (!placeRootyDirtBlock(level, root, 15)) return false;
        branch.setRadius(level, root.below(), getFamily().getPrimaryThickness(), Direction.UP, 3);
        if (TreeHelper.getBranch(level.getBlockState(root.below())) == branch) return true;
        level.setBlock(root, previous, 3);
        return false;
    }
}
