package ru.digitalstudio.artifactmod.event;

import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.event.player.AttackEntityCallback;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import ru.digitalstudio.artifactmod.item.ModItems;

public final class ArtifactEvents {
    private ArtifactEvents() {}

    public static void initialize() {
        ServerTickEvents.END_WORLD_TICK.register(world -> {
            for (ServerPlayer player : world.players()) {
                if (has(player, ModItems.POSEIDON_CROWN)) {
                    player.addEffect(new MobEffectInstance(MobEffects.WATER_BREATHING, 260, 0, true, false));
                    player.addEffect(new MobEffectInstance(MobEffects.NIGHT_VISION, 260, 0, true, false));
                }
                if (has(player, ModItems.ZEPHYRION_BOOTS)) {
                    player.addEffect(new MobEffectInstance(MobEffects.SPEED, 260, 1, true, false));
                }
                if (has(player, ModItems.MONSTER_AMULET)) {
                    for (Mob mob : world.getEntitiesOfClass(Mob.class, player.getBoundingBox().inflate(24))) {
                        if (mob.getTarget() == player) mob.setTarget(null);
                    }
                }
            }
        });

        AttackEntityCallback.EVENT.register((attacker, world, hand, entity, hitResult) -> {
            if (world.isClientSide() || !(entity instanceof Player victim)) return InteractionResult.PASS;

            if (has(victim, ModItems.MONSTER_AMULET)) {
                if (!victim.getCooldowns().isOnCooldown(ModItems.MONSTER_AMULET)) {
                    int roll = world.random.nextInt(3);
                    attacker.addEffect(new MobEffectInstance(
                            roll == 0 ? MobEffects.WEAKNESS : roll == 1 ? MobEffects.NAUSEA : MobEffects.HUNGER,
                            8 * 20, 0));
                    victim.getCooldowns().addCooldown(ModItems.MONSTER_AMULET, 60 * 20);
                }
            }

            if (has(victim, ModItems.VOID_LEGGINGS)) {
                if (!victim.getCooldowns().isOnCooldown(ModItems.VOID_LEGGINGS)) {
                    double angle = world.random.nextDouble() * Math.PI * 2.0;
                    double radius = 3.0 + world.random.nextDouble() * 7.0;
                    double x = victim.getX() + Math.cos(angle) * radius;
                    double z = victim.getZ() + Math.sin(angle) * radius;
                    victim.teleportTo(x, victim.getY(), z);
                    victim.getCooldowns().addCooldown(ModItems.VOID_LEGGINGS, 60 * 20);
                }
            }
            return InteractionResult.PASS;
        });
    }

    private static boolean has(Player player, Item item) {
        for (int i = 0; i < player.getInventory().getContainerSize(); i++) {
            if (player.getInventory().getItem(i).is(item)) return true;
        }
        return false;
    }
}
