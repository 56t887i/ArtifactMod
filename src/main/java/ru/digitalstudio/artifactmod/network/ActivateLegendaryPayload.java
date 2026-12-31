package ru.digitalstudio.artifactmod.network;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;
import ru.digitalstudio.artifactmod.ArtifactMod;

public record ActivateLegendaryPayload(String artifactId) implements CustomPacketPayload {
    public static final Type<ActivateLegendaryPayload> TYPE = new Type<>(
            Identifier.fromNamespaceAndPath(ArtifactMod.MOD_ID, "activate_legendary"));
    public static final StreamCodec<RegistryFriendlyByteBuf, ActivateLegendaryPayload> STREAM_CODEC =
            StreamCodec.composite(ByteBufCodecs.STRING_UTF8,
                    ActivateLegendaryPayload::artifactId, ActivateLegendaryPayload::new);

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
