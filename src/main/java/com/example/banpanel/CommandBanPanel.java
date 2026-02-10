package com.example.banpanel;

import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.InventoryHolder;

public class CommandBanPanel implements CommandExecutor {

    private final BanPanelPlugin plugin;

    public CommandBanPanel(BanPanelPlugin plugin) {
        this.plugin = plugin;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player)) {
            sender.sendMessage(ChatColor.RED + "Only players can use this command.");
            return true;
        }

        Player admin = (Player) sender;
        openPlayerSelectionGui(admin);
        return true;
    }

    public static void openPlayerSelectionGui(Player admin) {
        Inventory gui = Bukkit.createInventory(new PlayerSelectionHolder(), 54, ChatColor.DARK_GRAY + "Ban Panel > Select Player");

        // Fill borders
        for (int i = 0; i < 9; i++) gui.setItem(i, ItemBuilder.create(Material.BLACK_STAINED_GLASS_PANE, " "));
        for (int i = 45; i < 54; i++) gui.setItem(i, ItemBuilder.create(Material.BLACK_STAINED_GLASS_PANE, " "));
        for (int i = 0; i < 54; i += 9) gui.setItem(i, ItemBuilder.create(Material.BLACK_STAINED_GLASS_PANE, " "));
        for (int i = 8; i < 54; i += 9) gui.setItem(i, ItemBuilder.create(Material.BLACK_STAINED_GLASS_PANE, " "));

        // Add online players
        for (Player p : Bukkit.getOnlinePlayers()) {
            if (p.getName().equals(admin.getName())) continue; // Skip self

            gui.addItem(ItemBuilder.createSkull(p, 
                ChatColor.RED + p.getName(), 
                ChatColor.GRAY + "UUID: " + ChatColor.DARK_GRAY + p.getUniqueId().toString(),
                "",
                ChatColor.YELLOW + "Click to select for ban"
            ));
        }

        admin.openInventory(gui);
    }

    // Marker class for InventoryHolder check
    public static class PlayerSelectionHolder implements InventoryHolder {
        @Override
        public Inventory getInventory() { return null; }
    }
}