package maxhyper.dtalexscaves.worldgen;

import com.dtteam.dynamictrees.api.worldgen.LevelContext;
import com.dtteam.dynamictrees.tree.species.Species;
import com.dtteam.dynamictrees.worldgen.DynamicTreeGenerationContext;
import maxhyper.dtalexscaves.DynamicTreesAlexsCaves;
import maxhyper.dtalexscaves.tree.HangingThornwoodSpecies;
import net.minecraft.core.Direction;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;

/** Retains Alex's Caves' ceiling search and placed-feature frequency. */
public final class HangingThornwoodFeature extends Feature<NoneFeatureConfiguration> {
    public HangingThornwoodFeature() { super(NoneFeatureConfiguration.CODEC); }

    @Override public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context) {
        var level = context.level();
        var root = context.origin().mutable();
        if (!level.isEmptyBlock(root)) return false;
        while (root.getY() < level.getMaxBuildHeight() && !HangingThornwoodSpecies.validCeiling(level, root)) {
            // Do not tunnel through obstacles to reach a higher ceiling.
            if (!level.isEmptyBlock(root)) return false;
            root.move(Direction.UP);
        }
        if (level.isOutsideBuildHeight(root)) return false;
        var species = Species.REGISTRY.get(DynamicTreesAlexsCaves.location("hanging_thornwood"));
        return species.isValid() && species.generate(new DynamicTreeGenerationContext(LevelContext.create(level),
                species, root.below(), root, level.getBiome(root.below()),
                Direction.from2DDataValue(context.random().nextInt(4)), 5, true));
    }
}
