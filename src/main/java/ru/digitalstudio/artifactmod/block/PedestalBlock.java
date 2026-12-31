package ru.digitalstudio.artifactmod.block;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Display;
import net.minecraft.world.entity.Display.ItemDisplay;
import net.minecraft.world.entity.Display.TextDisplay;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import ru.digitalstudio.artifactmod.item.ModItems;
import ru.digitalstudio.artifactmod.mixin.TextDisplayAccessor;
import ru.digitalstudio.artifactmod.mixin.DisplayAccessor;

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

    public String getArtifactId() {
        return artifactId;
    }

    @Override
    public void onPlace(BlockState state, Level level, BlockPos pos, BlockState oldState, boolean movedByPiston) {
        super.onPlace(state, level, pos, oldState, movedByPiston);
        if (level.isClientSide() || oldState.is(this)) return;
        spawnFloatingArtifact(level, pos);
    }

    @Override
    protected void affectNeighborsAfterRemoval(BlockState state, ServerLevel level, BlockPos pos,
                                               boolean movedByPiston) {
        removeDisplays(level, pos);
        super.affectNeighborsAfterRemoval(state, level, pos, movedByPiston);
    }

    private void spawnFloatingArtifact(Level level, BlockPos pos) {
        Item artifact = ModItems.byId(artifactId);
        if (artifact != null) {
            ItemDisplay display = new ItemDisplay(EntityType.ITEM_DISPLAY, level);
            display.setPos(pos.getX() + 0.5, pos.getY() + 1.45, pos.getZ() + 0.5);
            display.setNoGravity(true);
            display.setInvulnerable(true);
            display.setSilent(true);
            display.addTag("artifactmod_pedestal_display");
            display.addTag(displayTag(pos));
            display.getSlot(0).set(new ItemStack(artifact));
            level.addFreshEntity(display);
        }
        spawnHologram(level, pos);
    }

    private void spawnHologram(Level level, BlockPos pos) {
        createTextLine(level, pos, 0, Component.literal(displayName).withStyle(ChatFormatting.GOLD));
        for (int i = 0; i < requirements.size(); i++) {
            Requirement requirement = requirements.get(i);
            createTextLine(level, pos, i + 1, Component.literal(requirement.label() + " ×" + requirement.count())
                    .withStyle(ChatFormatting.WHITE));
        }
    }

    private void createTextLine(Level level, BlockPos pos, int index, Component text) {
        TextDisplay stand = new TextDisplay(EntityType.TEXT_DISPLAY, level);
        stand.setPos(pos.getX() + 0.5, pos.getY() + 2.1 + index * 0.5, pos.getZ() + 0.5);
        stand.setNoGravity(true);
        stand.setInvisible(true);
        stand.setInvulnerable(true);
        stand.setSilent(true);
        TextDisplayAccessor accessor = (TextDisplayAccessor) stand;
        accessor.artifactmod$setText(text);
        accessor.artifactmod$setTextOpacity((byte) 255);
        accessor.artifactmod$setBackgroundColor(0);
        accessor.artifactmod$setLineWidth(320);
        ((DisplayAccessor) stand).artifactmod$setBillboardConstraints(Display.BillboardConstraints.CENTER);
        stand.addTag("artifactmod_pedestal_hologram");
        stand.addTag(textTag(pos, index));
        level.addFreshEntity(stand);
    }

    private String displayTag(BlockPos pos) {
        return "artifactmod_pedestal_" + artifactId + "_" + pos.getX() + "_" + pos.getY() + "_" + pos.getZ();
    }

    private String textTag(BlockPos pos, int index) {
        return "artifactmod_pedestal_text_" + artifactId + "_" + pos.getX() + "_" + pos.getY() + "_"
                + pos.getZ() + "_" + index;
    }

    private void updateHologramLine(Level level, BlockPos pos, int index, Component text) {
        String tag = textTag(pos, index);
        for (TextDisplay stand : level.getEntitiesOfClass(TextDisplay.class, new AABB(pos).inflate(5.0),
                entity -> entity.getTags().contains(tag))) {
            ((TextDisplayAccessor) stand).artifactmod$setText(text);
            return;
        }
    }

    public void removeDisplays(Level level, BlockPos pos) {
        if (level.isClientSide()) return;
        String display = displayTag(pos);
        for (ItemDisplay entity : level.getEntitiesOfClass(ItemDisplay.class, new AABB(pos).inflate(3.0),
                candidate -> candidate.getTags().contains(display))) {
            entity.discard();
        }
        String prefix = "artifactmod_pedestal_text_" + artifactId + "_" + pos.getX() + "_"
                + pos.getY() + "_" + pos.getZ() + "_";
        for (TextDisplay entity : level.getEntitiesOfClass(TextDisplay.class, new AABB(pos).inflate(5.0),
                candidate -> candidate.getTags().stream().anyMatch(tag -> tag.startsWith(prefix)))) {
            entity.discard();
        }
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos,
                                                Player player, BlockHitResult hit) {
        return interact(level, pos, player);
    }

    @Override
    protected InteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos,
                                          Player player, InteractionHand hand, BlockHitResult hit) {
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
            if (parts.length < 7) {
                player.displayClientMessage(Component.literal("Данные ритуала повреждены. Ритуал нельзя завершить.")
                        .withStyle(ChatFormatting.RED), true);
                return InteractionResult.CONSUME;
            }
            long startedAt;
            int ritualX, ritualY, ritualZ;
            try {
                startedAt = Long.parseLong(parts[1]);
                ritualX = Integer.parseInt(parts[4]);
                ritualY = Integer.parseInt(parts[5]);
                ritualZ = Integer.parseInt(parts[6]);
            } catch (NumberFormatException exception) {
                player.displayClientMessage(Component.literal("Ошибка данных ритуала. Обратитесь к администратору.")
                        .withStyle(ChatFormatting.RED), true);
                return InteractionResult.CONSUME;
            }
            if (!level.dimension().identifier().toString().equals(parts[3])
                    || pos.getX() != ritualX || pos.getY() != ritualY || pos.getZ() != ritualZ) {
                player.displayClientMessage(Component.literal("Этот ритуал привязан к другому пьедесталу.")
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

            ItemStack reward = new ItemStack(artifact);
            String serial = UUID.randomUUID().toString();
            CustomData.update(DataComponents.CUSTOM_DATA, reward, tag -> tag.putString("artifactmod_serial", serial));
            data.putValue("issued:" + artifactId, serial);
            data.putValue("owner:" + artifactId, player.getUUID().toString());
            data.putValue(claimedKey, "true");
            data.removeValue(ritualKey);
            updateHologramLine(level, pos, 0, Component.literal("Создано: " + displayName).withStyle(ChatFormatting.GREEN));
            playRitualEffects(level, pos, true);
            if (!player.getInventory().add(reward)) player.drop(reward, false);
            player.displayClientMessage(Component.literal("Ритуал завершён. Ты получил: " + displayName)
                    .withStyle(ChatFormatting.GOLD), false);
            server.getPlayerList().broadcastSystemMessage(
                    Component.literal(player.getName().getString() + " забрал легендарный артефакт: " + displayName)
                            .withStyle(ChatFormatting.LIGHT_PURPLE), false);
            return InteractionResult.CONSUME;
        }

        List<Requirement> missing = new ArrayList<>();
        player.displayClientMessage(Component.literal("Требования для создания: " + displayName)
                .withStyle(ChatFormatting.GOLD), false);
        int lineIndex = 1;
        for (Requirement requirement : requirements) {
            Item item = resolveItem(requirement.itemId());
            int count = item == null ? 0 : count(player, item);
            boolean enough = count >= requirement.count();
            Component line = Component.literal((enough ? "✓ " : "✗ ") + requirement.label()
                    + " — " + count + "/" + requirement.count())
                    .withStyle(enough ? ChatFormatting.GREEN : ChatFormatting.RED);
            player.displayClientMessage(line, false);
            updateHologramLine(level, pos, lineIndex++, line);
            if (!enough) missing.add(requirement);
        }

        if (!missing.isEmpty()) {
            player.displayClientMessage(Component.literal("Не хватает ингредиентов. Недостающие строки отмечены красным.")
                    .withStyle(ChatFormatting.RED), true);
            return InteractionResult.CONSUME;
        }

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

        data.putValue(ritualKey, "started|" + System.currentTimeMillis() + "|" + player.getUUID()
                + "|" + level.dimension().identifier() + "|" + pos.getX() + "|" + pos.getY() + "|" + pos.getZ());
        updateHologramLine(level, pos, 0, Component.literal("Создаётся: " + displayName).withStyle(ChatFormatting.GOLD));
        playRitualEffects(level, pos, false);
        player.displayClientMessage(Component.literal("Ритуал начался. Вернись через 5 минут и нажми ПКМ по пьедесталу.")
                .withStyle(ChatFormatting.GREEN), false);
        server.getPlayerList().broadcastSystemMessage(
                Component.literal("Начато создание легендарного предмета: " + displayName)
                        .withStyle(ChatFormatting.LIGHT_PURPLE), false);
        return InteractionResult.CONSUME;
    }

    public void updateRitualProgress(Level level, BlockPos pos, int elapsedMinutes) {
        if (elapsedMinutes >= 5) {
            updateHologramLine(level, pos, 0,
                    Component.literal("Готово: " + displayName + " — нажми ПКМ").withStyle(ChatFormatting.GREEN));
        } else {
            updateHologramLine(level, pos, 0,
                    Component.literal("Создаётся: " + displayName + " [" + elapsedMinutes + "/5]")
                            .withStyle(ChatFormatting.GOLD));
        }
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
        return BuiltInRegistries.ITEM.getValue(Identifier.fromNamespaceAndPath("minecraft", id));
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
