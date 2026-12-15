package com.enderdev.villagerworkers;

import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.ChestBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.Containers;
import net.minecraft.world.CompoundContainer;
import net.minecraft.world.level.block.ChestBlock;
import net.minecraft.world.level.block.entity.RandomizableContainerBlockEntity;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.Container;
import net.minecraft.world.inventory.ChestMenu;
import net.minecraft.world.inventory.MenuType;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Tracks which chests are marked as deposit points per job, and lets workers
 * push their produced items into the nearest valid chest.
 */
public final class DepositManager {
    private static final Map<ResourceKey<Level>, List<BlockPos>> CHESTS_BY_JOB = new ConcurrentHashMap<>();
    private static final Map<Job, Map<ResourceKey<Level>, List<BlockPos>>> BY_JOB = new ConcurrentHashMap<>();

    private DepositManager() {}

    public static void registerChest(ResourceKey<Level> dim, BlockPos pos, Job job) {
        Map<ResourceKey<Level>, List<BlockPos>> perDim = BY_JOB.computeIfAbsent(job, j -> new ConcurrentHashMap<>());
        List<BlockPos> list = perDim.computeIfAbsent(dim, d -> new ArrayList<>());
        if (!list.contains(pos)) {
            list.add(pos);
        }
        CHESTS_BY_JOB.put(dim, list);
    }

    public static List<BlockPos> getChests(ServerLevel level, Job job) {
        Map<ResourceKey<Level>, List<BlockPos>> perDim = BY_JOB.get(job);
        if (perDim == null) {
            return List.of();
        }
        return perDim.getOrDefault(level.dimension(), List.of());
    }

    /** Finds the nearest marked chest within radius that is still a real chest. */
    public static BlockPos findNearestChest(ServerLevel level, BlockPos from, Job job, double radius) {
        BlockPos best = null;
        double bestDist = Double.MAX_VALUE;
        for (BlockPos pos : getChests(level, job)) {
            BlockState state = level.getBlockState(pos);
            if (!(state.getBlock() instanceof ChestBlock)) {
                continue;
            }
            double d = pos.distSqr(from);
            if (d < bestDist && d <= radius * radius) {
                bestDist = d;
                best = pos;
            }
        }
        return best;
    }

    /** Inserts the stack into the chest, returning what didn't fit. */
    public static ItemStack insertIntoChest(ServerLevel level, BlockPos chestPos, ItemStack stack) {
        BlockEntity be = level.getBlockEntity(chestPos);
        if (!(be instanceof ChestBlockEntity chest)) {
            return stack;
        }
        Container box = ChestBlock.getContainer((net.minecraft.world.level.block.ChestBlock) level.getBlockState(chestPos).getBlock(),
                level.getBlockState(chestPos), level, chestPos, true);
        Container target = box != null ? box : chest;
        ItemStack rest = stack;
        int size = target.getContainerSize();
        for (int i = 0; i < size && !rest.isEmpty(); i++) {
            rest = target.addItem(rest);
        }
        if (rest != stack && !rest.isEmpty()) {
            // Drop leftovers on the ground next to the chest.
            Containers.dropItemStack(level, chestPos.getX() + 0.5, chestPos.getY() + 1.0, chestPos.getZ() + 0.5, rest);
        }
        if (!rest.isEmpty()) {
            target.setChanged();
        }
        return ItemStack.EMPTY;
    }
}
