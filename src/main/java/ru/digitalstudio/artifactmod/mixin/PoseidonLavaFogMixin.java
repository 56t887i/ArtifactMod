package ru.digitalstudio.artifactmod.mixin;

import net.minecraft.client.Camera;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.fog.FogData;
import net.minecraft.client.renderer.fog.environment.LavaFogEnvironment;
import net.minecraft.world.entity.EquipmentSlot;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import ru.digitalstudio.artifactmod.item.ModItems;

/** Keeps the lava environment selected (and therefore its color source valid),
 * but removes its near-camera distance fog while the local player wears the crown. */
@Mixin(LavaFogEnvironment.class)
public abstract class PoseidonLavaFogMixin {
    @Inject(method = "setupFog", at = @At("TAIL"))
    private void artifactmod$removeLavaFog(FogData fog, Camera camera, ClientLevel level,
                                           float partialTick, DeltaTracker deltaTracker, CallbackInfo ci) {
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.player == null || minecraft.getCameraEntity() != minecraft.player
                || !minecraft.player.getItemBySlot(EquipmentSlot.HEAD).is(ModItems.POSEIDON_CROWN)) {
            return;
        }
        // Do not disable LavaFogEnvironment.isApplicable: FogRenderer requires a color source.
        fog.environmentalStart = 0.0F;
        fog.environmentalEnd = 1.0E7F;
        fog.renderDistanceStart = 0.0F;
        fog.renderDistanceEnd = 1.0E7F;
        fog.skyEnd = 1.0E7F;
        fog.cloudEnd = 1.0E7F;
    }
}
