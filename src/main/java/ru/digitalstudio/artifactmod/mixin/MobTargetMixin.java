package ru.digitalstudio.artifactmod.mixin;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import ru.digitalstudio.artifactmod.event.ArtifactEvents;
import ru.digitalstudio.artifactmod.item.ModItems;

@Mixin(Mob.class)
public abstract class MobTargetMixin {
    @Inject(method = "setTarget", at = @At("HEAD"), cancellable = true)
    private void artifactmod$ignoreMonsterAmuletWearer(LivingEntity target, CallbackInfo ci) {
        if (target instanceof Player player
                && player.level().dimension() == Level.OVERWORLD
                && ArtifactEvents.hasItem(player, ModItems.MONSTER_AMULET)) {
            ci.cancel();
        }
    }
}
