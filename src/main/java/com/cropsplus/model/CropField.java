package com.cropsplus.model;

import org.bukkit.Location;
import java.util.UUID;

public class CropField {
    private final UUID id;
    private final UUID owner;
    private final Location center;
    private final int radius;
    private long lastHarvest;

    public CropField(UUID owner, Location center, int radius) {
        this.id = UUID.randomUUID();
        this.owner = owner;
        this.center = center;
        this.radius = radius;
        this.lastHarvest = System.currentTimeMillis();
    }

    public UUID getId() { return id; }
    public UUID getOwner() { return owner; }
    public Location getCenter() { return center; }
    public int getRadius() { return radius; }
    public long getLastHarvest() { return lastHarvest; }
    public void setLastHarvest(long lastHarvest) { this.lastHarvest = lastHarvest; }
}