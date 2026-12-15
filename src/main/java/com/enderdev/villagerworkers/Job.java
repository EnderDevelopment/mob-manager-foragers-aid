package com.enderdev.villagerworkers;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;

/** The three available worker jobs. */
public enum Job {
    MINER("Miner", ChatFormatting.GRAY),
    LUMBERJACK("Lumberjack", ChatFormatting.GOLD),
    FARMER("Farmer", ChatFormatting.GREEN);

    public final String displayName;
    public final ChatFormatting color;

    Job(String displayName, ChatFormatting color) {
        this.displayName = displayName;
        this.color = color;
    }

    public String id() {
        return name().toLowerCase();
    }
}
