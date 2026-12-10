package maxhyper.dtalexscaves;

import com.dtteam.dynamictrees.registry.NeoForgeRegistryHandler;
import maxhyper.dtalexscaves.init.DTAlexsCavesClient;
import maxhyper.dtalexscaves.init.DTAlexsCavesRegistries;
import maxhyper.dtalexscaves.init.DTAlexsCavesWorldGen;
import maxhyper.dtalexscaves.compat.LegacyNames;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.loading.FMLEnvironment;

@Mod(DynamicTreesAlexsCaves.MOD_ID)
public final class DynamicTreesAlexsCaves {
    public static final String MOD_ID = "dtalexscaves";

    public DynamicTreesAlexsCaves(IEventBus bus) {
        NeoForgeRegistryHandler.setup(MOD_ID, bus);
        DTAlexsCavesRegistries.register(bus);
        DTAlexsCavesWorldGen.register(bus);
        LegacyNames.register(bus);
        if (FMLEnvironment.dist == Dist.CLIENT) DTAlexsCavesClient.register(bus);
    }

    public static ResourceLocation location(String path) {
        return ResourceLocation.fromNamespaceAndPath(MOD_ID, path);
    }
}
