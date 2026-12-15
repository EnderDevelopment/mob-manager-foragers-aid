package com.enderdev.villagerworkers;

import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.event.level.LevelEvent;
import net.minecraftforge.eventbus.api.listener.SubscribeEvent;
import net.minecraft.server.level.ServerLevel;

import java.util.ArrayList;
import java.util.List;

public final class WorkerEvents {
    private WorkerEvents() {}

    @SubscribeEvent
    public static void onLevelTick(TickEvent.LevelTickEvent event) {
        if (event.phase != TickEvent.Phase.END || !(event.level instanceof ServerLevel level)) {
            return;
        }
        List<Mob> workers = new ArrayList<>();
        for (Mob mob : level.getEntitiesOfClass(Mob.class, mob -> mob.isAlive() && JobData.isWorker(mob))) {
            workers.add(mob);
        }
        if (!workers.isEmpty()) {
            WorkerTicker.tick(level, workers);
        }
    }

    @SubscribeEvent
    public static void onEntityUnload(net.minecraftforge.event.entity.EntityLeaveLevelEvent event) {
        if (event.getEntity() instanceof Mob mob) {
            WorkerTicker.clearMob(mob.getUUID());
        }
    }

    @SubscribeEvent
    public static void onMobDeath(LivingDeathEvent event) {
        if (event.getEntity() instanceof Mob mob) {
            WorkerTicker.clearMob(mob.getUUID());
        }
    }

    /** Hitting an assigned worker speeds up its work. */
    @SubscribeEvent
    public static void onLivingHurt(net.minecraftforge.event.entity.living.LivingIncomingDamageEvent event) {
        if (event.getEntity() instanceof Mob mob && event.getSource().getEntity() instanceof Player player) {
            if (JobData.isWorker(mob)) {
                int speed = JobData.getWorkSpeed(mob);
                if (speed < 10) {
                    JobData.setWorkSpeed(mob, speed + 1);
                }
                player.displayClientMessage(net.minecraft.network.chat.Component.literal(
                        mob.getName().getString() + " works faster! (speed " + (speed + 1) + "/10)"),
                        true);
            }
        }
    }

    @SubscribeEvent
    public static void onRightClickBlock(PlayerInteractEvent.RightClickBlock event) {
        // Mark a chest as a deposit point by right-clicking it while sneaking with a contract.
        if (event.getLevel() instanceof ServerLevel level
                && event.getEntity().getMainHandItem().getItem() instanceof JobContractItem) {
            var state = level.getBlockState(event.getPos());
            if (state.getBlock() instanceof net.minecraft.world.level.block.ChestBlock) {
                JobContractItem.JobAndResult jr = JobContractItem.getHeldJob(event.getEntity());
                if (jr.job() != null && event.getEntity().isShiftKeyDown()) {
                    DepositManager.registerChest(level.dimension(), event.getPos(), jr.job());
                    event.getEntity().displayClientMessage(net.minecraft.network.chat.Component.literal(
                            jr.job().displayName + " deposit chest marked at " + event.getPos().toShortString()),
                            true);
                    event.setCanceled(true);
                }
            }
        }
    }
}
