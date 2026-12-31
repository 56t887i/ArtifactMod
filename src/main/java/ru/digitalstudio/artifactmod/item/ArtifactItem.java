package ru.digitalstudio.artifactmod.item;

import java.util.List;
import java.util.concurrent.ThreadLocalRandom;

import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.item.Item;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.HitResult;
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

        if (isLegendaryArmor(artifactId)) {
            equipFromHand(player, hand, artifactId);
            return InteractionResult.SUCCESS;
        }

        activateHeldItem(level, player, hand, artifactId);
        return InteractionResult.SUCCESS;
    }

    private static boolean isLegendaryArmor(String id) {
        return id.equals("poseidon_crown") || id.equals("fallen_chestplate")
                || id.equals("void_leggings") || id.equals("zephyrion_boots");
    }

    private static void equipFromHand(Player player, InteractionHand hand, String id) {
        EquipmentSlot slot = switch (id) {
            case "poseidon_crown" -> EquipmentSlot.HEAD;
            case "fallen_chestplate" -> EquipmentSlot.CHEST;
            case "void_leggings" -> EquipmentSlot.LEGS;
            case "zephyrion_boots" -> EquipmentSlot.FEET;
            default -> null;
        };
        if (slot == null) return;

        ItemStack held = player.getItemInHand(hand);
        ItemStack previous = player.getItemBySlot(slot);
        player.setItemSlot(slot, held.copyWithCount(1));
        held.shrink(1);
        if (!previous.isEmpty() && !player.getInventory().add(previous)) {
            player.drop(previous, false);
        }
        player.displayClientMessage(net.minecraft.network.chat.Component.literal("Легендарная броня экипирована.")
                .withStyle(net.minecraft.ChatFormatting.GOLD), true);
    }

    private static void activateHeldItem(Level level, Player player, InteractionHand hand, String id) {
        switch (id) {
            case "edge_amulet" -> teleportForward(level, player, 10.0);
            case "rubicon" -> rubicon(player);
            case "lunchbox" -> useLunchbox(level, player, hand);
            default -> {
            }
        }
    }

    /**
     * Called only by the server after a dedicated client keybind packet has been validated.
     */
    public static void activateEquipped(Level level, Player player, String id) {
        switch (id) {
            case "poseidon_crown" -> poseidonPulse(level, player);
            case "fallen_chestplate" -> harvest(level, player);
            case "void_leggings" -> voidStrike(level, player);
            case "zephyrion_boots" -> levitationPulse(level, player);
            default -> {
            }
        }
    }

    private static void useLunchbox(Level level, Player player, InteractionHand hand) {
        ItemStack lunchbox = player.getItemInHand(hand);
        ItemStack otherHand = player.getItemInHand(hand == InteractionHand.MAIN_HAND
                ? InteractionHand.OFF_HAND : InteractionHand.MAIN_HAND);
        CompoundTag stored = lunchbox.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY).copyTag();
        String foodId = stored.getStringOr("food", "");
        int storedCount = stored.getIntOr("count", 0);

        // Sneak + use with an empty other hand retrieves the remaining food.
        if (player.isShiftKeyDown() && otherHand.isEmpty() && storedCount > 0) {
            Item storedItem = resolveStoredFood(foodId);
            if (storedItem == net.minecraft.world.item.Items.AIR) {
                player.displayClientMessage(net.minecraft.network.chat.Component.literal("Содержимое ланч-бокса повреждено."), true);
                return;
            }
            int left = storedCount;
            int maxStack = new ItemStack(storedItem).getMaxStackSize();
            while (left > 0) {
                int amount = Math.min(left, maxStack);
                ItemStack returned = new ItemStack(storedItem, amount);
                if (!player.getInventory().add(returned)) player.drop(returned, false);
                left -= amount;
            }
            CustomData.update(DataComponents.CUSTOM_DATA, lunchbox, tag -> {
                tag.remove("food");
                tag.remove("count");
            });
            player.getInventory().setChanged();
            player.displayClientMessage(net.minecraft.network.chat.Component.literal(
                    "Из ланч-бокса извлечено " + storedCount + " шт. еды."), true);
            return;
        }

        // Sneak + use with food in the other hand deposits food into the box.
        if (player.isShiftKeyDown() && otherHand.has(DataComponents.FOOD)) {
            tryStoreFood(player, hand, hand == InteractionHand.MAIN_HAND
                    ? InteractionHand.OFF_HAND : InteractionHand.MAIN_HAND);
            return;
        }

        if (player.getCooldowns().isOnCooldown(new ItemStack(ModItems.LUNCHBOX))) return;
        if (foodId.isEmpty() || storedCount < 3) {
            player.displayClientMessage(net.minecraft.network.chat.Component.literal(
                    "В ланч-боксе должно быть минимум 3 единицы еды. Зажми Shift и ПКМ с едой во второй руке, чтобы положить её внутрь."), true);
            return;
        }

        ItemStack sample = new ItemStack(resolveStoredFood(foodId));
        FoodProperties food = sample.get(DataComponents.FOOD);
        if (food == null || sample.isEmpty()) {
            player.displayClientMessage(net.minecraft.network.chat.Component.literal("Содержимое ланч-бокса повреждено."), true);
            return;
        }

        if (!player.getFoodData().needsFood() && !food.canAlwaysEat()) {
            player.displayClientMessage(net.minecraft.network.chat.Component.literal("Ты не голоден."), true);
            return;
        }
        int eaten = 0;
        for (int i = 0; i < 3; i++) {
            if (!player.getFoodData().needsFood() && !food.canAlwaysEat()) break;
            ItemStack bite = sample.copy();
            ItemStack remainderStack = bite.finishUsingItem(level, player);
            if (!remainderStack.isEmpty() && !player.getInventory().add(remainderStack)) {
                player.drop(remainderStack, false);
            }
            eaten++;
        }
        if (eaten == 0) return;
        int remaining = storedCount - eaten;
        CustomData.update(DataComponents.CUSTOM_DATA, lunchbox, tag -> {
            tag.putInt("count", remaining);
            if (remaining <= 0) tag.remove("food");
        });
        player.getInventory().setChanged();
        player.getCooldowns().addCooldown(new ItemStack(ModItems.LUNCHBOX), 20 * 20);
        player.displayClientMessage(net.minecraft.network.chat.Component.literal(
                "Ланч-бокс: съедено " + eaten + " шт. Осталось: " + remaining), true);
    }

    private static Item resolveStoredFood(String foodId) {
        if (foodId == null || foodId.isBlank()) return net.minecraft.world.item.Items.AIR;
        try {
            Item item = BuiltInRegistries.ITEM.getValue(Identifier.parse(foodId));
            return item == null ? net.minecraft.world.item.Items.AIR : item;
        } catch (IllegalArgumentException exception) {
            return net.minecraft.world.item.Items.AIR;
        }
    }

    public static boolean tryStoreFood(Player player, InteractionHand lunchboxHand, InteractionHand foodHand) {
        ItemStack lunchbox = player.getItemInHand(lunchboxHand);
        ItemStack food = player.getItemInHand(foodHand);
        if (!lunchbox.is(ModItems.LUNCHBOX) || !food.has(DataComponents.FOOD)) return false;

        CompoundTag stored = lunchbox.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY).copyTag();
        String foodId = stored.getStringOr("food", "");
        int storedCount = Math.max(0, stored.getIntOr("count", 0));
        String incomingId = BuiltInRegistries.ITEM.getKey(food.getItem()).toString();
        if (!foodId.isEmpty() && !foodId.equals(incomingId)) {
            player.displayClientMessage(net.minecraft.network.chat.Component.literal(
                    "В ланч-боксе уже хранится другой вид еды. Сначала опустоши его."), true);
            return true;
        }

        int moved = Math.min(Math.max(0, 64 - storedCount), food.getCount());
        if (moved <= 0) {
            player.displayClientMessage(net.minecraft.network.chat.Component.literal("Ланч-бокс заполнен."), true);
            return true;
        }

        String foodName = food.getHoverName().getString();
        food.shrink(moved);
        int newCount = storedCount + moved;
        CustomData.update(DataComponents.CUSTOM_DATA, lunchbox, tag -> {
            tag.putString("food", incomingId);
            tag.putInt("count", newCount);
        });
        player.getInventory().setChanged();
        player.displayClientMessage(net.minecraft.network.chat.Component.literal(
                "В ланч-боксе: " + foodName + " ×" + newCount), true);
        return true;
    }

    private static void teleportForward(Level level, Player player, double distance) {
        if (player.getCooldowns().isOnCooldown(new ItemStack(ModItems.EDGE_AMULET))) return;
        Vec3 eye = player.getEyePosition();
        Vec3 direction = player.getLookAngle().normalize();
        var obstruction = level.clip(new ClipContext(eye, eye.add(direction.scale(distance)),
                ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, player));
        double maxDistance = distance;
        if (obstruction.getType() != HitResult.Type.MISS) {
            maxDistance = Math.min(distance, eye.distanceTo(obstruction.getLocation()) - 0.75);
        }
        for (double d = maxDistance; d >= 1.0; d -= 0.25) {
            Vec3 projected = eye.add(direction.scale(d));
            Vec3 safe = findSafePosition(level, player, projected.x, projected.y, projected.z, 3, 8);
            if (safe == null) continue;
            player.teleportTo(safe.x, safe.y, safe.z);
            player.getCooldowns().addCooldown(new ItemStack(ModItems.EDGE_AMULET), 60 * 20);
            particles(level, safe, ParticleTypes.PORTAL, 35);
            return;
        }
        player.displayClientMessage(net.minecraft.network.chat.Component.literal("В направлении взгляда нет безопасного места для телепортации."), true);
    }

    private static Vec3 findSafePosition(Level level, Player player, double x, double referenceY, double z,
                                         int searchUp, int searchDown) {
        for (int dy = searchUp; dy >= -searchDown; dy--) {
            BlockPos feet = BlockPos.containing(x, referenceY + dy, z);
            var floor = level.getBlockState(feet.below());
            var feetState = level.getBlockState(feet);
            var headState = level.getBlockState(feet.above());
            if (!floor.blocksMotion() || !floor.getFluidState().isEmpty()
                    || !feetState.getFluidState().isEmpty() || !headState.getFluidState().isEmpty()) continue;
            if (isDangerousLandingBlock(floor) || isDangerousLandingBlock(feetState)
                    || isDangerousLandingBlock(headState)) continue;
            Vec3 destination = new Vec3(x, feet.getY(), z);
            var movedBox = player.getBoundingBox().move(destination.subtract(player.position()));
            if (level.noCollision(player, movedBox)) return destination;
        }
        return null;
    }

    private static boolean isDangerousLandingBlock(net.minecraft.world.level.block.state.BlockState state) {
        return state.is(net.minecraft.world.level.block.Blocks.MAGMA_BLOCK)
                || state.is(net.minecraft.world.level.block.Blocks.CACTUS)
                || state.is(net.minecraft.world.level.block.Blocks.CAMPFIRE)
                || state.is(net.minecraft.world.level.block.Blocks.SOUL_CAMPFIRE)
                || state.is(net.minecraft.world.level.block.Blocks.FIRE)
                || state.is(net.minecraft.world.level.block.Blocks.SOUL_FIRE)
                || state.is(net.minecraft.world.level.block.Blocks.SWEET_BERRY_BUSH)
                || state.is(net.minecraft.world.level.block.Blocks.WITHER_ROSE)
                || state.is(net.minecraft.world.level.block.Blocks.POWDER_SNOW);
    }

    private static void rubicon(Player player) {
        if (player.getCooldowns().isOnCooldown(new ItemStack(ModItems.RUBICON))) return;
        List<MobEffectInstance> effects = List.of(
                new MobEffectInstance(MobEffects.STRENGTH, 15 * 20, 1),
                new MobEffectInstance(MobEffects.REGENERATION, 15 * 20, 1),
                new MobEffectInstance(MobEffects.FIRE_RESISTANCE, 15 * 20, 1),
                new MobEffectInstance(MobEffects.SPEED, 15 * 20, 1)
        );
        player.addEffect(effects.get(ThreadLocalRandom.current().nextInt(effects.size())));
        player.getCooldowns().addCooldown(new ItemStack(ModItems.RUBICON), 45 * 20);
    }

    private static void poseidonPulse(Level level, Player player) {
        if (player.getCooldowns().isOnCooldown(new ItemStack(ModItems.POSEIDON_CROWN))) return;
        ArtifactEvents.startPoseidonPulse(player);
        player.getCooldowns().addCooldown(new ItemStack(ModItems.POSEIDON_CROWN), 100 * 20);
        particles(level, player.position(), ParticleTypes.BUBBLE, 50);
    }

    private static void harvest(Level level, Player player) {
        if (player.getCooldowns().isOnCooldown(new ItemStack(ModItems.FALLEN_CHESTPLATE))) return;
        int hit = 0;
        for (LivingEntity target : level.getEntitiesOfClass(LivingEntity.class,
                player.getBoundingBox().inflate(5.0), entity -> entity != player && entity.isAlive())) {
            if (target.distanceTo(player) <= 5.0) {
                target.hurt(level.damageSources().magic(), 10.0F);
                hit++;
            }
        }
        if (hit > 0) player.heal(hit * 2.0F);
        player.getCooldowns().addCooldown(new ItemStack(ModItems.FALLEN_CHESTPLATE), 290 * 20);
        particles(level, player.position(), ParticleTypes.SOUL, 65);
    }

    private static void voidStrike(Level level, Player player) {
        if (player.getCooldowns().isOnCooldown(new ItemStack(ModItems.VOID_LEGGINGS))) return;
        Vec3 look = player.getLookAngle().normalize();
        LivingEntity target = null;
        double best = 16.0;
        for (LivingEntity candidate : level.getEntitiesOfClass(LivingEntity.class,
                player.getBoundingBox().inflate(16.0), entity -> entity != player && entity.isAlive())) {
            Vec3 delta = candidate.getEyePosition().subtract(player.getEyePosition());
            double distance = delta.length();
            if (distance < best && distance > 0.0 && look.dot(delta.normalize()) > 0.94
                    && player.hasLineOfSight(candidate)) {
                target = candidate;
                best = distance;
            }
        }
        if (target == null) {
            player.displayClientMessage(net.minecraft.network.chat.Component.literal("Наведи прицел на игрока или моба в пределах 16 блоков."), true);
            return;
        }
        Vec3 behind = target.position().subtract(target.getLookAngle().normalize().scale(1.2));
        Vec3 safe = findSafePosition(level, player, behind.x, behind.y, behind.z, 2, 3);
        if (safe == null) {
            player.displayClientMessage(net.minecraft.network.chat.Component.literal("За целью нет безопасного места."), true);
            return;
        }
        player.teleportTo(safe.x, safe.y, safe.z);
        target.addEffect(new MobEffectInstance(MobEffects.DARKNESS, 3 * 20, 0));
        player.getCooldowns().addCooldown(new ItemStack(ModItems.VOID_LEGGINGS), 270 * 20);
        particles(level, safe, ParticleTypes.REVERSE_PORTAL, 45);
    }

    private static void levitationPulse(Level level, Player player) {
        if (player.getCooldowns().isOnCooldown(new ItemStack(ModItems.ZEPHYRION_BOOTS))) return;
        for (LivingEntity target : level.getEntitiesOfClass(LivingEntity.class,
                player.getBoundingBox().inflate(5.0), entity -> entity != player && entity.isAlive())) {
            if (target.distanceTo(player) <= 5.0) {
                target.addEffect(new MobEffectInstance(MobEffects.LEVITATION, 10 * 20, 0));
            }
        }
        player.getCooldowns().addCooldown(new ItemStack(ModItems.ZEPHYRION_BOOTS), 120 * 20);
        particles(level, player.position(), ParticleTypes.CLOUD, 55);
    }

    private static void particles(Level level, Vec3 pos, net.minecraft.core.particles.ParticleOptions type, int count) {
        if (level instanceof ServerLevel serverLevel) {
            serverLevel.sendParticles(type, pos.x, pos.y + 1.0, pos.z, count, 1.0, 0.8, 1.0, 0.08);
        }
    }
}
