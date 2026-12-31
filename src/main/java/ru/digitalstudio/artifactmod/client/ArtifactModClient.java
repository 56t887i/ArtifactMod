package ru.digitalstudio.artifactmod.client;

import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.KeyMapping;
import net.minecraft.resources.Identifier;
import org.lwjgl.glfw.GLFW;
import ru.digitalstudio.artifactmod.ArtifactMod;
import ru.digitalstudio.artifactmod.network.ActivateLegendaryPayload;

public final class ArtifactModClient implements ClientModInitializer {
    private static final KeyMapping.Category CATEGORY = KeyMapping.Category.register(
            Identifier.fromNamespaceAndPath(ArtifactMod.MOD_ID, "abilities"));

    private static final KeyMapping POSEIDON = register("key.artifactmod.poseidon", GLFW.GLFW_KEY_G);
    private static final KeyMapping FALLEN = register("key.artifactmod.fallen", GLFW.GLFW_KEY_H);
    private static final KeyMapping VOID = register("key.artifactmod.void", GLFW.GLFW_KEY_J);
    private static final KeyMapping ZEPHYRION = register("key.artifactmod.zephyrion", GLFW.GLFW_KEY_K);

    private static KeyMapping register(String translationKey, int defaultKey) {
        return KeyBindingHelper.registerKeyBinding(
                new KeyMapping(translationKey, InputConstants.Type.KEYSYM, defaultKey, CATEGORY));
    }

    @Override
    public void onInitializeClient() {
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            if (client.player == null || client.level == null) return;
            while (POSEIDON.consumeClick()) send("poseidon_crown");
            while (FALLEN.consumeClick()) send("fallen_chestplate");
            while (VOID.consumeClick()) send("void_leggings");
            while (ZEPHYRION.consumeClick()) send("zephyrion_boots");
        });
    }

    private static void send(String artifactId) {
        if (ClientPlayNetworking.canSend(ActivateLegendaryPayload.TYPE)) {
            ClientPlayNetworking.send(new ActivateLegendaryPayload(artifactId));
        }
    }
}
