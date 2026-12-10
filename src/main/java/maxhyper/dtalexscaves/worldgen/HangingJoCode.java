package maxhyper.dtalexscaves.worldgen;

import com.dtteam.dynamictrees.api.network.MapSignal;
import com.dtteam.dynamictrees.platform.Services;
import com.dtteam.dynamictrees.systems.genfeature.context.PostGenerationContext;
import com.dtteam.dynamictrees.systems.nodemapper.FindEndsNode;
import com.dtteam.dynamictrees.tree.TreeHelper;
import com.dtteam.dynamictrees.worldgen.DynamicTreeGenerationContext;
import com.dtteam.dynamictrees.worldgen.JoCode;
import maxhyper.dtalexscaves.tree.HangingThornwoodSpecies;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.LevelAccessor;
import com.dtteam.dynamictrees.tree.species.Species;
import net.minecraft.world.level.block.state.BlockState;
import java.util.ArrayDeque;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.Set;
import java.util.List;
import java.util.Optional;

/** Mirrors bare thornwood JoCodes vertically while keeping their native branch inflation. */
public final class HangingJoCode extends JoCode {
    public HangingJoCode(String code) { super(code); }

    @Override protected int getCode(int index) {
        int code = super.getCode(index);
        return code < 2 ? 1 - code : code;
    }

    public Set<BlockPos> branchPositions(BlockPos root, Direction facing) {
        setFacing(facing);
        var result = new LinkedHashSet<BlockPos>();
        var forks = new ArrayDeque<BlockPos>();
        var pos = root;
        for (int i = 0; i < instructions.length; i++) {
            int code = getCode(i);
            if (code == FORK_CODE) forks.push(pos);
            else if (code == RETURN_CODE) {
                if (forks.isEmpty()) break;
                pos = forks.pop();
            } else {
                pos = pos.relative(Direction.from3DDataValue(code));
                result.add(pos);
            }
        }
        return result;
    }

    @Override public void generate(DynamicTreeGenerationContext context) { generateTree(context); }

    public boolean generateTree(DynamicTreeGenerationContext context) {
        var network = generateNetwork(context.level(), context.species(), context.rootPos().immutable(), context.facing());
        if (network.isEmpty()) return false;
        var post = new PostGenerationContext(context, network.get().endpoints(), network.get().initialCeiling());
        context.species().postGeneration(post);
        Services.EVENT.postSpeciesPostGenerationEvent(post);
        return true;
    }

    public record GeneratedNetwork(List<BlockPos> endpoints, BlockState initialCeiling) {}

    /** Places and inflates the bare branch network; biome decorations and events run afterwards. */
    public Optional<GeneratedNetwork> generateNetwork(LevelAccessor level, Species species, BlockPos root, Direction facing) {
        if (!(species instanceof HangingThornwoodSpecies) || !HangingThornwoodSpecies.validCeiling(level, root)) return Optional.empty();
        var positions = branchPositions(root, facing);
        if (!positions.contains(root.below()) || positions.size() > 128) return Optional.empty();
        var previous = new LinkedHashMap<BlockPos, BlockState>();
        previous.put(root, level.getBlockState(root));
        int edges = 0;
        for (var pos : positions) {
            if (pos.getY() >= root.getY() || level.isOutsideBuildHeight(pos)) return Optional.empty();
            var state = level.getBlockState(pos);
            if ((!state.isAir() && !state.canBeReplaced()) || !state.getFluidState().isEmpty()) return Optional.empty();
            previous.put(pos, state);
            for (var direction : Direction.values()) {
                var next = pos.relative(direction);
                if (positions.contains(next)) { edges++; continue; }
                if (next.equals(root)) continue;
                var neighbor = level.getBlockState(next);
                if (TreeHelper.isBranch(neighbor) || TreeHelper.isRooty(neighbor)) return Optional.empty();
            }
        }
        // Decoded paths are connected; extra edges would form a loop in DT's branch network.
        if (edges / 2 != positions.size() - 1) return Optional.empty();
        if (!species.placeRootyDirtBlock(level, root, 0)) return Optional.empty();
        var branch = species.getFamily().getBranch().orElseThrow();
        for (var pos : positions) branch.setRadius(level, pos, species.getFamily().getPrimaryThickness(), null, 2);
        var treePos = root.below();
        var ends = new FindEndsNode();
        var signal = new MapSignal(species.getNodeInflator(null), ends);
        signal.destroyLoopedNodes = false;
        branch.analyse(level.getBlockState(treePos), level, treePos, Direction.UP, signal);
        if (signal.foundRoot || signal.overflow) {
            previous.forEach((pos, state) -> level.setBlock(pos, state, 2));
            return Optional.empty();
        }
        return Optional.of(new GeneratedNetwork(List.copyOf(ends.getEnds()), previous.get(root)));
    }
}
