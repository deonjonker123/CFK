package com.misterd.fieldkit.item.custom;

import com.misterd.fieldkit.FieldKit;
import com.misterd.fieldkit.compat.cobblemon.WildBerries;
import com.misterd.fieldkit.item.FieldKitDataComponents;
import com.misterd.fieldkit.network.OpenBerryCompassPacket;
import net.blay09.mods.balm.api.Balm;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.GlobalPos;
import net.minecraft.core.SectionPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.level.chunk.LevelChunk;
import org.jetbrains.annotations.Nullable;

import java.util.List;
import java.util.OptionalInt;
import java.util.function.Supplier;

public class BerryCompassItem extends Item {

    private static final int FRUIT_AGE = 5;
    private static final int RANGE = 256;
    private static final int SEARCH_INTERVAL = 20;

    private static Supplier<Player> viewer = () -> null;

    public BerryCompassItem(Properties properties) {
        super(properties);
    }

    public static void setViewer(Supplier<Player> viewer) {
        BerryCompassItem.viewer = viewer;
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (!FieldKit.config().berryCompass || !Balm.isModLoaded(FieldKit.COBBLEMON)) return InteractionResultHolder.pass(stack);

        if (player instanceof ServerPlayer) {
            Balm.networking().sendTo(player, new OpenBerryCompassPacket(hand == InteractionHand.MAIN_HAND, WildBerries.getAll()));
        }
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
    }

    public static void selectBerry(ItemStack stack, ServerPlayer player, ResourceLocation id) {
        stack.set(FieldKitDataComponents.BERRY.value(), id);
        updateTarget(stack, player.serverLevel(), player.blockPosition());

        Block berry = getBerry(stack);
        if (berry != null && !stack.has(FieldKitDataComponents.BERRY_TARGET.value())) {
            player.displayClientMessage(Component.translatable("tooltip.fieldkit.berry_compass.not_found", getBerryName(berry)), true);
        }
    }

    @Override
    public void inventoryTick(ItemStack stack, Level level, Entity entity, int slot, boolean selected) {
        if (!(level instanceof ServerLevel serverLevel) || !(entity instanceof Player)) return;
        if ((entity.tickCount + slot) % SEARCH_INTERVAL != 0) return;
        updateTarget(stack, serverLevel, entity.blockPosition());
    }

    private static void updateTarget(ItemStack stack, ServerLevel level, BlockPos origin) {
        GlobalPos target = findTarget(level, origin, stack);
        if (target == null) {
            stack.remove(FieldKitDataComponents.BERRY_TARGET.value());
        } else if (!target.equals(stack.get(FieldKitDataComponents.BERRY_TARGET.value()))) {
            stack.set(FieldKitDataComponents.BERRY_TARGET.value(), target);
        }
    }

    @Nullable
    private static GlobalPos findTarget(ServerLevel level, BlockPos origin, ItemStack stack) {
        Block berry = getBerry(stack);
        if (berry == null || !FieldKit.config().berryCompass) return null;

        BlockPos nearest = findNearest(level, origin, berry);
        return nearest == null ? null : GlobalPos.of(level.dimension(), nearest);
    }

    @Nullable
    public static Block getBerry(ItemStack stack) {
        ResourceLocation id = stack.get(FieldKitDataComponents.BERRY.value());
        return id == null ? null : BuiltInRegistries.BLOCK.getOptional(id).orElse(null);
    }

    public static Component getBerryName(Block berry) {
        return Component.translatable(BuiltInRegistries.BLOCK.getKey(berry).toLanguageKey("item"));
    }

    public static OptionalInt getDistance(ItemStack stack, @Nullable Player player) {
        GlobalPos target = stack.get(FieldKitDataComponents.BERRY_TARGET.value());
        if (player == null || target == null || !target.dimension().equals(player.level().dimension())) return OptionalInt.empty();
        return OptionalInt.of((int) Math.round(Math.sqrt(target.pos().distSqr(player.blockPosition()))));
    }

    @Nullable
    private static BlockPos findNearest(ServerLevel level, BlockPos origin, Block berry) {
        int centerX = SectionPos.blockToSectionCoord(origin.getX());
        int centerZ = SectionPos.blockToSectionCoord(origin.getZ());
        int chunkRange = SectionPos.blockToSectionCoord(RANGE);

        BlockPos nearestFruit = null;
        BlockPos nearestGrowing = null;
        double fruitDistance = RANGE * RANGE;
        double growingDistance = RANGE * RANGE;
        for (int x = centerX - chunkRange; x <= centerX + chunkRange; x++) {
            for (int z = centerZ - chunkRange; z <= centerZ + chunkRange; z++) {
                LevelChunk chunk = level.getChunkSource().getChunkNow(x, z);
                if (chunk == null) continue;

                for (BlockPos pos : chunk.getBlockEntitiesPos()) {
                    double distance = pos.distSqr(origin);
                    if (distance > fruitDistance) continue;

                    BlockState state = chunk.getBlockState(pos);
                    if (!state.is(berry)) continue;

                    if (hasFruit(state)) {
                        nearestFruit = pos;
                        fruitDistance = distance;
                    } else if (distance <= growingDistance) {
                        nearestGrowing = pos;
                        growingDistance = distance;
                    }
                }
            }
        }
        return nearestFruit == null ? nearestGrowing : nearestFruit;
    }

    private static boolean hasFruit(BlockState state) {
        for (Property<?> property : state.getProperties()) {
            if (property instanceof IntegerProperty age && age.getName().equals("age")) return state.getValue(age) >= FRUIT_AGE;
        }
        return true;
    }

    @Override
    public boolean isFoil(ItemStack stack) {
        return stack.has(FieldKitDataComponents.BERRY_TARGET.value()) || super.isFoil(stack);
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        super.appendHoverText(stack, context, tooltip, flag);
        tooltip.add(getStatus(stack).withStyle(ChatFormatting.GRAY));
    }

    private static MutableComponent getStatus(ItemStack stack) {
        if (!FieldKit.config().berryCompass) return Component.translatable("tooltip.fieldkit.berry_compass.disabled");

        Block berry = getBerry(stack);
        if (berry == null) return Component.translatable("tooltip.fieldkit.berry_compass.choose");

        Component berryName = getBerryName(berry);
        if (!stack.has(FieldKitDataComponents.BERRY_TARGET.value())) {
            return Component.translatable("tooltip.fieldkit.berry_compass.not_found", berryName);
        }

        OptionalInt distance = getDistance(stack, viewer.get());
        if (distance.isEmpty()) return Component.translatable("tooltip.fieldkit.berry_compass.found", berryName);
        return Component.translatable("tooltip.fieldkit.berry_compass.found_distance", berryName, distance.getAsInt());
    }
}