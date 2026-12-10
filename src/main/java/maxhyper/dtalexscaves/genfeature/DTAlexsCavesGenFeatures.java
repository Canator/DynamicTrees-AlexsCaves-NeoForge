package maxhyper.dtalexscaves.genfeature;

import com.dtteam.dynamictrees.api.registry.Registry;
import com.dtteam.dynamictrees.systems.genfeature.GenFeature;
import maxhyper.dtalexscaves.DynamicTreesAlexsCaves;

public final class DTAlexsCavesGenFeatures {
    public static final GenFeature TREE_STAR = new TreeStarGenFeature(DynamicTreesAlexsCaves.location("tree_star"));

    public static void register(Registry<GenFeature> registry) {
        registry.register(TREE_STAR);
        registry.register(new ThornwoodRootsGenFeature(DynamicTreesAlexsCaves.location("thornwood_roots")));
    }
}
