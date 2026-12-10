package maxhyper.dtalexscaves.block;

import com.dtteam.dynamictrees.api.registry.TypedRegistry;
import com.dtteam.dynamictrees.block.soil.SoilBlock;
import com.dtteam.dynamictrees.block.soil.SoilProperties;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockBehaviour;

/** A ceiling anchor, never a replacement for the ordinary planting soil of its primitive block. */
public final class HangingSoilProperties extends SoilProperties {
    public static final TypedRegistry.EntryType<SoilProperties> TYPE = TypedRegistry.newType(HangingSoilProperties::new);

    public HangingSoilProperties(ResourceLocation name) { super(name); }

    @Override public void setPrimitiveSoilBlock(Block block) { this.primitiveSoilBlock = block; }
    @Override protected SoilBlock createBlock(BlockBehaviour.Properties properties) {
        return new HangingSoilBlock(this, properties);
    }
}
