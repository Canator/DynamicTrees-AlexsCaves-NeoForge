package maxhyper.dtalexscaves.genfeature;
import maxhyper.dtalexscaves.fruit.*;

import com.dtteam.dynamictrees.systems.genfeature.FruitGenFeature;
import com.dtteam.dynamictrees.systems.genfeature.GenFeatureConfiguration;
import com.dtteam.dynamictrees.tree.species.Species;
import com.dtteam.dynamictrees.tree.TreeHelper;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.LevelAccessor;
import com.dtteam.dynamictrees.systems.genfeature.context.PostGrowContext;
import com.dtteam.dynamictrees.systems.genfeature.context.PostGenerationContext;
import com.dtteam.dynamictrees.api.network.MapSignal;
import com.dtteam.dynamictrees.systems.nodemapper.FindEndsNode;

public final class TreeStarGenFeature extends FruitGenFeature {
    public TreeStarGenFeature(ResourceLocation name){super(name);}
    private void placeOnSurface(GenFeatureConfiguration config,Species species,LevelAccessor level,BlockPos branch,boolean initial,Float season){
        if(!(config.get(FRUIT) instanceof TreeStarFruit fruit))return;
        var anchor=new TreeStarSurfaceSearch.Pos(branch.getX(),branch.getY(),branch.getZ());
        var found=TreeStarSurfaceSearch.find(anchor,level.getRandom()::nextInt,p->{
            var pos=new BlockPos(p.x(),p.y(),p.z());
            if(!level.hasChunkAt(pos))return false;
            var leaves=TreeHelper.getLeaves(level.getBlockState(pos));
            return leaves!=null&&species.isValidLeafBlock(leaves);
        },p->{var pos=new BlockPos(p.x(),p.y(),p.z());return level.hasChunkAt(pos)&&level.isEmptyBlock(pos);});
        if(found==null)return;
        var p=found.pos();var pos=new BlockPos(p.x(),p.y(),p.z());
        if(initial?shouldPlaceDuringWorldGen(config,level,pos):shouldPlace(config,level,pos)){
            fruit.placeOnFace(level,pos,Direction.values()[found.facing()],initial,season);
        }
    }
    @Override public void place(GenFeatureConfiguration config,Species species,LevelAccessor level,BlockPos tree,BlockPos branch,Float season){
        placeOnSurface(config,species,level,branch,false,season);
    }
    @Override protected void placeDuringWorldGen(GenFeatureConfiguration config,Species species,LevelAccessor level,BlockPos tree,BlockPos branch,boolean worldGen,Float season){
        placeOnSurface(config,species,level,branch,true,season);
    }
    @Override protected boolean postGenerate(GenFeatureConfiguration config,PostGenerationContext context){
        if(context.endPoints().isEmpty())return false;
        for(int i=0;i<config.get(QUANTITY);i++){
            var end=context.endPoints().get(context.random().nextInt(context.endPoints().size()));
            placeOnSurface(config,context.species(),context.level(),end,true,null);
        }
        return true;
    }
    // Tree stars appear complete with tree generation/growth, in every season.
    @Override protected boolean postGrow(GenFeatureConfiguration config,PostGrowContext context){
        var level=context.level();var state=level.getBlockState(context.treePos());
        var branch=TreeHelper.getBranch(state);
        if(branch==null||branch.getRadius(state)<config.get(FRUITING_RADIUS))return true;
        var ends=new FindEndsNode();TreeHelper.startAnalysisFromRoot(level,context.pos(),new MapSignal(ends));
        if(ends.getEnds().isEmpty())return true;
        for(int i=0;i<config.get(QUANTITY);i++)
            place(config,context.species(),level,context.pos().above(),ends.getEnds().get(level.getRandom().nextInt(ends.getEnds().size())),null);
        return true;
    }
}
