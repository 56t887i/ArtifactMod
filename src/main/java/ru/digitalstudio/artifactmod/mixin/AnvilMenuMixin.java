package ru.digitalstudio.artifactmod.mixin;

import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AnvilMenu;
import net.minecraft.world.inventory.DataSlot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Item;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import ru.digitalstudio.artifactmod.item.ModItems;

@Mixin(AnvilMenu.class)
public abstract class AnvilMenuMixin {
    @Shadow @Final private DataSlot cost;
    @Shadow @Final protected Player player;

    @Inject(method = "createResult", at = @At("TAIL"))
    private void artifactmod$halveAnvilExperienceCost(CallbackInfo ci) {
        if (!artifactmod$hasGauntlets(player)) return;
        int currentCost = cost.get();
        if (currentCost > 0) {
            cost.set((currentCost + 1) / 2);
        }
    }

    private static boolean artifactmod$hasGauntlets(Player player) {
        for (int i = 0; i < player.getInventory().getContainerSize(); i++) {
            ItemStack stack = player.getInventory().getItem(i);
            if (stack.is(ModItems.BLACKSMITH_GAUNTLETS)) return true;
        }
        return false;
    }
}
