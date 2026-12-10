package maxhyper.dtalexscaves.init;

import com.dtteam.dynamictrees.block.fruit.Fruit;
import com.dtteam.dynamictrees.block.leaves.LeavesProperties;
import com.dtteam.dynamictrees.block.soil.SoilProperties;
import maxhyper.dtalexscaves.block.HangingSoilProperties;
import maxhyper.dtalexscaves.tree.HangingThornwoodSpecies;
import com.dtteam.dynamictrees.data.GatherDataHelper;
import com.dtteam.dynamictrees.event.RegistryEvent;
import com.dtteam.dynamictrees.event.TypeRegistryEvent;
import com.dtteam.dynamictrees.systems.genfeature.GenFeature;
import com.dtteam.dynamictrees.systems.growthlogic.GrowthLogicKit;
import com.dtteam.dynamictrees.tree.family.Family;
import com.dtteam.dynamictrees.tree.species.Species;
import maxhyper.dtalexscaves.DynamicTreesAlexsCaves;
import maxhyper.dtalexscaves.fruit.TreeStarFruit;
import maxhyper.dtalexscaves.genfeature.DTAlexsCavesGenFeatures;
import maxhyper.dtalexscaves.growthlogic.DTAlexsCavesGrowthLogicKits;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.data.event.GatherDataEvent;

public final class DTAlexsCavesRegistries {
    public static void register(IEventBus bus) {
        bus.addListener(DTAlexsCavesRegistries::growthLogic);
        bus.addListener(DTAlexsCavesRegistries::genFeatures);
        bus.addListener(DTAlexsCavesRegistries::fruitTypes);
        bus.addListener(DTAlexsCavesRegistries::speciesTypes);
        bus.addListener(DTAlexsCavesRegistries::soilTypes);
        bus.addListener(DTAlexsCavesRegistries::gatherData);
    }
    private static void growthLogic(RegistryEvent<GrowthLogicKit> event) {
        if (event.isEntryOfType(GrowthLogicKit.class)) DTAlexsCavesGrowthLogicKits.register(event.getRegistry());
    }
    private static void genFeatures(RegistryEvent<GenFeature> event) {
        if (event.isEntryOfType(GenFeature.class)) DTAlexsCavesGenFeatures.register(event.getRegistry());
    }
    private static void fruitTypes(TypeRegistryEvent<Fruit> event) {
        if (event.isEntryOfType(Fruit.class)) event.registerType(DynamicTreesAlexsCaves.location("tree_star"), TreeStarFruit.TYPE);
    }
    private static void speciesTypes(TypeRegistryEvent<Species> event) {
        if (event.isEntryOfType(Species.class)) event.registerType(DynamicTreesAlexsCaves.location("hanging_thornwood"), HangingThornwoodSpecies.TYPE);
    }
    private static void soilTypes(TypeRegistryEvent<SoilProperties> event) {
        if (event.isEntryOfType(SoilProperties.class)) event.registerType(DynamicTreesAlexsCaves.location("hanging"), HangingSoilProperties.TYPE);
    }
    private static void gatherData(GatherDataEvent event) {
        GatherDataHelper.gatherAllData(DynamicTreesAlexsCaves.MOD_ID, event,
                Family.REGISTRY, Species.REGISTRY, LeavesProperties.REGISTRY, Fruit.REGISTRY, SoilProperties.REGISTRY);
    }
}
