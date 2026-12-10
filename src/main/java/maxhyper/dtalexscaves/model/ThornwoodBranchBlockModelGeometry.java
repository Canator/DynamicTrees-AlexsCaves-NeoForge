package maxhyper.dtalexscaves.model;

import com.dtteam.dynamictrees.model.geometry.BranchBlockModelGeometry;
import net.minecraft.client.renderer.block.model.ItemOverrides;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.client.resources.model.Material;
import net.minecraft.client.resources.model.ModelBaker;
import net.minecraft.client.resources.model.ModelState;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import net.neoforged.neoforge.client.model.geometry.IGeometryBakingContext;

import java.util.function.Function;

@OnlyIn(Dist.CLIENT)
public class ThornwoodBranchBlockModelGeometry extends BranchBlockModelGeometry {

    protected final ResourceLocation spinesTextureLocation;

    public ThornwoodBranchBlockModelGeometry(ResourceLocation barkTextureLocation, ResourceLocation ringsTextureLocation, ResourceLocation leavesTextureLocation) {
        super(barkTextureLocation, ringsTextureLocation, null, false);
        this.spinesTextureLocation = leavesTextureLocation;
    }

    @Override
    public BakedModel bake(IGeometryBakingContext owner, ModelBaker baker, Function<Material, TextureAtlasSprite> spriteGetter, ModelState modelTransform, ItemOverrides overrides) {
        return new ThornwoodBranchBlockBakedModel(owner, ResourceLocation.parse(owner.getModelName()), this.barkTextureLocation, this.ringsTextureLocation, this.spinesTextureLocation, spriteGetter);
    }

}
