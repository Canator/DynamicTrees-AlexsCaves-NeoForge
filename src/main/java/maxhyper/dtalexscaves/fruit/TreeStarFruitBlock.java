package maxhyper.dtalexscaves.fruit;

import com.dtteam.dynamictrees.block.fruit.Fruit;
import com.dtteam.dynamictrees.block.fruit.FruitBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.DirectionProperty;
import net.minecraft.world.phys.shapes.*;

public final class TreeStarFruitBlock extends FruitBlock {
    public static final DirectionProperty FACING=BlockStateProperties.FACING;
    private final VoxelShape[] source=new VoxelShape[5];
    private final VoxelShape[][] oriented=new VoxelShape[5][6];
    public TreeStarFruitBlock(Properties properties,Fruit fruit){
        super(properties,fruit);
        registerDefaultState(defaultBlockState().setValue(FACING,Direction.DOWN));
    }
    @Override protected void createBlockStateDefinition(StateDefinition.Builder<Block,BlockState> builder){
        super.createBlockStateDefinition(builder);builder.add(FACING);
    }
    @Override public boolean isSupported(LevelReader level,BlockPos pos,BlockState state){
        return level.getBlockState(pos.relative(state.getValue(FACING).getOpposite())).getBlock() instanceof LeavesBlock;
    }
    // Keep saved age properties readable, but every tree star is complete.
    @Override public int getAge(BlockState state){return fruit.getMaxAge();}
    @Override public void doTick(BlockState state,net.minecraft.world.level.Level level,BlockPos pos,net.minecraft.util.RandomSource random){
        if(!OriginalTreeStar.migrate(level,pos,state)&&!isSupported(level,pos,state))drop(level,pos,state);
    }
    @Override public boolean harvest(BlockState state,net.minecraft.world.level.Level level,BlockPos pos){
        if(level.isClientSide)return true;
        return OriginalTreeStar.migrate(level,pos,state)||super.harvest(state,level,pos);
    }
    @Override public BlockState rotate(BlockState state,net.minecraft.world.level.block.Rotation rotation){
        return state.setValue(FACING,rotation.rotate(state.getValue(FACING)));
    }
    @Override public BlockState mirror(BlockState state,net.minecraft.world.level.block.Mirror mirror){
        return rotate(state,mirror.getRotation(state.getValue(FACING)));
    }
    @Override public VoxelShape getShape(BlockState state,BlockGetter level,BlockPos pos,CollisionContext context){
        int age=getAge(state),face=state.getValue(FACING).ordinal();
        VoxelShape base=fruit.getBlockShape(age);
        if(source[age]!=base){source[age]=base;java.util.Arrays.fill(oriented[age],null);}
        if(oriented[age][face]==null){
            VoxelShape shape=Shapes.empty();
            for(var box:base.toAabbs()){
                double[] b=TreeStarMath.box(new double[]{box.minX,box.minY,box.minZ,box.maxX,box.maxY,box.maxZ},face);
                shape=Shapes.or(shape,Shapes.box(b[0],b[1],b[2],b[3],b[4],b[5]));
            }
            oriented[age][face]=shape;
        }
        return oriented[age][face];
    }
}
