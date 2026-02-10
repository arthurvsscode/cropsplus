package com.cropsplus.managers;

import com.cropsplus.CropsPlus;
import com.cropsplus.model.CropField;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.World;
import org.bukkit.block.Block;
import org.bukkit.block.data.Ageable;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.scheduler.BukkitRunnable;

import java.util.Collection;
import java.util.UUID;

public class AutomationManager {
    private final CropsPlus plugin;

    public AutomationManager(CropsPlus plugin) {
        this.plugin = plugin;
    }

    public void startTasks() {
        long interval = plugin.getConfig().getLong("automations.interval") * 20L;
        new BukkitRunnable() {
            @Override
            public void run() {
                for (CropField field : plugin.getStorageManager().getFields()) {
                    processField(field);
                }
            }
        }.runTaskTimer(plugin, interval, interval);
    }

    public void stopTasks() {
        // Handled by plugin disable
    }

    private void processField(CropField field) {
        World world = field.getCenter().getWorld();
        if (world == null) return;

        Location center = field.getCenter();
        int radius = field.getRadius();

        for (int x = -radius; x <= radius; x++) {
            for (int z = -radius; z <= radius; z++) {
                Block block = center.clone().add(x, 0, z).getBlock();
                if (block.getBlockData() instanceof Ageable) {
                    Ageable ageable = (Ageable) block.getBlockData();
                    if (ageable.getAge() == ageable.getMaximumAge()) {
                        harvest(block, field.getOwner());
                    }
                } else if (block.getType() == Material.SWEET_BERRY_BUSH) {
                     Ageable ageable = (Ageable) block.getBlockData();
                     if (ageable.getAge() >= 2) { // Sweet berries mature at age 3 usually, but 2 gives items too
                         if (ageable.getAge() == 3) harvestBerry(block, field.getOwner());
                     }
                }
            }
        }
    }

    private void harvest(Block block, UUID ownerId) {
        Collection<ItemStack> drops = block.getDrops();
        Material type = block.getType();
        
        block.setType(type); // Replant
        
        depositDrops(drops, ownerId, block.getLocation());
    }

    private void harvestBerry(Block block, UUID ownerId) {
        // Sweet berries logic is slightly different, usually resets age to 1
        Ageable ageable = (Ageable) block.getBlockData();
        ageable.setAge(1);
        block.setBlockData(ageable);
        
        Collection<ItemStack> drops = block.getDrops(); 
        // Drops for berries might need manual calculation or simulation since we didn't break it fully
        // Simulating 2-3 berries:
        drops.clear();
        drops.add(new ItemStack(Material.SWEET_BERRIES, 2));

        depositDrops(drops, ownerId, block.getLocation());
    }

    private void depositDrops(Collection<ItemStack> drops, UUID ownerId, Location loc) {
        Player player = Bukkit.getPlayer(ownerId);
        if (player != null && player.isOnline()) {
            for (ItemStack item : drops) {
                HashMap<Integer, ItemStack> left = player.getInventory().addItem(item);
                for (ItemStack remaining : left.values()) {
                    loc.getWorld().dropItemNaturally(loc, remaining);
                }
            }
        } else {
             // Owner offline, drop on ground
             for (ItemStack item : drops) {
                 loc.getWorld().dropItemNaturally(loc, item);
             }
        }
    }
    
    public boolean createField(Player player) {
        int max = plugin.getConfig().getInt("automations.max-per-player");
        long count = plugin.getStorageManager().getFields().stream().filter(f -> f.getOwner().equals(player.getUniqueId())).count();
        
        if (count >= max) return false;
        
        int radius = plugin.getConfig().getInt("automations.field-radius");
        CropField field = new CropField(player.getUniqueId(), player.getLocation().getBlock().getLocation(), radius);
        plugin.getStorageManager().addField(field);
        return true;
    }
}