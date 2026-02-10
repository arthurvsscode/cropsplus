package com.cropsplus.gui;

import com.cropsplus.CropsPlus;
import com.cropsplus.model.CropField;
import com.cropsplus.model.Quest;
import com.cropsplus.utils.ChatUtils;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class GuiManager {
    private final CropsPlus plugin;

    public GuiManager(CropsPlus plugin) {
        this.plugin = plugin;
    }

    public void openMainMenu(Player player) {
        Inventory inv = Bukkit.createInventory(null, 27, ChatUtils.color("&8Crops+ Main Menu"));

        inv.setItem(11, createItem(Material.WRITABLE_BOOK, "&6Daily Quests", "&7Click to view today's quests."));
        inv.setItem(13, createItem(Material.DIAMOND_HOE, "&bAutomations", "&7Manage your automated fields."));
        inv.setItem(15, createItem(Material.PAPER, "&eStats", "&7View your farming statistics."));

        player.openInventory(inv);
    }

    public void openQuestsMenu(Player player) {
        Inventory inv = Bukkit.createInventory(null, 27, ChatUtils.color("&8Daily Quests"));
        
        List<Quest> quests = plugin.getQuestManager().getDailyQuests();
        Map<String, Integer> progress = plugin.getStorageManager().getPlayerProgress(player.getUniqueId());

        int slot = 10;
        for (Quest quest : quests) {
            int current = progress.getOrDefault(quest.getId(), 0);
            String status = current >= quest.getRequiredAmount() ? "&aCOMPLETED" : "&e" + current + "/" + quest.getRequiredAmount();
            
            inv.setItem(slot++, createItem(quest.getTargetCrop(), "&6" + quest.getDescription(), 
                "&7Target: " + quest.getTargetCrop().name(),
                "&7Progress: " + status,
                "&7Reward: " + quest.getReward()));
        }

        inv.setItem(22, createItem(Material.ARROW, "&cBack", "&7Return to Main Menu"));
        player.openInventory(inv);
    }

    public void openAutomationMenu(Player player) {
        Inventory inv = Bukkit.createInventory(null, 54, ChatUtils.color("&8Your Automation Fields"));
        
        List<CropField> fields = plugin.getStorageManager().getFields();
        for (CropField field : fields) {
            if (field.getOwner().equals(player.getUniqueId())) {
                inv.addItem(createItem(Material.HAY_BLOCK, "&aField", 
                    "&7Location: " + field.getCenter().getBlockX() + ", " + field.getCenter().getBlockZ(),
                    "&eClick to Teleport"));
            }
        }

        inv.setItem(49, createItem(Material.EMERALD_BLOCK, "&aCreate Field", "&7Click to create a field at your location."));
        player.openInventory(inv);
    }

    private ItemStack createItem(Material mat, String name, String... lore) {
        ItemStack item = new ItemStack(mat);
        ItemMeta meta = item.getItemMeta();
        meta.setDisplayName(ChatUtils.color(name));
        List<String> l = new ArrayList<>();
        for (String s : lore) l.add(ChatUtils.color(s));
        meta.setLore(l);
        item.setItemMeta(meta);
        return item;
    }
}