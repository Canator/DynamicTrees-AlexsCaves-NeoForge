package maxhyper.dtalexscaves.model;

// MIT upstream adaptation (Max Hyper, 2024). Native DT owns the wood mesh.
import com.dtteam.dynamictrees.model.baked.BasicBranchBlockBakedModel;
import com.dtteam.dynamictrees.model.modeldata.ModelConnections;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.model.*;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.client.model.data.ModelData;
import net.neoforged.neoforge.client.model.geometry.IGeometryBakingContext;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Function;

public final class ThornwoodBranchBlockBakedModel extends BasicBranchBlockBakedModel {
    private final TextureAtlasSprite thornTexture;
    private final ConcurrentHashMap<Integer,List<BakedQuad>> thorns=new ConcurrentHashMap<>();
    public ThornwoodBranchBlockBakedModel(IGeometryBakingContext context,ResourceLocation location,
            ResourceLocation bark,ResourceLocation rings,ResourceLocation spines,Function<Material,TextureAtlasSprite> sprites){
        super(context,bark,rings,sprites);
        thornTexture=sprites.apply(new Material(net.minecraft.world.inventory.InventoryMenu.BLOCK_ATLAS,spines));
    }
    private BakedQuad quad(float[][] points){
        return bakeSpine(thornTexture,points);
    }
    static BakedQuad bakeSpine(TextureAtlasSprite thornTexture,float[][] points){
        float ax=points[1][0]-points[0][0],ay=points[1][1]-points[0][1],az=points[1][2]-points[0][2];
        float bx=points[2][0]-points[0][0],by=points[2][1]-points[0][1],bz=points[2][2]-points[0][2];
        float nx=ay*bz-az*by,ny=az*bx-ax*bz,nz=ax*by-ay*bx;
        float length=(float)Math.sqrt(nx*nx+ny*ny+nz*nz);nx/=length;ny/=length;nz/=length;
        int normal=((int)(nx*127)&255)|(((int)(ny*127)&255)<<8)|(((int)(nz*127)&255)<<16);
        int stride=DefaultVertexFormat.BLOCK.getVertexSize()/4;
        int[] vertices=new int[4*stride];
        for(int i=0;i<4;i++){
            float[] p=points[i];int at=i*stride;
            vertices[at]=Float.floatToRawIntBits(p[0]);vertices[at+1]=Float.floatToRawIntBits(p[1]);vertices[at+2]=Float.floatToRawIntBits(p[2]);
            vertices[at+3]=-1;
            vertices[at+4]=Float.floatToRawIntBits(thornTexture.getU0()+(thornTexture.getU1()-thornTexture.getU0())*p[3]/16f);
            vertices[at+5]=Float.floatToRawIntBits(thornTexture.getV0()+(thornTexture.getV1()-thornTexture.getV0())*p[4]/16f);
            vertices[at+6]=0;vertices[at+7]=normal;
        }
        return new BakedQuad(vertices,-1,Direction.getNearest(nx,ny,nz),thornTexture,false);
    }
    private List<BakedQuad> buildThorns(int radius,int axis,int[] connections){
        var result=new ArrayList<BakedQuad>();
        for(int[] segment:ThornwoodShapeMath.junctionSegments(radius,axis,connections))for(int side=0;side<4;side++){
            result.add(quad(ThornwoodShapeMath.spineQuad(segment[0],segment[1],side,segment[2],segment[3],false)));
            result.add(quad(ThornwoodShapeMath.spineQuad(segment[0],segment[1],side,segment[2],segment[3],true)));
        }
        return List.copyOf(result);
    }
    @Override public List<BakedQuad> getQuads(BlockState state,Direction side,RandomSource random,ModelData data,RenderType type){
        List<BakedQuad> wood=super.getQuads(state,side,random,data,type);
        if(state==null||side!=null)return wood;
        ModelConnections model=data.get(ModelConnections.CONNECTIONS_PROPERTY);
        if(model!=null&&model.getRingOnly()!=null)return wood;
        int radius=getRadius(state);int[] connections=model==null?new int[6]:model.getAllRadii();
        int coreAxis=resolveCoreDir(getSourceDir(radius,connections));
        int coordinateAxis=coreAxis==0?1:coreAxis==1?2:0;
        int key=radius|(coordinateAxis<<4);
        for(int i=0;i<6;i++)key|=connections[i]<<(6+4*i);
        var result=new ArrayList<BakedQuad>(wood);
        result.addAll(thorns.computeIfAbsent(key,k->buildThorns(radius,coordinateAxis,connections)));
        return result;
    }
}
