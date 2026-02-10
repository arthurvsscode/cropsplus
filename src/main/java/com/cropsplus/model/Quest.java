package com.cropsplus.model;

import org.bukkit.Material;

public class Quest {
    private final String id;
    private final String description;
    private final Material targetCrop;
    private final int requiredAmount;
    private final String reward;

    public Quest(String id, String description, Material targetCrop, int requiredAmount, String reward) {
        this.id = id;
        this.description = description;
        this.targetCrop = targetCrop;
        this.requiredAmount = requiredAmount;
        this.reward = reward;
    }

    public String getId() { return id; }
    public String getDescription() { return description; }
    public Material getTargetCrop() { return targetCrop; }
    public int getRequiredAmount() { return requiredAmount; }
    public String getReward() { return reward; }
}