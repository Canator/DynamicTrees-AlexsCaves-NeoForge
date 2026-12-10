package maxhyper.dtalexscaves.growthlogic;

import com.dtteam.dynamictrees.api.configuration.ConfigurationProperty;
import com.dtteam.dynamictrees.systems.growthlogic.GrowthLogicKit;
import com.dtteam.dynamictrees.systems.growthlogic.GrowthLogicKitConfiguration;
import com.dtteam.dynamictrees.systems.growthlogic.context.DirectionManipulationContext;
import com.dtteam.dynamictrees.utility.CoordUtils;
import maxhyper.dtalexscaves.model.ThornwoodShapeMath;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.LevelAccessor;

public class ThornwoodLogic extends GrowthLogicKit {

    public static final ConfigurationProperty<Float> TWIST_CHANCE = ConfigurationProperty.floatProperty("zigzag_up_chance");

    public ThornwoodLogic(ResourceLocation registryName) {
        super(registryName);
    }

    @Override
    protected GrowthLogicKitConfiguration createDefaultConfiguration() {
        return super.createDefaultConfiguration()
                .with(TWIST_CHANCE, 0.4f);
    }

    @Override
    protected void registerProperties() {
        this.register(TWIST_CHANCE);
    }

    public static int shouldTwist (LevelAccessor world, BlockPos pos, int weight){
        long day = world.dayTime() / 24000L;
        int month = (int)day / 30;//Change the hashs every in-game month
        return ThornwoodShapeMath.mixedHash(CoordUtils.coordHashCode(pos.above(month), 2), weight);//Vary the height energy by a psuedorandom hash function
    }

    @Override
    public int[] populateDirectionProbabilityMap(GrowthLogicKitConfiguration configuration, DirectionManipulationContext context) {
        int[] probMap = super.populateDirectionProbabilityMap(configuration, context);
        int twistFactor = shouldTwist(context.level(), context.pos(), 1024);
        boolean twist = twistFactor / 1024f < configuration.get(TWIST_CHANCE);
        Direction originDir = context.signal().dir.getOpposite();
        if (twist) {
            ThornwoodShapeMath.twist(probMap, context.signal().defaultDir.ordinal(), originDir.ordinal(), 2 + twistFactor % 4);
        }
        probMap[originDir.ordinal()] = 0;
        return probMap;
    }


    @Override
    public net.minecraft.core.Direction selectNewDirection(GrowthLogicKitConfiguration configuration,
            com.dtteam.dynamictrees.systems.growthlogic.context.DirectionSelectionContext context) {
        Direction selected=super.selectNewDirection(configuration,context);
        var signal=context.signal();
        int target=ThornwoodShapeMath.limitStraightDirection(signal.dir.ordinal(),signal.dir.getOpposite().ordinal(),
            selected.ordinal(),signal.numSteps,shouldTwist(context.level(),context.pos(),1024),signal.defaultDir.ordinal());
        Direction bounded=Direction.values()[target];
        if(bounded!=selected){
            var state=context.level().getBlockState(context.pos().relative(bounded));
            var branch=com.dtteam.dynamictrees.tree.TreeHelper.getBranch(state);
            if(state.isAir() || branch!=null && branch.getFamily()==context.species().getFamily()){
                selected=bounded;
            }
        }
        return selected;
    }
}
