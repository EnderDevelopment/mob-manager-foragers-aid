package com.enderdev.villagerworkers;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.npc.villager.Villager;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;

import java.util.List;

/**
 * Right-click a villager, baby villager or farm animal with the Capture Net to
 * grab it. It hangs onto you as a passenger until you right-click empty-ish
 * ground (or a block) to release it, which gives it back with full freedom.
 */
public class CaptureNetItem extends Item {
    public CaptureNetItem(Properties props) {
        super(props);
    }

    @Override
    public InteractionResult interactLivingEntity(ItemStack stack, Player player, LivingEntity target, InteractionHand hand) {
        if (player.level().isClientSide) {
            return InteractionResult.SUCCESS;
        }
        boolean villager = target instanceof Villager;
        boolean animal = target instanceof Animal;
        if (!villager && !animal) {
            return InteractionResult.PASS;
        }
        if (!(target instanceof Mob mob) || !mob.canBeLeashed()) {
            return InteractionResult.PASS;
        }
        if (CapturedData.isCaptured(target)) {
            player.displayClientMessage(Component.literal("This mob is already being carried!").withStyle(ChatFormatting.RED), true);
            return InteractionResult.SUCCESS;
        }
        // Take it: start riding the player.
        target.stopRiding();
        target.setYRot(player.getYRot());
        target.setDeltaMovement(0, 0, 0);
        target.startRiding(player, true);
        CapturedData.setCarrier(target, player);
        CapturedData.saveCarrier(target, player);
        stack.hurtAndBreak(1, player, player.getUsedItemHand() == InteractionHand.MAIN_HAND
                ? net.minecraft.world.entity.EquipmentSlot.MAINHAND : net.minecraft.world.entity.EquipmentSlot.OFFHAND);
        player.displayClientMessage(Component.literal("Captured " + target.getName().getString()
                + ". Right-click the ground to release.").withStyle(ChatFormatting.GREEN), true);
        return InteractionResult.SUCCESS;
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext ctx, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.literal("Right-click a villager or farm animal to capture it.").withStyle(ChatFormatting.GRAY));
        tooltip.add(Component.literal("Right-click a block to release the carried mob.").withStyle(ChatFormatting.GRAY));
    }
}
