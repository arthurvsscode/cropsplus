package com.example.banpanel;

import org.bukkit.BanList;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.InventoryHolder;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.SkullMeta;

import java.util.Date;

public class BanGuiListener implements Listener {

    private final BanPanelPlugin plugin;

    public BanGuiListener(BanPanelPlugin plugin) {
        this.plugin = plugin;
    }

    @EventHandler
    public void onInventoryClick(InventoryClickEvent event) {
        if (!(event.getWhoClicked() instanceof Player)) return;
        InventoryHolder holder = event.getInventory().getHolder();
        Player admin = (Player) event.getWhoClicked();

        if (holder instanceof CommandBanPanel.PlayerSelectionHolder) {
            event.setCancelled(true);
            handlePlayerSelection(event, admin);
        } else if (holder instanceof ReasonSelectionHolder) {
            event.setCancelled(true);
            handleReasonSelection(event, admin, (ReasonSelectionHolder) holder);
        }
    }

    private void handlePlayerSelection(InventoryClickEvent event, Player admin) {
        ItemStack clicked = event.getCurrentItem();
        if (clicked == null || clicked.getType() == Material.AIR) return;

        if (clicked.getType() == Material.PLAYER_HEAD) {
            SkullMeta meta = (SkullMeta) clicked.getItemMeta();
            if (meta == null || meta.getOwningPlayer() == null) return;
            
            String targetName = meta.getOwningPlayer().getName();
            if (targetName == null) return;

            openReasonSelectionGui(admin, targetName);
            admin.playSound(admin.getLocation(), Sound.UI_BUTTON_CLICK, 1f, 1f);
        }
    }

    private void handleReasonSelection(InventoryClickEvent event, Player admin, ReasonSelectionHolder holder) {
        ItemStack clicked = event.getCurrentItem();
        if (clicked == null || clicked.getType() == Material.AIR) return;

        String reason = null;
        
        switch (clicked.getType()) {
            case IRON_SWORD:
                reason = "Cheating / Hacking";
                break;
            case TNT:
                reason = "Griefing";
                break;
            case PAPER:
                reason = "Chat Abuse / Spam";
                break;
            case BARRIER:
                reason = "Other / General Misconduct";
                break;
            case OAK_DOOR:
                // Cancel / Back
                CommandBanPanel.openPlayerSelectionGui(admin);
                return;
            default:
                return;
        }

        if (reason != null) {
            performBan(admin, holder.targetName, reason);
            admin.closeInventory();
        }
    }

    private void performBan(Player admin, String targetName, String reason) {
        // Ban Logic
        Bukkit.getBanList(BanList.Type.NAME).addBan(targetName, reason, null, admin.getName());
        
        Player target = Bukkit.getPlayer(targetName);
        if (target != null) {
            target.kickPlayer(ChatColor.RED + "You have been banned!\n" + ChatColor.GRAY + "Reason: " + ChatColor.WHITE + reason);
        }

        admin.sendMessage(ChatColor.GREEN + "Successfully banned " + ChatColor.GOLD + targetName + ChatColor.GREEN + " for " + ChatColor.AQUA + reason);
        admin.playSound(admin.getLocation(), Sound.ENTITY_ENDER_DRAGON_GROWL, 1f, 1f);
        
        Bukkit.broadcastMessage(ChatColor.RED + "[BanPanel] " + ChatColor.GOLD + targetName + ChatColor.GRAY + " was banned by " + ChatColor.GOLD + admin.getName());
    }

    private void openReasonSelectionGui(Player admin, String targetName) {
        ReasonSelectionHolder holder = new ReasonSelectionHolder(targetName);
        Inventory gui = Bukkit.createInventory(holder, 27, ChatColor.RED + "Ban > " + targetName);

        // Filler
        ItemStack filler = ItemBuilder.create(Material.RED_STAINED_GLASS_PANE, " ");
        for (int i = 0; i < 27; i++) {
            gui.setItem(i, filler);
        }

        // Reasons
        gui.setItem(10, ItemBuilder.create(Material.IRON_SWORD, ChatColor.RED + "Hacking", ChatColor.GRAY + "Ban for using illegal clients."));
        gui.setItem(12, ItemBuilder.create(Material.TNT, ChatColor.RED + "Griefing", ChatColor.GRAY + "Ban for destroying builds."));
        gui.setItem(14, ItemBuilder.create(Material.PAPER, ChatColor.RED + "Chat Abuse", ChatColor.GRAY + "Ban for toxicity or spam."));
        gui.setItem(16, ItemBuilder.create(Material.BARRIER, ChatColor.RED + "Other", ChatColor.GRAY + "Ban for other reasons."));

        // Back Button
        gui.setItem(22, ItemBuilder.create(Material.OAK_DOOR, ChatColor.YELLOW + "Cancel", ChatColor.GRAY + "Go back to player list."));

        admin.openInventory(gui);
    }

    // Holder to store the target player name
    public static class ReasonSelectionHolder implements InventoryHolder {
        public final String targetName;
        public ReasonSelectionHolder(String targetName) { this.targetName = targetName; }
        @Override
        public Inventory getInventory() { return null; }
    }
}