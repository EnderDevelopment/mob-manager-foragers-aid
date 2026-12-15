package com.enderdev.villagerworkers;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.npc.villager.Villager;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.ChestBlock;
import net.minecraft.world.level.block.state.BlockState;

import java.util.List;

/**
 * Right-click a carried villager (or baby villager) with a contract to assign
 * a job: miner, lumberjack or farmer. Right-click again with the same contract
 * to pick a deposit chest, or use an empty hand to clear the job.
 */
public class JobContractItem extends Item {
    private final Job job;

    public JobContractItem(Job job, Properties props) {
        super(props);
        this.job = job;
    }

    public Job getJob() {
        return job;
    }

    @Override
    public InteractionResult interactLivingEntity(ItemStack stack, Player player, LivingEntity target, InteractionHand hand) {
        if (player.level().isClientSide) {
            return InteractionResult.SUCCESS;
        }
        if (!(target instanceof Villager) || !(target instanceof Mob mob)) {
            return InteractionResult.PASS;
        }
        if (JobData.getJob(mob) == job) {
            player.displayClientMessage(Component.literal("This worker already has the " + job.displayName + " job.")
                    .withStyle(ChatFormatting.YELLOW), true);
            return InteractionResult.SUCCESS;
        }
        JobData.setJob(mob, job);
        player.displayClientMessage(Component.literal("Assigned " + job.displayName + " job to " + target.getName().getString()
                + ". They will now work and deposit loot in nearby chests.")
                .withStyle(ChatFormatting.GREEN), true);
        return InteractionResult.SUCCESS;
    }

    @Override
    public InteractionResult useOn(net.minecraft.world.item.context.UseOnContext ctx) {
        Level level = ctx.getLevel();
        Player player = ctx.getPlayer();
        if (player == null || level.isClientSide) {
            return InteractionResult.SUCCESS;
        }
        BlockPos pos = ctx.getClickedPos();
        BlockState state = level.getBlockState(pos);
        if (state.getBlock() instanceof ChestBlock) {
            // Register this chest as a deposit chest for nearby workers of this job.
            DepositManager.registerChest(level.dimension(), pos, job);
            player.displayClientMessage(Component.literal("Marked chest at " + pos.toShortString()
                    + " as a deposit point for " + job.displayName + " workers.")
                    .withStyle(ChatFormatting.AQUA), true);
            return InteractionResult.SUCCESS;
        }
        return InteractionResult.PASS;
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext ctx, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.literal("Right-click a carried villager to assign the " + job.displayName + " job.").withStyle(ChatFormatting.GRAY));
        tooltip.add(Component.literal("Right-click a chest to mark it as a deposit point.").withStyle(ChatFormatting.GRAY));
        tooltip.add(Component.literal("Hit a working villager to speed them up.").withStyle(ChatFormatting.GRAY));
    }
}
