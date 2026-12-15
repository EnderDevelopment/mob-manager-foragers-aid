package com.enderdev.villagerworkers;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;

import javax.annotation.Nullable;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * Client-server synced capture state, stored on the entity as a synched flag
 * plus persistent NBT so it survives save/load.
 */
public final class CapturedData {
    public static final String CARRIER_ID_TAG = "VWCarrierId";
    public static final String CARRIER_TYPE_TAG = "VWCarrierType";

    private static final Map<UUID, Entity> CARRIERS = new HashMap<>();

    private CapturedData() {}

    public static void setCarrier(Entity captured, @Nullable Entity carrier) {
        if (carrier != null) {
            CARRIERS.put(captured.getUUID(), carrier);
        } else {
            CARRIERS.remove(captured.getUUID());
        }
    }

    @Nullable
    public static Entity getCarrier(Entity captured) {
        return CARRIERS.get(captured.getUUID());
    }

    /** Persist the carrier so a captured mob keeps being carried across save/load. */
    public static void saveCarrier(Entity captured, Entity carrier) {
        CompoundTag nbt = new CompoundTag();
        nbt.putUUID(CARRIER_ID_TAG, carrier.getUUID());
        nbt.putString(CARRIER_TYPE_TAG, EntityType.getKey(carrier.getType()).toString());
        captured.getPersistentData().put("VWCaptured", nbt);
    }

    public static void clearCarrier(Entity captured) {
        captured.getPersistentData().remove("VWCaptured");
        CARRIERS.remove(captured.getUUID());
    }

    public static boolean isCaptured(Entity e) {
        return CARRIERS.containsKey(e.getUUID()) || e.getPersistentData().contains("VWCaptured");
    }

    public static Identifier getCarrierType(Entity captured) {
        CompoundTag nbt = captured.getPersistentData().getCompound("VWCaptured");
        return Identifier.parse(nbt.getString(CARRIER_TYPE_TAG));
    }
}
