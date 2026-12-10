package maxhyper.dtalexscaves.init;

import com.dtteam.dynamictrees.event.TransitionSaplingToTreeEvent;
import maxhyper.dtalexscaves.DynamicTreesAlexsCaves;
import maxhyper.dtalexscaves.worldgen.CaveTreeFeature;
import maxhyper.dtalexscaves.worldgen.HangingThornwoodFeature;
import maxhyper.dtalexscaves.tree.HangingThornwoodSpecies;
import com.dtteam.dynamictrees.tree.species.Species;
import net.minecraft.core.Direction;
import net.minecraft.world.InteractionResult;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class DTAlexsCavesWorldGen {
    private static final DeferredRegister<Feature<?>> FEATURES = DeferredRegister.create(Registries.FEATURE, DynamicTreesAlexsCaves.MOD_ID);
    static {
        FEATURES.register("ancient_tree", () -> new CaveTreeFeature(DynamicTreesAlexsCaves.location("worldgen/ancient"), 8));
        FEATURES.register("giant_ancient_tree", () -> new CaveTreeFeature(DynamicTreesAlexsCaves.location("worldgen/mega_ancient"), 8));
        FEATURES.register("pewen_tree", () -> new CaveTreeFeature(DynamicTreesAlexsCaves.location("worldgen/pewen"), 5));
        FEATURES.register("thornwood_tree", () -> new CaveTreeFeature(DynamicTreesAlexsCaves.location("worldgen/thornwood"), 5));
        FEATURES.register("thornwood_tree_with_branches", () -> new CaveTreeFeature(DynamicTreesAlexsCaves.location("worldgen/thornwood"), 5));
        FEATURES.register("thornwood_roots", HangingThornwoodFeature::new);
    }
    public static void register(IEventBus bus) {
        FEATURES.register(bus);
        NeoForge.EVENT_BUS.addListener(DTAlexsCavesWorldGen::transition);
        NeoForge.EVENT_BUS.addListener(EventPriority.HIGH, DTAlexsCavesWorldGen::plant);
    }
    private static boolean ours(ResourceLocation id) { return id.getNamespace().equals(DynamicTreesAlexsCaves.MOD_ID); }
    private static void transition(TransitionSaplingToTreeEvent event) {
        if (ours(event.getSpecies().getRegistryName()) && !CaveTreeFeature.validSoil(event.getSpecies().getRegistryName(), event.getLevel(), event.getPos().below())) event.setCanceled(true);
    }
    private static void plant(PlayerInteractEvent.RightClickBlock event) {
        var id = BuiltInRegistries.ITEM.getKey(event.getItemStack().getItem());
        if (!ours(id) || !id.getPath().endsWith("_seed")) return;
        var clicked = event.getPos(); var level = event.getLevel();
        if (id.getPath().equals("thornwood_seed") && event.getFace() == Direction.DOWN) {
            var species = (HangingThornwoodSpecies) Species.REGISTRY.get(DynamicTreesAlexsCaves.location("hanging_thornwood"));
            event.setCanceled(true);
            event.setCancellationResult(InteractionResult.FAIL);
            if (!event.getEntity().mayUseItemAt(clicked.below(), Direction.DOWN, event.getItemStack())
                    || !HangingThornwoodSpecies.validCeiling(level, clicked) || !level.isEmptyBlock(clicked.below())) return;
            if (level.isClientSide() || species.plantAtCeiling(level, clicked)) {
                if (!level.isClientSide() && !event.getEntity().getAbilities().instabuild) event.getItemStack().shrink(1);
                event.setCancellationResult(InteractionResult.sidedSuccess(level.isClientSide()));
            }
            return;
        }
        var at = level.getBlockState(clicked).canBeReplaced() ? clicked : clicked.relative(event.getFace());
        // The item suffix does not affect the thornwood soil rule.
        var species = DynamicTreesAlexsCaves.location(id.getPath().replaceFirst("_seed$", ""));
        if (!CaveTreeFeature.validSoil(species, level, at.below())) event.setCanceled(true);
    }
}
