package com.enderdev.villagerworkers;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.ChestBlock;
import net.minecraft.world.level.block.CropBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;

import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.UUID;

/**
 * Ticks every assigned worker: moves them toward a work site, performs job
 * actions (mine a block, chop a tree, harvest a crop), and deposits produced
 * items into the nearest marked chest. Hit speed bonus multiplies the rate.
 */
public final class WorkerTicker {
    private WorkerTicker() {}

    private static final Map<UUID, BlockPos> SITES = new HashMap<>();
    private static final Map<UUID, Integer> COOLDOWN = new HashMap<>();
    private static final Random RANDOM = new Random();
    private static final double SITE_RADIUS = 12.0;

    public static void tick(ServerLevel level, List<net.minecraft.world.entity.Mob> workers) {
        for (net.minecraft.world.entity.Mob mob : workers) {
            Job job = JobData.getJob(mob);
            if (job == null) {
                continue;
            }
            int speed = JobData.getWorkSpeed(mob);
            int cd = COOLDOWN.getOrDefault(mob.getUUID(), 0);
            // Higher speed => shorter cooldown between actions.
            int interval = Math.max(20, 100 - speed * 10);
            if (cd > 0) {
                COOLDOWN.put(mob.getUUID(), cd - 1);
                continue;
            }
            COOLDOWN.put(mob.getUUID(), interval);

            BlockPos site = findSite(level, mob.blockPosition(), job);
            if (site == null) {
                continue;
            }
            // Make the worker walk to the site.
            mob.getNavigation().moveTo(site.getX() + 0.5, site.getY(), site.getZ() + 0.5, 1.0 + speed * 0.05);
            if (mob.blockPosition().distSqr(site) > 4.0) {
                continue;
            }
            boolean produced = switch (job) {
                case MINER -> doMining(level, mob, site);
                case LUMBERJACK -> doLumberjack(level, mob, site);
                case FARMER -> doFarming(level, mob, site);
            };
            if (produced) {
                depositLoot(level, mob, job);
            }
        }
    }

    private static BlockPos findSite(ServerLevel level, BlockPos center, Job job) {
        BlockPos best = null;
        double bestDist = Double.MAX_VALUE;
        for (BlockPos p : BlockPos.betweenClosed(center.offset(-SITE_RADIUS, -4, -SITE_RADIUS), center.offset(SITE_RADIUS, 4, SITE_RADIUS))) {
            BlockState state = level.getBlockState(p);
            if (matchesJob(state, job)) {
                double d = p.distSqr(center);
                if (d < bestDist) {
                    bestDist = d;
                    best = p.immutable();
                }
            }
        }
        return best;
    }

    private static boolean matchesJob(BlockState state, Job job) {
        return switch (job) {
            case MINER -> state.is(BlockTags.BASE_STONE_OVERWORLD) || state.is(Blocks.IRON_ORE) || state.is(Blocks.GOLD_ORE)
                    || state.is(Blocks.DIAMOND_ORE) || state.is(Blocks.COAL_ORE) || state.is(Blocks.DEEPSLATE_IRON_ORE)
                    || state.is(Blocks.DEEPSLATE_GOLD_ORE) || state.is(Blocks.DEEPSLATE_DIAMOND_ORE) || state.is(Blocks.DEEPSLATE_COAL_ORE);
            case LUMBERJACK -> state.is(BlockTags.LOGS);
            case FARMER -> state.getBlock() instanceof CropBlock && state.getValue(CropBlock.AGE) >= ((CropBlock) state.getBlock()).getMaxAge();
        };
    }

    private static boolean doMining(ServerLevel level, net.minecraft.world.entity.Mob mob, BlockPos site) {
        BlockState state = level.getBlockState(site);
        if (!matchesJob(state, Job.MINER)) {
            return false;
        }
        level.destroyBlock(site, false);
        List<ItemStack> drops = state.getDrops(new net.minecraft.world.level.storage.loot.LootParams.Builder(level)
                .withParameter(net.minecraft.world.level.storage.loot.parameters.LootContextParams.ORIGIN, mob.position())
                .withOptionalParameter(net.minecraft.world.level.storage.loot.parameters.LootContextParams.THIS_ENTITY, mob)
                .create(net.minecraft.world.level.storage.loot.parameters.LootContextParamSets.BLOCK));
        for (ItemStack drop : drops) {
            addItem(level, mob, drop);
        }
        level.playSound(null, site, SoundEvents.STONE_BREAK, SoundSource.BLOCKS, 0.6f, 1.0f);
        return true;
    }

    private static boolean doLumberjack(ServerLevel level, net.minecraft.world.entity.Mob mob, BlockPos site) {
        BlockState state = level.getBlockState(site);
        if (!matchesJob(state, Job.LUMBERJACK)) {
            return false;
        }
        level.destroyBlock(site, false);
        List<ItemStack> drops = state.getDrops(new net.minecraft.world.level.storage.loot.LootParams.Builder(level)
                .withParameter(net.minecraft.world.level.storage.loot.parameters.LootContextParams.ORIGIN, mob.position())
                .withOptionalParameter(net.minecraft.world.level.storage.loot.parameters.LootContextParams.THIS_ENTITY, mob)
                .create(net.minecraft.world.level.storage.loot.parameters.LootContextParamSets.BLOCK));
        for (ItemStack drop : drops) {
            addItem(level, mob, drop);
        }
        level.playSound(null, site, SoundEvents.WOOD_BREAK, SoundSource.BLOCKS, 0.6f, 1.0f);
        return true;
    }

    private static boolean doFarming(ServerLevel level, net.minecraft.world.entity.Mob mob, BlockPos site) {
        BlockState state = level.getBlockState(site);
        if (!(state.getBlock() instanceof CropBlock crop) || state.getValue(CropBlock.AGE) < crop.getMaxAge()) {
            return false;
        }
        List<ItemStack> drops = state.getDrops(new net.minecraft.world.level.storage.loot.LootParams.Builder(level)
                .withParameter(net.minecraft.world.level.storage.loot.parameters.LootContextParams.ORIGIN, mob.position())
                .withOptionalParameter(net.minecraft.world.level.storage.loot.parameters.LootContextParams.THIS_ENTITY, mob)
                .create(net.minecraft.world.level.storage.loot.parameters.LootContextParamSets.BLOCK));
        level.setBlock(site, state.setValue(CropBlock.AGE, 0), 3);
        for (ItemStack drop : drops) {
            addItem(level, mob, drop);
        }
        level.playSound(null, site, SoundEvents.CROP_BREAK, SoundSource.BLOCKS, 0.6f, 1.0f);
        return true;
    }

    private static final Map<UUID, net.minecraft.nbt.ListTag> SACKS = new HashMap<>();

    private static void addItem(ServerLevel level, net.minecraft.world.entity.Mob mob, ItemStack stack) {
        net.minecraft.nbt.ListTag sack = SACKS.computeIfAbsent(mob.getUUID(), u -> new net.minecraft.nbt.ListTag());
        net.minecraft.nbt.CompoundTag tag = new net.minecraft.nbt.CompoundTag();
        stack.save(level.registryAccess(), tag);
        sack.add(tag);
        if (sack.size() >= 16) {
            depositLoot(level, mob, JobData.getJob(mob));
        }
    }

    private static void depositLoot(ServerLevel level, net.minecraft.world.entity.Mob mob, Job job) {
        net.minecraft.nbt.ListTag sack = SACKS.remove(mob.getUUID());
        if (sack == null || sack.isEmpty()) {
            return;
        }
        BlockPos chest = DepositManager.findNearestChest(level, mob.blockPosition(), job, 16.0);
        if (chest == null) {
            // No marked chest in range: keep the sack for later.
            SACKS.put(mob.getUUID(), sack);
            return;
        }
        Iterator<net.minecraft.nbt.Tag> it = sack.iterator();
        while (it.hasNext()) {
            net.minecraft.nbt.Tag t = it.next();
            ItemStack stack = ItemStack.parseOptional(level.registryAccess(), (net.minecraft.nbt.CompoundTag) t);
            if (!stack.isEmpty()) {
                DepositManager.insertIntoChest(level, chest, stack);
            }
            it.remove();
        }
        if (!SACKS.containsKey(mob.getUUID()) || SACKS.get(mob.getUUID()).isEmpty()) {
            level.playSound(null, chest, SoundEvents.ITEM_PICKUP, SoundSource.BLOCKS, 0.5f, 1.2f);
        }
        if (!sack.isEmpty()) {
            SACKS.put(mob.getUUID(), sack);
        }
    }
}
