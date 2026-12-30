package ru.digitalstudio.artifactmod.block;

import java.util.HashMap;
import java.util.Map;

import com.mojang.serialization.Codec;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.level.saveddata.SavedDataType;

/**
 * Server-wide ritual state. It is stored in the Overworld data storage, so
 * all four pedestals share one uniqueness registry across dimensions.
 */
public final class LegendaryRitualData extends SavedData {
    private static final Codec<LegendaryRitualData> CODEC =
            Codec.unboundedMap(Codec.STRING, Codec.STRING)
                    .xmap(LegendaryRitualData::new, data -> data.values);

    private static final SavedDataType<LegendaryRitualData> TYPE = new SavedDataType<>(
            "artifactmod_legendary_rituals",
            LegendaryRitualData::new,
            CODEC,
            null
    );

    private final Map<String, String> values;

    public LegendaryRitualData() {
        this.values = new HashMap<>();
    }

    private LegendaryRitualData(Map<String, String> values) {
        this.values = new HashMap<>(values);
    }

    public static LegendaryRitualData get(MinecraftServer server) {
        return server.overworld().getDataStorage().computeIfAbsent(TYPE);
    }

    public String getValue(String key) {
        return values.get(key);
    }

    public void putValue(String key, String value) {
        values.put(key, value);
        setDirty();
    }

    public void removeValue(String key) {
        if (values.remove(key) != null) setDirty();
    }
}
