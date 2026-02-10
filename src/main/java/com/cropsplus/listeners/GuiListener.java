package com.cropsplus.listeners;

import com.cropsplus.CropsPlus;
import com.cropsplus.model.CropField;
import com.cropsplus.utils.ChatUtils;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.inventory.ItemStack;

public class GuiListener implements Listener {
    private final CropsPlus plugin;

    public GuiListener(CropsPlus plugin) {
        this.plugin = plugin;
    }

    @EventHandler
    public void onClick(InventoryClickEvent event) {
        if (event.getView().getTitle().contains("Crops+") || 
            event.getView().getTitle().contains("Daily Quests") ||
            event.getView().getTitle().contains("Automation Fields")) {
            
            event.setCancelled(true);
            if (event.getCurrentItem() == null) return;
            
            Player player = (Player) event.getWhoClicked();
            ItemStack item = event.getCurrentItem();
            String name = item.getItemMeta().getDisplayName();

            if (name.contains("Daily Quests")) {
                plugin.getGuiManager().openQuestsMenu(player);
            } else if (name.contains("Automations")) {
                plugin.getGuiManager().openAutomationMenu(player);
            } else if (name.contains("Create Field")) {
                if (plugin.getAutomationManager().createField(player)) {
                    player.sendMessage(ChatUtils.color(plugin.getConfig().getString("messages.field-created")));
                    player.closeInventory();
                } else {
                    player.sendMessage(ChatUtils.color(plugin.getConfig().getString("messages.limit-reached")));
                }
            } else if (name.contains("Back")) {
                plugin.getGuiManager().openMainMenu(player);
            } else if (item.getType() == Material.HAY_BLOCK && name.contains("Field")) {
                // Extract location from Lore or Metadata in a real plugin. 
                // Simplified here: Teleport to first match for simplicity or parse lore.
                // Parsing Lore for example demonstration:
                try {
                    List<String> lore = item.getItemMeta().getLore();
                    if (lore != null) {
                         String locLine = lore.get(0).replaceAll("§.", ""); // Strip colors
                         // "Location: 100, 200"
                         String[] parts = locLine.split(": ")[1].split(", ");
                         int x = Integer.parseInt(parts[0]);
                         int z = Integer.parseInt(parts[1]);
                         Location loc = new Location(player.getWorld(), x, player.getLocation().getY(), z);
                         player.teleport(loc);
                         player.sendMessage(ChatUtils.color("&aTeleported to field."));
                    }
                } catch (Exception ignored) {}
            }
        }
    }
}