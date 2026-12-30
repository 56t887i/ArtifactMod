package ru.digitalstudio.artifactmod.mixin;

import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.FarmBlock;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;
import ru.digitalstudio.artifactmod.event.ArtifactEvents;
import ru.digitalstudio.artifactmod.item.ModItems;

@Mixin(FarmBlock.class)
public abstract class FarmlandBlockMixin {
    @Redirect(
            method = "fallOn",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/world/level/block/FarmBlock;turnToDirt(Lnet/minecraft/world/entity/Entity;Lnet/minecraft/world/level/block/state/BlockState;Lnet/minecraft/world/level/Level;Lnet/minecraft/core/BlockPos;)V"
            )
    )
    private void artifactmod$keepFarmland(Entity entity, BlockState state, Level level, BlockPos pos) {
        if (entity instanceof Player player && ArtifactEvents.hasItem(player, ModItems.FERTILITY_AMULET)) {
            return;
        }
        FarmBlock.turnToDirt(entity, state, level, pos);
    }
}
