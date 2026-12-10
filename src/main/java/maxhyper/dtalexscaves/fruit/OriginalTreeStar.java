package maxhyper.dtalexscaves.fruit;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;

/** Use the installed Alex's Caves block itself; resolve only after registries exist. */
public final class OriginalTreeStar {
    private OriginalTreeStar(){}
    public static Block block(){return BuiltInRegistries.BLOCK.get(ResourceLocation.parse("alexscaves:tree_star"));}
    public static BlockState state(Direction facing){
        return block().defaultBlockState().setValue(BlockStateProperties.FACING,facing).setValue(BlockStateProperties.WATERLOGGED,false);
    }
    public static BlockState fromLegacy(BlockState state){return state(state.getValue(TreeStarFruitBlock.FACING));}
    public static boolean migrate(Level level,BlockPos pos,BlockState legacy){
        if(level.isClientSide||level.getBlockState(pos).getBlock()!=legacy.getBlock())return false;
        var original=fromLegacy(legacy);
        if(!original.canSurvive(level,pos))return false;
        return level.setBlock(pos,original,3);
    }
}
