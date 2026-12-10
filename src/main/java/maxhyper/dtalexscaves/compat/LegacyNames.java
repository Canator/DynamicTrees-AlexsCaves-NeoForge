package maxhyper.dtalexscaves.compat;

import com.google.gson.Gson;
import com.google.gson.JsonObject;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.level.ChunkDataEvent;
import net.neoforged.neoforge.registries.ModifyRegistriesEvent;

/** Compatibility with the local standalone addon, before it used its own namespace. */
public final class LegacyNames {
    private static final JsonObject NAMES = readNames();

    private static JsonObject readNames() {
        var stream = LegacyNames.class.getResourceAsStream("/dtalexscaves-legacy-names.json");
        if (stream == null) throw new IllegalStateException("Missing legacy name map");
        try (var reader = new InputStreamReader(stream, StandardCharsets.UTF_8)) {
            return new Gson().fromJson(reader, JsonObject.class);
        } catch (java.io.IOException exception) {
            throw new IllegalStateException("Unable to read legacy name map", exception);
        }
    }
    public static void register(IEventBus bus) {
        bus.addListener(LegacyNames::aliases);
        NeoForge.EVENT_BUS.addListener(LegacyNames::loadChunk);
    }
    private static void aliases(ModifyRegistriesEvent event) {
        NAMES.getAsJsonObject("blocks").entrySet().forEach(entry -> event.getRegistry(Registries.BLOCK)
                .addAlias(ResourceLocation.parse(entry.getKey()), ResourceLocation.parse(entry.getValue().getAsString())));
        NAMES.getAsJsonObject("items").entrySet().forEach(entry -> event.getRegistry(Registries.ITEM)
                .addAlias(ResourceLocation.parse(entry.getKey()), ResourceLocation.parse(entry.getValue().getAsString())));
    }
    private static void loadChunk(ChunkDataEvent.Load event) {
        migrateSpecies(event.getData().getList("block_entities", Tag.TAG_COMPOUND));
    }
    /** Translate the species names stored by DT SpeciesBlockEntity before it loads. */
    public static void migrateSpecies(Tag tag) {
        if (tag instanceof CompoundTag compound) {
            for (String key : compound.getAllKeys()) {
                Tag value = compound.get(key);
                if (key.equals("species") && value != null && value.getId() == Tag.TAG_STRING) {
                    var replacement = NAMES.getAsJsonObject("species").get(compound.getString(key));
                    if (replacement != null) compound.putString(key, replacement.getAsString());
                } else if (value != null) migrateSpecies(value);
            }
        } else if (tag instanceof ListTag list) {
            for (Tag child : list) migrateSpecies(child);
        }
    }
}
