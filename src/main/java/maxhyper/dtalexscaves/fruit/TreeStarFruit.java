package maxhyper.dtalexscaves.fruit;

import com.dtteam.dynamictrees.api.registry.TypedRegistry;
import com.dtteam.dynamictrees.block.fruit.Fruit;
import com.dtteam.dynamictrees.block.fruit.FruitBlock;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.state.BlockBehaviour;

public final class TreeStarFruit extends Fruit {
    public static final TypedRegistry.EntryType<Fruit> TYPE=TypedRegistry.newType(TreeStarFruit::new);
    public TreeStarFruit(ResourceLocation name){super(name);}
    @Override protected FruitBlock createBlock(BlockBehaviour.Properties properties){return new TreeStarFruitBlock(properties,this);}
    public boolean placeOnFace(LevelAccessor level,BlockPos pos,Direction face,boolean initial,Float season){
        if(!level.isEmptyBlock(pos))return false;
        var state=OriginalTreeStar.state(face);
        if(!state.canSurvive(level,pos))return false;
        return level.setBlock(pos,state,3);
    }
    private void placeAnyFace(LevelAccessor level,BlockPos pos,boolean initial,Float season){
        int start=level.getRandom().nextInt(6);
        for(int i=0;i<6;i++)if(placeOnFace(level,pos,Direction.values()[(start+i)%6],initial,season))return;
    }
    @Override public void place(LevelAccessor level,BlockPos pos,Float season){placeAnyFace(level,pos,false,season);}
    @Override public void placeDuringWorldGen(LevelAccessor level,BlockPos pos,Float season){placeAnyFace(level,pos,true,season);}
}
