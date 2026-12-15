package com.enderdev.villagerworkers;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.npc.villager.Villager;

/** Stores a villager's assigned job as persistent NBT. */
public final class JobData {
    public static final String TAG = "VWJob";

    private JobData() {}

    public static void setJob(Mob mob, Job job) {
        CompoundTag pd = mob.getPersistentData();
        pd.putString(TAG, job.id());
        mob.setCustomName(Component.literal(job.displayName + " Worker").withStyle(job.color));
    }

    public static void clearJob(Mob mob) {
        mob.getPersistentData().remove(TAG);
    }

    public static Job getJob(Mob mob) {
        String id = mob.getPersistentData().getString(TAG);
        if (id.isEmpty()) {
            return null;
        }
        for (Job job : Job.values()) {
            if (job.id().equals(id)) {
                return job;
            }
        }
        return null;
    }

    public static boolean isWorker(Mob mob) {
        return getJob(mob) != null;
    }

    /** Villagers get a speed boost when recently "encouraged" by a hit. */
    public static int getWorkSpeed(Mob mob) {
        if (mob.getPersistentData().contains("VWSpeed")) {
            return mob.getPersistentData().getInt("VWSpeed");
        }
        return 0;
    }

    public static void setWorkSpeed(Mob mob, int speed) {
        mob.getPersistentData().putInt("VWSpeed", speed);
    }

    public static boolean isBabyVillager(Mob mob) {
        return mob instanceof Villager v && v.isBaby();
    }
}
