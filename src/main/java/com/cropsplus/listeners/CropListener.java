package com.cropsplus.listeners;

import com.cropsplus.CropsPlus;
import org.bukkit.Material;
import org.bukkit.block.data.Ageable;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.block.BlockGrowEvent;

public class CropListener implements Listener {
    private final CropsPlus plugin;

    public CropListener(CropsPlus plugin) {
        this.plugin = plugin;
    }

    @EventHandler
    public void onGrow(BlockGrowEvent event) {
        if (event.getNewState().getBlockData() instanceof Ageable) {
            plugin.getHologramManager().updateHologram(event.getBlock());
        }
    }

    @EventHandler
    public void onBreak(BlockBreakEvent event) {
        plugin.getHologramManager().removeHologram(event.getBlock().getLocation());
        
        if (event.getBlock().getBlockData() instanceof Ageable || event.getBlock().getType() == Material.SWEET_BERRY_BUSH) {
            // Check Quests
            Material type = event.getBlock().getType();
            Ageable ageable = (Ageable) event.getBlock().getBlockData();
            
            // Only count if fully grown
            if (ageable.getAge() == ageable.getMaximumAge()) {
                plugin.getQuestManager().addProgress(event.getPlayer(), type, 1);
            }
        }
    }
}