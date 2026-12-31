package ru.digitalstudio.artifactmod.event;

import java.util.Map;
import java.util.HashSet;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

import net.fabricmc.fabric.api.entity.event.v1.ServerPlayerEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.event.player.UseItemCallback;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.resources.Identifier;
import net.minecraft.tags.BlockTags;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.Creeper;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.gamerules.GameRules;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import ru.digitalstudio.artifactmod.ArtifactMod;
import ru.digitalstudio.artifactmod.block.LegendaryRitualData;
import ru.digitalstudio.artifactmod.block.PedestalBlock;
import ru.digitalstudio.artifactmod.item.ArtifactItem;
import ru.digitalstudio.artifactmod.item.ModItems;

public final class ArtifactEvents {
    private static final Map<UUID, Long> POSEIDON_PULSES = new ConcurrentHashMap<>();
    private static final Map<UUID, Long> VOID_DEFENSE_COOLDOWNS = new ConcurrentHashMap<>();
    private static int duplicateScanCounter = 0;
    private ArtifactEvents() {}

    public static void startPoseidonPulse(Player player) {
        POSEIDON_PULSES.put(player.getUUID(), player.level().getGameTime());
    }

    public static void initialize() {
        ServerTickEvents.END_SERVER_TICK.register(server -> {
            if (++duplicateScanCounter >= 20) {
                duplicateScanCounter = 0;
                validateLegendaryCopies(server);
            }
        });
        ServerTickEvents.END_WORLD_TICK.register(world -> {
            long now = world.getGameTime();
            // Refresh long-duration passive effects once per second for every living wearer, including mobs.
            if (now % 20L == 0L) {
                for (Entity entity : world.getAllEntities()) {
                    if (!(entity instanceof LivingEntity wearer) || !wearer.isAlive()) continue;
                    if (wearer.getItemBySlot(EquipmentSlot.HEAD).is(ModItems.POSEIDON_CROWN)) {
                        wearer.addEffect(new MobEffectInstance(MobEffects.WATER_BREATHING, 260, 0, true, false));
                        wearer.addEffect(new MobEffectInstance(MobEffects.NIGHT_VISION, 260, 0, true, false));
                    }
                    if (wearer.getItemBySlot(EquipmentSlot.FEET).is(ModItems.ZEPHYRION_BOOTS)) {
                        wearer.addEffect(new MobEffectInstance(MobEffects.SPEED, 260, 1, true, false));
                    }
                }
            }
            for (ServerPlayer player : world.players()) {
                if (world.dimension() == Level.OVERWORLD && hasItem(player, ModItems.MONSTER_AMULET)) {
                    for (Mob mob : world.getEntitiesOfClass(Mob.class, player.getBoundingBox().inflate(24))) {
                        if (mob.getTarget() == player) {
                            mob.setTarget(null);
                            if (mob instanceof Creeper creeper) creeper.setSwellDir(-1);
                        }
                    }
                }
                if (now % 20L == 0L && hasItem(player, ModItems.FERTILITY_AMULET)) {
                    accelerateNearbyPlants(world, player);
                }

                Long started = POSEIDON_PULSES.get(player.getUUID());
                if (started != null) {
                    long elapsed = now - started;
                    if (elapsed >= 200L) {
                        POSEIDON_PULSES.remove(player.getUUID());
                    } else if (elapsed % 20L == 0L) {
                        for (LivingEntity target : world.getEntitiesOfClass(LivingEntity.class,
                                player.getBoundingBox().inflate(5.0), entity -> entity != player && entity.isAlive())) {
                            if (target.distanceTo(player) <= 5.0) {
                                target.hurt(world.damageSources().drown(), 2.0F);
                            }
                        }
                    }
                }
            }
            tickPedestalRitualEffects(world);
        });

        UseItemCallback.EVENT.register((player, world, hand) -> {
            ItemStack held = player.getItemInHand(hand);
            InteractionHand otherHand = hand == InteractionHand.MAIN_HAND
                    ? InteractionHand.OFF_HAND : InteractionHand.MAIN_HAND;
            ItemStack otherStack = player.getItemInHand(otherHand);

            if (player.isShiftKeyDown()) {
                if (held.is(ModItems.LUNCHBOX) && otherStack.has(DataComponents.FOOD)) {
                    if (world.isClientSide()) return InteractionResult.SUCCESS;
                    ArtifactItem.tryStoreFood(player, hand, otherHand);
                    return InteractionResult.SUCCESS;
                }
                if (held.has(DataComponents.FOOD) && otherStack.is(ModItems.LUNCHBOX)) {
                    if (world.isClientSide()) return InteractionResult.SUCCESS;
                    ArtifactItem.tryStoreFood(player, otherHand, hand);
                    return InteractionResult.SUCCESS;
                }
            }

            // Feed a golden apple to the Fallen Chestplate in the offhand,
            // or sneak-use while it is equipped in the chest slot.
            if (held.is(Items.GOLDEN_APPLE) && !player.isSpectator()) {
                boolean chestplateInOtherHand = player.getItemInHand(otherHand).is(ModItems.FALLEN_CHESTPLATE);
                boolean chestplateEquipped = player.getItemBySlot(EquipmentSlot.CHEST).is(ModItems.FALLEN_CHESTPLATE);
                if (chestplateInOtherHand || chestplateEquipped) {
                    if (world.isClientSide()) return InteractionResult.SUCCESS;

                    held.shrink(1);
                    player.getInventory().setChanged();
                    if (world.getServer() != null) {
                        LegendaryRitualData data = LegendaryRitualData.get(world.getServer());
                        String key = "fallen_apples:" + player.getUUID();
                        int fed = parseInt(data.getValue(key));
                        fed++;
                        data.putValue(key, Integer.toString(fed));
                        if (fed % 8 == 0) {
                            applyFallenHealthBonus(player, fed / 8.0);
                            player.heal(1.0F);
                            player.displayClientMessage(
                                    net.minecraft.network.chat.Component.literal(
                                            "Кираса Падшего усилилась: +0,5 сердца к максимальному здоровью.")
                                            .withStyle(ChatFormatting.GOLD), false);
                        } else {
                            player.displayClientMessage(
                                    net.minecraft.network.chat.Component.literal(
                                            "Кираса поглотила золотое яблоко: " + (fed % 8) + "/8")
                                            .withStyle(ChatFormatting.YELLOW), true);
                        }
                    }
                    return InteractionResult.SUCCESS;
                }
            }

            return InteractionResult.PASS;
        });

        ServerPlayConnectionEvents.JOIN.register((handler, sender, server) ->
                restoreFallenHealthBonus(handler.player));
        ServerPlayerEvents.AFTER_RESPAWN.register((oldPlayer, newPlayer, alive) ->
                restoreFallenHealthBonus(newPlayer));

        ServerLivingEntityEvents.AFTER_DEATH.register((entity, damageSource) -> {
            if (!(entity instanceof ServerPlayer player)
                    || !(player.level() instanceof net.minecraft.server.level.ServerLevel serverLevel)
                    || !serverLevel.getGameRules().get(GameRules.KEEP_INVENTORY)) return;
            for (EquipmentSlot slot : new EquipmentSlot[]{EquipmentSlot.HEAD, EquipmentSlot.CHEST,
                    EquipmentSlot.LEGS, EquipmentSlot.FEET}) {
                ItemStack worn = player.getItemBySlot(slot);
                if (isLegendaryArmor(worn)) {
                    player.drop(worn.copy(), false);
                    player.setItemSlot(slot, ItemStack.EMPTY);
                }
            }
        });

        ServerLivingEntityEvents.ALLOW_DAMAGE.register((victim, source, amount) -> {
            if (victim.level().isClientSide()) return true;
            Entity sourceEntity = source.getEntity();
            if (!(sourceEntity instanceof LivingEntity attacker) || attacker == victim) return true;

            if (victim instanceof Player playerVictim
                    && victim.level().dimension() == Level.OVERWORLD
                    && hasItem(playerVictim, ModItems.MONSTER_AMULET)
                    && !playerVictim.getCooldowns().isOnCooldown(new ItemStack(ModItems.MONSTER_AMULET))) {
                int roll = victim.level().getRandom().nextInt(3);
                attacker.addEffect(new MobEffectInstance(
                        roll == 0 ? MobEffects.WEAKNESS : roll == 1 ? MobEffects.NAUSEA : MobEffects.HUNGER,
                        8 * 20, 0));
                playerVictim.getCooldowns().addCooldown(new ItemStack(ModItems.MONSTER_AMULET), 60 * 20);
            }

            // Players use the visible item cooldown; mobs use an entity UUID cooldown.
            if (victim instanceof Player playerVictim
                    && playerVictim.getItemBySlot(EquipmentSlot.LEGS).is(ModItems.VOID_LEGGINGS)) {
                if (!playerVictim.getCooldowns().isOnCooldown(new ItemStack(ModItems.VOID_LEGGINGS))
                        && teleportAttackerSafely(victim.level(), playerVictim, attacker)) {
                    playerVictim.getCooldowns().addCooldown(new ItemStack(ModItems.VOID_LEGGINGS), 60 * 20);
                }
            } else if (victim instanceof LivingEntity wearer
                    && wearer.getItemBySlot(EquipmentSlot.LEGS).is(ModItems.VOID_LEGGINGS)) {
                long now = victim.level().getGameTime();
                long nextUse = VOID_DEFENSE_COOLDOWNS.getOrDefault(wearer.getUUID(), 0L);
                if (now >= nextUse && teleportAttackerSafely(victim.level(), wearer, attacker)) {
                    VOID_DEFENSE_COOLDOWNS.put(wearer.getUUID(), now + 60L * 20L);
                }
            }
            return true;
        });
    }


    private static boolean teleportAttackerSafely(net.minecraft.world.level.Level world, LivingEntity victim, Entity attacker) {
        for (int attempt = 0; attempt < 16; attempt++) {
            double angle = world.random.nextDouble() * Math.PI * 2.0;
            double radius = 3.0 + world.random.nextDouble() * 7.0;
            double x = victim.getX() + Math.cos(angle) * radius;
            double z = victim.getZ() + Math.sin(angle) * radius;
            for (int dy = 2; dy >= -2; dy--) {
                BlockPos feet = BlockPos.containing(x, victim.getY() + dy, z);
                BlockState floor = world.getBlockState(feet.below());
                BlockState feetState = world.getBlockState(feet);
                BlockState headState = world.getBlockState(feet.above());
                if (!floor.blocksMotion() || !floor.getFluidState().isEmpty()
                        || !feetState.getFluidState().isEmpty() || !headState.getFluidState().isEmpty()) continue;
                if (!world.isInWorldBounds(feet) || !world.getWorldBorder().isWithinBounds(feet)
                        || isDangerousTeleportBlock(floor) || isDangerousTeleportBlock(feetState)
                        || isDangerousTeleportBlock(headState)) continue;
                net.minecraft.world.phys.Vec3 destination =
                        new net.minecraft.world.phys.Vec3(x, feet.getY(), z);
                net.minecraft.world.phys.AABB movedBox =
                        attacker.getBoundingBox().move(destination.subtract(attacker.position()));
                if (world.noCollision(attacker, movedBox)) {
                    attacker.teleportTo(x, feet.getY(), z);
                    return true;
                }
            }
        }
        return false;
    }


    private static boolean isDangerousTeleportBlock(BlockState state) {
        return state.is(Blocks.MAGMA_BLOCK) || state.is(Blocks.CACTUS)
                || state.is(Blocks.CAMPFIRE) || state.is(Blocks.SOUL_CAMPFIRE)
                || state.is(Blocks.FIRE) || state.is(Blocks.SOUL_FIRE)
                || state.is(Blocks.SWEET_BERRY_BUSH) || state.is(Blocks.WITHER_ROSE)
                || state.is(Blocks.POWDER_SNOW);
    }

    private static void tickPedestalRitualEffects(net.minecraft.server.level.ServerLevel world) {
        if (world.getGameTime() % 10L != 0L || world.getServer() == null) return;
        LegendaryRitualData data = LegendaryRitualData.get(world.getServer());
        String[] artifactIds = {"poseidon_crown", "fallen_chestplate", "void_leggings", "zephyrion_boots"};
        for (String artifactId : artifactIds) {
            String ritual = data.getValue("ritual:" + artifactId);
            if (ritual == null) continue;
            String[] parts = ritual.split("\\|", -1);
            if (parts.length < 7 || !world.dimension().identifier().toString().equals(parts[3])) continue;
            long startedAt;
            int x, y, z;
            try {
                startedAt = Long.parseLong(parts[1]);
                x = Integer.parseInt(parts[4]);
                y = Integer.parseInt(parts[5]);
                z = Integer.parseInt(parts[6]);
            } catch (NumberFormatException ignored) {
                continue;
            }
            BlockPos pos = new BlockPos(x, y, z);
            if (!world.hasChunkAt(pos)) continue;
            if (!(world.getBlockState(pos).getBlock() instanceof PedestalBlock pedestal)
                    || !pedestal.getArtifactId().equals(artifactId)) continue;

            long elapsed = Math.max(0L, System.currentTimeMillis() - startedAt);
            int stage = (int) Math.min(5L, elapsed / 60_000L);
            pedestal.updateRitualProgress(world, pos, stage);
            if (stage >= 5) {
                world.sendParticles(ParticleTypes.TOTEM_OF_UNDYING,
                        x + 0.5, y + 1.5, z + 0.5, 3, 0.35, 0.4, 0.35, 0.02);
            } else {
                world.sendParticles(ParticleTypes.END_ROD,
                        x + 0.5, y + 1.5, z + 0.5, 2, 0.25, 0.35, 0.25, 0.01);
                if (world.getGameTime() % 40L == 0L) {
                    world.sendParticles(ParticleTypes.PORTAL,
                            x + 0.5, y + 1.5, z + 0.5, 5, 0.4, 0.5, 0.4, 0.03);
                }
            }
        }
    }


    private static void validateLegendaryCopies(net.minecraft.server.MinecraftServer server) {
        LegendaryRitualData data = LegendaryRitualData.get(server);
        Set<String> seenSerials = new HashSet<>();
        for (ServerPlayer player : server.getPlayerList().getPlayers()) {
            for (int slot = 0; slot < player.getInventory().getContainerSize(); slot++) {
                ItemStack stack = player.getInventory().getItem(slot);
                String artifactId = legendaryArtifactId(stack);
                if (artifactId == null) continue;
                String expectedSerial = data.getValue("issued:" + artifactId);
                if (expectedSerial == null) continue; // Items created outside the pedestal system are not registered.
                String serial = stack.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY)
                        .copyTag().getStringOr("artifactmod_serial", "");
                if (!expectedSerial.equals(serial) || !seenSerials.add(serial)) {
                    stack.shrink(stack.getCount());
                    player.getInventory().setChanged();
                    player.displayClientMessage(
                            net.minecraft.network.chat.Component.literal(
                                    "Обнаружена копия уникального артефакта. Дубликат удалён.")
                                    .withStyle(ChatFormatting.RED), true);
                } else if (stack.getCount() > 1) {
                    stack.setCount(1);
                    player.getInventory().setChanged();
                }
            }
        }

        // Validate loaded dropped items too; containers in unloaded chunks are intentionally untouched.
        for (net.minecraft.server.level.ServerLevel level : server.getAllLevels()) {
            for (Entity entity : level.getAllEntities()) {
                if (!(entity instanceof net.minecraft.world.entity.item.ItemEntity itemEntity)) continue;
                ItemStack stack = itemEntity.getItem();
                String artifactId = legendaryArtifactId(stack);
                if (artifactId == null) continue;
                String expectedSerial = data.getValue("issued:" + artifactId);
                if (expectedSerial == null) continue;
                String serial = stack.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY)
                        .copyTag().getStringOr("artifactmod_serial", "");
                if (!expectedSerial.equals(serial) || !seenSerials.add(serial)) {
                    itemEntity.discard();
                } else if (stack.getCount() > 1) {
                    stack.setCount(1);
                }
            }
        }
    }

    private static String legendaryArtifactId(ItemStack stack) {
        if (stack.is(ModItems.POSEIDON_CROWN)) return "poseidon_crown";
        if (stack.is(ModItems.FALLEN_CHESTPLATE)) return "fallen_chestplate";
        if (stack.is(ModItems.VOID_LEGGINGS)) return "void_leggings";
        if (stack.is(ModItems.ZEPHYRION_BOOTS)) return "zephyrion_boots";
        return null;
    }

    private static boolean isLegendaryArmor(ItemStack stack) {
        return stack.is(ModItems.POSEIDON_CROWN) || stack.is(ModItems.FALLEN_CHESTPLATE)
                || stack.is(ModItems.VOID_LEGGINGS) || stack.is(ModItems.ZEPHYRION_BOOTS);
    }

    private static String equippedLegendaryId(Player player) {
        if (player.getItemBySlot(EquipmentSlot.HEAD).is(ModItems.POSEIDON_CROWN)) return "poseidon_crown";
        if (player.getItemBySlot(EquipmentSlot.CHEST).is(ModItems.FALLEN_CHESTPLATE)) return "fallen_chestplate";
        if (player.getItemBySlot(EquipmentSlot.LEGS).is(ModItems.VOID_LEGGINGS)) return "void_leggings";
        if (player.getItemBySlot(EquipmentSlot.FEET).is(ModItems.ZEPHYRION_BOOTS)) return "zephyrion_boots";
        return null;
    }

    private static int parseInt(String value) {
        if (value == null) return 0;
        try {
            return Math.max(0, Integer.parseInt(value));
        } catch (NumberFormatException ignored) {
            return 0;
        }
    }

    private static void restoreFallenHealthBonus(ServerPlayer player) {
        if (player.level().getServer() == null) return;
        LegendaryRitualData data = LegendaryRitualData.get(player.level().getServer());
        int fed = parseInt(data.getValue("fallen_apples:" + player.getUUID()));
        applyFallenHealthBonus(player, fed / 8.0);
    }

    private static void applyFallenHealthBonus(Player player, double bonus) {
        AttributeInstance maxHealth = player.getAttribute(Attributes.MAX_HEALTH);
        if (maxHealth == null) return;
        Identifier modifierId = Identifier.fromNamespaceAndPath(ArtifactMod.MOD_ID, "fallen_chestplate_health");
        maxHealth.removeModifier(modifierId);
        if (bonus > 0.0) {
            maxHealth.addPermanentModifier(new AttributeModifier(
                    modifierId, bonus, AttributeModifier.Operation.ADD_VALUE));
        }
    }

    private static void accelerateNearbyPlants(net.minecraft.server.level.ServerLevel world, Player player) {
        int randomTickSpeed = world.getGameRules().get(GameRules.RANDOM_TICK_SPEED);
        if (randomTickSpeed <= 0) return;
        float extraChancePerBlock = Math.min(1.0F, randomTickSpeed * 20.0F / 4096.0F * 0.5F);
        BlockPos center = BlockPos.containing(player.getX(), player.getY(), player.getZ());
        RandomSource random = world.getRandom();
        for (int dx = -10; dx <= 10; dx++) {
            for (int dy = -10; dy <= 10; dy++) {
                for (int dz = -10; dz <= 10; dz++) {
                    if (dx * dx + dy * dy + dz * dz > 100) continue;
                    BlockPos pos = center.offset(dx, dy, dz);
                    if (!world.hasChunkAt(pos)) continue;
                    BlockState state = world.getBlockState(pos);
                    if (state.isRandomlyTicking() && isFertilityPlant(state)
                            && random.nextFloat() < extraChancePerBlock) {
                        state.randomTick(world, pos, random);
                    }
                }
            }
        }
    }

    private static boolean isFertilityPlant(BlockState state) {
        return state.is(BlockTags.CROPS)
                || state.is(BlockTags.SAPLINGS)
                || state.is(BlockTags.CAVE_VINES)
                || state.is(Blocks.CACTUS)
                || state.is(Blocks.SUGAR_CANE)
                || state.is(Blocks.BAMBOO)
                || state.is(Blocks.KELP)
                || state.is(Blocks.KELP_PLANT)
                || state.is(Blocks.SWEET_BERRY_BUSH)
                || state.is(Blocks.COCOA)
                || state.is(Blocks.NETHER_WART)
                || state.is(Blocks.BROWN_MUSHROOM)
                || state.is(Blocks.RED_MUSHROOM)
                || state.is(Blocks.TWISTING_VINES)
                || state.is(Blocks.TWISTING_VINES_PLANT)
                || state.is(Blocks.WEEPING_VINES)
                || state.is(Blocks.WEEPING_VINES_PLANT)
                || state.is(Blocks.MANGROVE_PROPAGULE)
                || state.is(Blocks.PITCHER_CROP)
                || state.is(Blocks.TORCHFLOWER_CROP);
    }

    public static boolean hasItem(Player player, Item item) {
        for (int i = 0; i < player.getInventory().getContainerSize(); i++) {
            if (player.getInventory().getItem(i).is(item)) return true;
        }
        return false;
    }
}
