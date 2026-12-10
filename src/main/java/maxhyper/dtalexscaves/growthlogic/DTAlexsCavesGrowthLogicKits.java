package maxhyper.dtalexscaves.growthlogic;

import com.dtteam.dynamictrees.api.registry.Registry;
import com.dtteam.dynamictrees.systems.growthlogic.GrowthLogicKit;
import maxhyper.dtalexscaves.DynamicTreesAlexsCaves;

public final class DTAlexsCavesGrowthLogicKits {
    public static final GrowthLogicKit CANOPY = new CanopyLogic(DynamicTreesAlexsCaves.location("canopy"));
    public static final GrowthLogicKit THORNWOOD = new ThornwoodLogic(DynamicTreesAlexsCaves.location("thornwood"));

    public static void register(Registry<GrowthLogicKit> registry) {
        registry.registerAll(CANOPY, THORNWOOD);
    }
}
