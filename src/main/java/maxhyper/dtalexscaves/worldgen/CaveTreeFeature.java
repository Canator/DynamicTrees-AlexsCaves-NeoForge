package maxhyper.dtalexscaves.worldgen;

import com.dtteam.dynamictrees.api.worldgen.LevelContext;
import com.dtteam.dynamictrees.tree.TreeHelper;
import com.dtteam.dynamictrees.tree.species.Species;
import com.dtteam.dynamictrees.worldgen.DynamicTreeGenerationContext;
import com.github.alexmodguy.alexscaves.server.block.ACBlockRegistry;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;

/** Keeps Alex's Caves' underground placement and density; DT supplies tree growth and shape. */
public final class CaveTreeFeature extends Feature<NoneFeatureConfiguration> {
    private final ResourceLocation species;
    private final int radius;

    public CaveTreeFeature(ResourceLocation species, int radius) {
        super(NoneFeatureConfiguration.CODEC);
        this.species = species;
        this.radius = radius;
    }
    public static boolean validSoil(ResourceLocation species, LevelAccessor level, BlockPos pos) {
        var state = level.getBlockState(pos);
        return !TreeHelper.isRooty(state) && (state.is(BlockTags.DIRT)
                || (species.getPath().endsWith("thornwood") && (state.is(BlockTags.SAND) || state.is(ACBlockRegistry.GUANOSTONE.get())
                    || state.is(ACBlockRegistry.COPROLITH.get()) || state.is(Blocks.PACKED_MUD))));
    }
    public static boolean validWorldgenSoil(ResourceLocation species, LevelAccessor level, BlockPos pos) {
        var state = level.getBlockState(pos);
        return validSoil(species, level, pos) || (species.getPath().endsWith("thornwood")
                && (state.is(ACBlockRegistry.GUANOSTONE.get()) || state.is(ACBlockRegistry.COPROLITH.get())
                    || state.is(Blocks.PACKED_MUD)));
    }
    /** Cave environment scans can return the solid floor rather than the air above it. */
    public static BlockPos placementPosition(ResourceLocation species, LevelAccessor level, BlockPos origin) {
        var state = level.getBlockState(origin);
        return !state.canBeReplaced() && !state.isAir() && validWorldgenSoil(species, level, origin)
                ? origin.above() : origin;
    }
    @Override public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context) {
        var level = context.level(); var at = placementPosition(species, level, context.origin()); var soil = at.below();
        var tree = Species.REGISTRY.get(species);
        if (!tree.isValid() || !validWorldgenSoil(species, level, soil)) return false;
        if (!level.getBlockState(at).canBeReplaced() && !level.getBlockState(at).isAir()) return false;
        return tree.generate(new DynamicTreeGenerationContext(LevelContext.create(level), tree, at,
                soil.mutable(), level.getBiome(at), Direction.from2DDataValue(context.random().nextInt(4)), radius, true));
    }
}
