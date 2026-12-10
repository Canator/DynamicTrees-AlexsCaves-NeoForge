package maxhyper.dtalexscaves.model;

import com.dtteam.dynamictrees.model.baked.SurfaceRootBlockBakedModel;
import com.dtteam.dynamictrees.model.ModelHelper;
import com.dtteam.dynamictrees.api.network.RootConnections;
import com.dtteam.dynamictrees.block.branch.SurfaceRootBlock;
import com.dtteam.dynamictrees.utility.CoordUtils;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.model.Material;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.client.model.data.ModelData;
import net.neoforged.neoforge.client.ChunkRenderTypeSet;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Function;

public final class ThornwoodRootBakedModel extends SurfaceRootBlockBakedModel {
    private final TextureAtlasSprite spines;
    private final ConcurrentHashMap<Long,List<BakedQuad>> cache=new ConcurrentHashMap<>();
    public ThornwoodRootBakedModel(ResourceLocation bark,ResourceLocation spines,Function<Material,TextureAtlasSprite> sprites){
        super(bark,sprites);
        this.spines=sprites.apply(new Material(net.minecraft.world.inventory.InventoryMenu.BLOCK_ATLAS,spines));
    }
    @Override public List<BakedQuad> getQuads(BlockState state,Direction side,RandomSource random,ModelData data,RenderType type){
        var wood=super.getQuads(state,side,random,data,type);
        if(state==null||side!=null)return wood;
        int radius=getRadius(state);int[] connections=new int[6];boolean[] high=new boolean[6];
        RootConnections roots=data.get(ModelHelper.ROOT_CONNECTIONS_PROPERTY);
        int[] horizontal=new int[4];
        for(Direction dir:CoordUtils.HORIZONTALS){
            int index=dir.get2DDataValue(),ordinal=dir.get3DDataValue();
            connections[ordinal]=horizontal[index]=roots==null?0:Math.min(radius,roots.getAllRadii()[index]);
            high[ordinal]=roots!=null&&roots.getConnectionLevels()[index]==RootConnections.ConnectionLevel.HIGH;
        }
        Direction source=getSourceDir(radius,horizontal);
        int axis=source!=null&&source.getAxis()==Direction.Axis.X?0:2;
        boolean grounded=state.getValue(SurfaceRootBlock.GROUNDED);
        long key=radius|((long)axis<<4)|(grounded?64L:0L);
        for(int i=2;i<6;i++)key|=((long)connections[i]|(high[i]?16L:0L))<<(7+5*(i-2));
        var thorns=cache.computeIfAbsent(key,k->{
            var quads=new ArrayList<BakedQuad>();
            for(float[][] points:ThornwoodShapeMath.rootQuads(radius,axis,grounded,connections,high))
                quads.add(ThornwoodBranchBlockBakedModel.bakeSpine(spines,points));
            return List.copyOf(quads);
        });
        var result=new ArrayList<BakedQuad>(wood);result.addAll(thorns);return result;
    }
    @Override public ChunkRenderTypeSet getRenderTypes(BlockState state,RandomSource random,ModelData data){
        return ChunkRenderTypeSet.of(RenderType.cutoutMipped());
    }
}
