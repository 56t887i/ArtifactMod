package ru.digitalstudio.artifactmod.mixin;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.fog.environment.LavaFogEnvironment;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Coerce;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import ru.digitalstudio.artifactmod.item.ModItems;

@Mixin(LavaFogEnvironment.class)
public abstract class PoseidonLavaFogMixin {
    @Inject(method = "isApplicable", at = @At("HEAD"), cancellable = true)
    private void artifactmod$clearLavaFog(@Coerce Object submersionType, Entity cameraEntity,
                                          CallbackInfoReturnable<Boolean> cir) {
        if (!(submersionType instanceof Enum<?> type) || !"LAVA".equals(type.name())) return;
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.player != null
                && minecraft.player.getItemBySlot(EquipmentSlot.HEAD).is(ModItems.POSEIDON_CROWN)) {
            cir.setReturnValue(false);
        }
    }
}
