package ru.digitalstudio.artifactmod.block;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.EntityType;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Display;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.SlotAccess;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;

import net.minecraft.world.entity.Display.ItemDisplay;
import ru.digitalstudio.artifactmod.item.ModItems;

/**
 * One dedicated, GUI-less legendary crafting pedestal.
 */
public final class PedestalBlock extends Block {
    private static final long CRAFT_TIME_MS = 5L * 60L * 1000L;

    private final String artifactId;
    private final String displayName;
    private final List<Requirement> requirements;

    public PedestalBlock(Properties properties, String artifactId, String displayName,
                         List<Requirement> requirements) {
        super(properties);
        this.artifactId = artifactId;
        this.displayName = displayName;
        this.requirements = List.copyOf(requirements);
    }

    @Override
    public void onPlace(BlockState state, Level level, BlockPos pos, BlockState oldState, boolean movedByPiston) {
        super.onPlace(state, level, pos, oldState, movedByPiston);
        if (level.isClientSide() || oldState.is(this)) return;
        spawnFloatingArtifact(level, pos);
    }

    @Override
    public void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean movedByPiston) {
        if (!level.isClientSide() && !state.is(newState.getBlock())) {
            String tag = displayTag(pos);
            for (ItemDisplay display : level.getEntitiesOfClass(ItemDisplay.class,
                    new AABB(pos).inflate(2.0), entity -> entity.getTags().contains(tag))) {
                display.discard();
            }
        }
        super.onRemove(state, level, pos, newState, movedByPiston);
    }

    private void spawnFloatingArtifact(Level level, BlockPos pos) {
        Item artifact = ModItems.byId(artifactId);
        if (artifact == null) return;

        ItemDisplay display = new ItemDisplay(EntityType.ITEM_DISPLAY, level);
        display.setPos(pos.getX() + 0.5, pos.getY() + 1.45, pos.getZ() + 0.5);
        display.setNoGravity(true);
        display.setInvulnerable(true);
        display.setSilent(true);
        display.addTag("artifactmod_pedestal_display");
        display.addTag(displayTag(pos));
        SlotAccess slot = display.getSlot(0);
        slot.set(new ItemStack(artifact));
        level.addFreshEntity(display);
    }

    private String displayTag(BlockPos pos) {
        return "artifactmod_pedestal_" + artifactId + "_" + pos.getX() + "_" + pos.getY() + "_" + pos.getZ();
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos,
                                                Player player, BlockHitResult hit) {
        return interact(level, pos, player);
    }

    @Override
    protected InteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos,
                                          Player player, net.minecraft.world.InteractionHand hand,
                                          BlockHitResult hit) {
        return interact(level, pos, player);
    }

    private InteractionResult interact(Level level, BlockPos pos, Player player) {
        if (level.isClientSide()) return InteractionResult.SUCCESS;
        if (player.isSpectator() || level.getServer() == null) return InteractionResult.CONSUME;

        MinecraftServer server = level.getServer();
        LegendaryRitualData data = LegendaryRitualData.get(server);
        String claimedKey = "claimed:" + artifactId;
        String ritualKey = "ritual:" + artifactId;

        if ("true".equals(data.getValue(claimedKey))) {
            updateHologramLine(level, pos, 0, Component.literal("Уже создано: " + displayName).withStyle(ChatFormatting.RED));
            player.displayClientMessage(Component.literal(displayName + " уже создан. Второго экземпляра не будет.")
                    .withStyle(ChatFormatting.RED), true);
            return InteractionResult.CONSUME;
        }

        String ritual = data.getValue(ritualKey);
        if (ritual != null) {
            String[] parts = ritual.split("\\|", -1);
            if (parts.length < 3) {
                data.removeValue(ritualKey);
                return InteractionResult.CONSUME;
            }
            long startedAt;
            try {
                startedAt = Long.parseLong(parts[1]);
            } catch (NumberFormatException exception) {
                player.displayClientMessage(Component.literal("Ошибка данных ритуала. Обратитесь к администратору.")
                        .withStyle(ChatFormatting.RED), true);
                return InteractionResult.CONSUME;
            }
            long remaining = CRAFT_TIME_MS - (System.currentTimeMillis() - startedAt);
            if (remaining > 0) {
                long seconds = (remaining + 999L) / 1000L;
                updateHologramLine(level, pos, 0, Component.literal("Создаётся: " + displayName
                        + " (" + (seconds / 60) + ":" + String.format("%02d", seconds % 60) + ")")
                        .withStyle(ChatFormatting.GOLD));
                player.displayClientMessage(Component.literal("Создание " + displayName + ": осталось "
                        + (seconds / 60) + " мин. " + (seconds % 60) + " сек.")
                        .withStyle(ChatFormatting.YELLOW), true);
                return InteractionResult.CONSUME;
            }

            Item artifact = ModItems.byId(artifactId);
            if (artifact == null) {
                player.displayClientMessage(Component.literal("Предмет не зарегистрирован: " + artifactId)
                        .withStyle(ChatFormatting.RED), true);
                return InteractionResult.CONSUME;
            }

            // Claim is persisted before delivery: a full inventory or disconnect cannot create a second copy.
            data.putValue(claimedKey, "true");
            data.removeValue(ritualKey);
            updateHologramLine(level, pos, 0, Component.literal("Создано: " + displayName).withStyle(ChatFormatting.GREEN));
            playRitualEffects(level, pos, true);
            ItemStack reward = new ItemStack(artifact);
            if (!player.getInventory().add(reward)) {
                player.drop(reward, false);
            }
            player.displayClientMessage(Component.literal("Ритуал завершён. Ты получил: " + displayName)
                    .withStyle(ChatFormatting.GOLD), false);
            server.getPlayerList().broadcastSystemMessage(
                    Component.literal(player.getName().getString() + " забрал легендарный артефакт: " + displayName)
                            .withStyle(ChatFormatting.LIGHT_PURPLE), false);
            return InteractionResult.CONSUME;
        }

        List<Requirement> missing = new ArrayList<>();
        player.sendSystemMessage(Component.literal("Требования для создания: " + displayName)
                .withStyle(ChatFormatting.GOLD));
        for (Requirement requirement : requirements) {
            Item item = resolveItem(requirement.itemId());
            int count = item == null ? 0 : count(player, item);
            boolean enough = count >= requirement.count();
            Component line = Component.literal((enough ? "✓ " : "✗ ") + requirement.label()
                    + " — " + count + "/" + requirement.count())
                    .withStyle(enough ? ChatFormatting.GREEN : ChatFormatting.RED);
            player.sendSystemMessage(line);
            if (!enough) missing.add(requirement);
        }

        if (!missing.isEmpty()) {
            player.displayClientMessage(Component.literal("Не хватает ингредиентов. Недостающие строки отмечены красным.")
                    .withStyle(ChatFormatting.RED), true);
            return InteractionResult.CONSUME;
        }

        // Re-check and consume on the server thread immediately before starting the ritual.
        for (Requirement requirement : requirements) {
            Item item = resolveItem(requirement.itemId());
            if (item == null || count(player, item) < requirement.count()) {
                player.displayClientMessage(Component.literal("Инвентарь изменился. Проверь ингредиенты ещё раз.")
                        .withStyle(ChatFormatting.RED), true);
                return InteractionResult.CONSUME;
            }
        }
        for (Requirement requirement : requirements) {
            remove(player, resolveItem(requirement.itemId()), requirement.count());
        }

        data.putValue(ritualKey, "started|" + System.currentTimeMillis() + "|" + player.getUUID());
        updateHologramLine(level, pos, 0, Component.literal("Создаётся: " + displayName).withStyle(ChatFormatting.GOLD));
        playRitualEffects(level, pos, false);
        player.displayClientMessage(Component.literal("Ритуал начался. Вернись через 5 минут и нажми ПКМ по пьедесталу.")
                .withStyle(ChatFormatting.GREEN), false);
        server.getPlayerList().broadcastSystemMessage(
                Component.literal("Начато создание легендарного предмета: " + displayName)
                        .withStyle(ChatFormatting.LIGHT_PURPLE), false);
        return InteractionResult.CONSUME;
    }


    private static void playRitualEffects(Level level, BlockPos pos, boolean complete) {
        level.playSound(null, pos, complete ? SoundEvents.BEACON_POWER_SELECT : SoundEvents.BEACON_ACTIVATE,
                SoundSource.BLOCKS, 1.0F, complete ? 1.2F : 0.8F);
        if (level instanceof ServerLevel serverLevel) {
            serverLevel.sendParticles(complete ? ParticleTypes.TOTEM_OF_UNDYING : ParticleTypes.ENCHANT,
                    pos.getX() + 0.5, pos.getY() + 1.4, pos.getZ() + 0.5,
                    complete ? 55 : 35, 0.7, 0.8, 0.7, 0.08);
        }
    }

    private static Item resolveItem(String id) {
        if (id.startsWith("artifactmod:")) return ModItems.byId(id.substring("artifactmod:".length()));
        return BuiltInRegistries.ITEM.get(Identifier.fromNamespaceAndPath("minecraft", id));
    }

    private static int count(Player player, Item item) {
        int total = 0;
        for (int i = 0; i < player.getInventory().getContainerSize(); i++) {
            ItemStack stack = player.getInventory().getItem(i);
            if (stack.is(item)) total += stack.getCount();
        }
        return total;
    }

    private static void remove(Player player, Item item, int amount) {
        int remaining = amount;
        for (int i = 0; i < player.getInventory().getContainerSize() && remaining > 0; i++) {
            ItemStack stack = player.getInventory().getItem(i);
            if (!stack.is(item)) continue;
            int taken = Math.min(remaining, stack.getCount());
            stack.shrink(taken);
            remaining -= taken;
        }
        player.getInventory().setChanged();
    }

    public record Requirement(String itemId, int count, String label) {}
}
