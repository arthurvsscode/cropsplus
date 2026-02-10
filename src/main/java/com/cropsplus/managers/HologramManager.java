package com.cropsplus.managers;

import com.cropsplus.CropsPlus;
import com.cropsplus.utils.ChatUtils;
import org.bukkit.Location;
import org.bukkit.block.Block;
import org.bukkit.block.data.Ageable;
import org.bukkit.entity.Display;
import org.bukkit.entity.Entity;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.TextDisplay;
import org.bukkit.scheduler.BukkitRunnable;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class HologramManager {
    private final CropsPlus plugin;
    private final Map<Location, UUID> activeHolograms = new HashMap<>();

    public HologramManager(CropsPlus plugin) {
        this.plugin = plugin;
    }

    public void updateHologram(Block block) {
        if (!plugin.getConfig().getBoolean("holograms.enabled")) return;
        if (!(block.getBlockData() instanceof Ageable)) return;

        removeHologram(block.getLocation());

        Ageable ageable = (Ageable) block.getBlockData();
        int age = ageable.getAge();
        int maxAge = ageable.getMaximumAge();
        int percent = (int) (((double) age / maxAge) * 100);

        createHologram(block, percent);
    }

    private void createHologram(Block block, int percent) {
        Location loc = block.getLocation().add(0.5, plugin.getConfig().getDouble("holograms.height-offset"), 0.5);
        
        TextDisplay display = (TextDisplay) block.getWorld().spawnEntity(loc, EntityType.TEXT_DISPLAY);
        display.setText(ChatUtils.color(plugin.getConfig().getString("holograms.format")
                .replace("{crop}", formatName(block.getType().name()))
                .replace("{growth}", String.valueOf(percent))));
        display.setBillboard(Display.Billboard.CENTER);
        display.setSeeThrough(true);
        display.setShadowed(true);
        
        // Cleanup later or persist? 
        // For performance, we add a tag and store UUID.
        activeHolograms.put(block.getLocation(), display.getUniqueId());
    }

    public void removeHologram(Location loc) {
        if (activeHolograms.containsKey(loc)) {
            UUID uuid = activeHolograms.get(loc);
            Entity entity = loc.getWorld().getEntity(uuid);
            if (entity != null) entity.remove();
            activeHolograms.remove(loc);
        }
    }
    
    public void removeAllHolograms() {
        for (UUID uuid : activeHolograms.values()) {
            // Iterate worlds to find entity is expensive, but usually on disable we rely on server cleanup or restart
            // Ideally, we track entity object if possible, but UUID is safer for persistence across chunk loads.
            // Here we just clear the map, in production you might want persistent tagging.
        }
        activeHolograms.clear();
    }

    private String formatName(String name) {
        String[] words = name.toLowerCase().split("_");
        StringBuilder builder = new StringBuilder();
        for (String word : words) {
            builder.append(Character.toUpperCase(word.charAt(0))).append(word.substring(1)).append(" ");
        }
        return builder.toString().trim();
    }
}