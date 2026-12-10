package maxhyper.dtalexscaves.model;

import com.dtteam.dynamictrees.model.loader.SurfaceRootBlockModelLoader;
import com.dtteam.dynamictrees.model.geometry.BranchBlockModelGeometry;
import com.dtteam.dynamictrees.model.geometry.SurfaceRootBlockModelGeometry;
import com.google.gson.JsonObject;
import com.google.gson.JsonDeserializationContext;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.client.renderer.block.model.ItemOverrides;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.model.*;
import net.neoforged.neoforge.client.model.geometry.IGeometryBakingContext;
import java.util.function.Function;

public final class ThornwoodRootModelLoader extends SurfaceRootBlockModelLoader {
    @Override public BranchBlockModelGeometry read(JsonObject object,JsonDeserializationContext context){
        var textures=getTexturesObject(object);
        return new Geometry(getBarkTextureLocation(textures),getTextureLocation(textures,"spines"));
    }
    private static final class Geometry extends SurfaceRootBlockModelGeometry {
        private final ResourceLocation spines;
        Geometry(ResourceLocation bark,ResourceLocation spines){super(bark);this.spines=spines;}
        @Override public BakedModel bake(IGeometryBakingContext owner,ModelBaker baker,
                Function<Material,TextureAtlasSprite> sprites,ModelState transform,ItemOverrides overrides){
            return new ThornwoodRootBakedModel(barkTextureLocation,spines,sprites);
        }
    }
}
