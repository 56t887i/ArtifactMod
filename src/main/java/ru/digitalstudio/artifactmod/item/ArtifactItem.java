package ru.digitalstudio.artifactmod.item;

import java.util.List;
import java.util.concurrent.ThreadLocalRandom;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import ru.digitalstudio.artifactmod.event.ArtifactEvents;

public class ArtifactItem extends Item {
    private final String artifactId;

    public ArtifactItem(Properties properties, String artifactId) {
        super(properties);
        this.artifactId = artifactId;
    }

    public String artifactId() {
        return artifactId;
    }

    @Override
    public InteractionResult use(Level level, Player player, InteractionHand hand) {
        if (level.isClientSide()) return InteractionResult.SUCCESS;

        switch (artifactId) {
            case "edge_amulet" -> teleportForward(level, player, 10.0);
            case "rubicon" -> rubicon(player);
            case "lunchbox" -> useLunchbox(level, player, hand);
            case "poseidon_crown" -> poseidonPulse(level, player);
            case "fallen_chestplate" -> harvest(level, player);
            case "void_leggings" -> voidStrike(level, player);
            case "zephyrion_boots" -> levitationPulse(level, player);
            default -> { return InteractionResult.PASS; }
        }
        return InteractionResult.SUCCESS;
    }

    private void useLunchbox(Level level, Player player, InteractionHand hand) {
        ItemStack lunchbox = player.getItemInHand(hand);
        ItemStack otherHand = player.getItemInHand(hand == InteractionHand.MAIN_HAND
                ? InteractionHand.OFF_HAND : InteractionHand.MAIN_HAND);
        CompoundTag stored = lunchbox.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY).copyTag();
        String foodId = stored.getStringOr("food", "");
        int storedCount = stored.getIntOr("count", 0);

        // Sneak + use with food in the other hand deposits food into the box.
        if (player.isShiftKeyDown() && otherHand.has(DataComponents.FOOD)) {
            Item foodItem = otherHand.getItem();
            String incomingId = BuiltInRegistries.ITEM.getKey(foodItem).toString();
            if (!foodId.isEmpty() && !foodId.equals(incomingId)) {
                player.displayClientMessage(net.minecraft.network.chat.Component.literal(
                        "В ланч-боксе уже хранится другой вид еды. Сначала опустоши его."), true);
                return;
            }
            int space = 64 - storedCount;
            int moved = Math.min(space, otherHand.getCount());
            if (moved <= 0) {
                player.displayClientMessage(net.minecraft.network.chat.Component.literal("Ланч-бокс заполнен."), true);
                return;
            }
            otherHand.shrink(moved);
            final int newCount = storedCount + moved;
            CustomData.update(DataComponents.CUSTOM_DATA, lunchbox, tag -> {
                tag.putString("food", incomingId);
                tag.putInt("count", newCount);
            });
            player.displayClientMessage(net.minecraft.network.chat.Component.literal(
                    "В ланч-боксе: " + otherHand.getHoverName().getString() + " ×" + newCount), true);
            return;
        }

        if (player.getCooldowns().isOnCooldown(this)) return;
        if (foodId.isEmpty() || storedCount < 3) {
            player.displayClientMessage(net.minecraft.network.chat.Component.literal(
                    "В ланч-боксе должно быть минимум 3 единицы еды. Зажми Shift и ПКМ с едой во второй руке, чтобы положить её внутрь."), true);
            return;
        }

        Identifier id = Identifier.parse(foodId);
        Item foodItem = BuiltInRegistries.ITEM.get(id);
        ItemStack sample = new ItemStack(foodItem);
        FoodProperties food = sample.get(DataComponents.FOOD);
        if (food == null || sample.isEmpty()) {
            player.displayClientMessage(net.minecraft.network.chat.Component.literal("Содержимое ланч-бокса повреждено."), true);
            return;
        }

        for (int i = 0; i < 3; i++) {
            player.getFoodData().eat(food.nutrition(), food.saturation());
        }
        final int remaining = storedCount - 3;
        CustomData.update(DataComponents.CUSTOM_DATA, lunchbox, tag -> {
            tag.putInt("count", remaining);
            if (remaining <= 0) tag.remove("food");
        });
        player.getCooldowns().addCooldown(this, 20 * 20);
        player.displayClientMessage(net.minecraft.network.chat.Component.literal(
                "Ланч-бокс: съедено 3 шт. Осталось: " + remaining), true);
    }

    private void teleportForward(Level level, Player player, double distance) {
        if (player.getCooldowns().isOnCooldown(this)) return;
        Vec3 start = player.position();
        Vec3 direction = player.getLookAngle().normalize();
        for (double d = distance; d >= 1.0; d -= 0.5) {
            Vec3 candidate = start.add(direction.scale(d));
            BlockPos feet = BlockPos.containing(candidate.x, candidate.y, candidate.z);
            if (level.getBlockState(feet).isAir()
                    && level.getBlockState(feet.above()).isAir()
                    && !level.getBlockState(feet.below()).isAir()) {
                player.teleportTo(candidate.x, feet.getY(), candidate.z);
                player.getCooldowns().addCooldown(this, 60 * 20);
                particles(level, candidate, ParticleTypes.PORTAL, 35);
                return;
            }
        }
        player.displayClientMessage(net.minecraft.network.chat.Component.literal("Нет безопасного места для телепортации."), true);
    }

    private void rubicon(Player player) {
        if (player.getCooldowns().isOnCooldown(this)) return;
        List<MobEffectInstance> effects = List.of(
                new MobEffectInstance(MobEffects.STRENGTH, 15 * 20, 1),
                new MobEffectInstance(MobEffects.REGENERATION, 15 * 20, 1),
                new MobEffectInstance(MobEffects.FIRE_RESISTANCE, 15 * 20, 1),
                new MobEffectInstance(MobEffects.SPEED, 15 * 20, 1)
        );
        player.addEffect(effects.get(ThreadLocalRandom.current().nextInt(effects.size())));
        player.getCooldowns().addCooldown(this, 45 * 20);
    }

    private void poseidonPulse(Level level, Player player) {
        if (player.getCooldowns().isOnCooldown(this)) return;
        ArtifactEvents.startPoseidonPulse(player);
        player.getCooldowns().addCooldown(this, 100 * 20);
        particles(level, player.position(), ParticleTypes.BUBBLE, 50);
    }

    private void harvest(Level level, Player player) {
        if (player.getCooldowns().isOnCooldown(this)) return;
        int hit = 0;
        for (Player target : level.players()) {
            if (target != player && target.distanceTo(player) <= 5.0) {
                target.hurt(level.damageSources().magic(), 10.0F);
                hit++;
            }
        }
        if (hit > 0) player.heal(hit * 2.0F);
        player.getCooldowns().addCooldown(this, 290 * 20);
        particles(level, player.position(), ParticleTypes.SOUL, 65);
    }

    private void voidStrike(Level level, Player player) {
        if (player.getCooldowns().isOnCooldown(this)) return;
        Vec3 look = player.getLookAngle().normalize();
        Player target = null;
        double best = 16.0;
        for (Player candidate : level.players()) {
            if (candidate == player) continue;
            Vec3 delta = candidate.getEyePosition().subtract(player.getEyePosition());
            double distance = delta.length();
            if (distance < best && distance > 0 && look.dot(delta.normalize()) > 0.94) {
                target = candidate;
                best = distance;
            }
        }
        if (target == null) {
            player.displayClientMessage(net.minecraft.network.chat.Component.literal("Наведи прицел на игрока в пределах 16 блоков."), true);
            return;
        }
        Vec3 behind = target.position().subtract(target.getLookAngle().normalize().scale(1.2));
        BlockPos pos = BlockPos.containing(behind.x, behind.y, behind.z);
        if (!level.getBlockState(pos).isAir() || !level.getBlockState(pos.above()).isAir()) return;
        player.teleportTo(behind.x, behind.y, behind.z);
        target.addEffect(new MobEffectInstance(MobEffects.DARKNESS, 3 * 20, 0));
        player.getCooldowns().addCooldown(this, 270 * 20);
        particles(level, behind, ParticleTypes.REVERSE_PORTAL, 45);
    }

    private void levitationPulse(Level level, Player player) {
        if (player.getCooldowns().isOnCooldown(this)) return;
        for (Player target : level.players()) {
            if (target != player && target.distanceTo(player) <= 5.0) {
                target.addEffect(new MobEffectInstance(MobEffects.LEVITATION, 10 * 20, 0));
            }
        }
        player.getCooldowns().addCooldown(this, 120 * 20);
        particles(level, player.position(), ParticleTypes.CLOUD, 55);
    }

    private void particles(Level level, Vec3 pos, net.minecraft.core.particles.ParticleOptions type, int count) {
        if (level instanceof ServerLevel serverLevel) {
            serverLevel.sendParticles(type, pos.x, pos.y + 1.0, pos.z, count, 1.0, 0.8, 1.0, 0.08);
        }
    }
}
