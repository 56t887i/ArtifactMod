package ru.digitalstudio.artifactmod.mixin;

import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.FarmBlock;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import ru.digitalstudio.artifactmod.event.ArtifactEvents;
import ru.digitalstudio.artifactmod.item.ModItems;

@Mixin(FarmBlock.class)
public abstract class FarmlandBlockMixin {
    @Inject(method = "turnToDirt", at = @At("HEAD"), cancellable = true)
    private static void artifactmod$protectFarmland(Entity entity, BlockState state, Level level,
                                                    BlockPos pos, CallbackInfo ci) {
        if (entity instanceof Player player
                && ArtifactEvents.hasItem(player, ModItems.FERTILITY_AMULET)) {
            ci.cancel();
        }
    }
}
