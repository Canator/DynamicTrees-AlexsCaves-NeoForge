package maxhyper.dtalexscaves.init;

import maxhyper.dtalexscaves.DynamicTreesAlexsCaves;
import maxhyper.dtalexscaves.model.ThornwoodBranchModelLoader;
import maxhyper.dtalexscaves.model.ThornwoodRootModelLoader;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.client.event.ModelEvent;

public final class DTAlexsCavesClient {
    public static void register(IEventBus bus) {
        bus.addListener(DTAlexsCavesClient::registerLoaders);
    }
    private static void registerLoaders(ModelEvent.RegisterGeometryLoaders event) {
        event.register(DynamicTreesAlexsCaves.location("thornwood"), new ThornwoodBranchModelLoader());
        event.register(DynamicTreesAlexsCaves.location("thornwood_root"), new ThornwoodRootModelLoader());
    }
}
