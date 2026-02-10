package com.cropsplus.managers;

import com.cropsplus.CropsPlus;
import com.cropsplus.model.Quest;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

import java.time.LocalDate;
import java.util.*;

public class QuestManager {
    private final CropsPlus plugin;
    private final List<Quest> dailyQuests = new ArrayList<>();
    private LocalDate lastResetDate;

    public QuestManager(CropsPlus plugin) {
        this.plugin = plugin;
        this.lastResetDate = LocalDate.now();
        generateDailyQuests();
    }

    public void checkDailyReset() {
        if (!LocalDate.now().equals(lastResetDate)) {
            lastResetDate = LocalDate.now();
            plugin.getStorageManager().clearQuestProgress();
            generateDailyQuests();
            plugin.getServer().broadcastMessage(com.cropsplus.utils.ChatUtils.color("&6[Crops+] &eDaily quests have been reset!"));
        }
    }

    private void generateDailyQuests() {
        dailyQuests.clear();
        Random random = new Random(lastResetDate.toEpochDay()); // Seed ensures same quests for everyone that day
        
        Material[] crops = {Material.WHEAT, Material.CARROTS, Material.POTATOES, Material.BEETROOTS, Material.SWEET_BERRIES};
        List<String> rewards = plugin.getConfig().getStringList("quests.rewards");

        for (int i = 0; i < plugin.getConfig().getInt("quests.daily-amount"); i++) {
            Material crop = crops[random.nextInt(crops.length)];
            int amount = (random.nextInt(5) + 1) * 32;
            String rewardStr = rewards.get(random.nextInt(rewards.size()));
            
            dailyQuests.add(new Quest(
                "quest_" + i,
                "Harvest " + amount + " " + crop.name().toLowerCase().replace("_", " "),
                crop,
                amount,
                rewardStr
            ));
        }
    }

    public void addProgress(Player player, Material crop, int amount) {
        checkDailyReset();
        Map<String, Integer> progress = plugin.getStorageManager().getPlayerProgress(player.getUniqueId());
        
        for (Quest quest : dailyQuests) {
            if (quest.getTargetCrop() == crop) {
                int current = progress.getOrDefault(quest.getId(), 0);
                if (current < quest.getRequiredAmount()) {
                    int next = Math.min(current + amount, quest.getRequiredAmount());
                    progress.put(quest.getId(), next);
                    
                    if (next >= quest.getRequiredAmount() && current < quest.getRequiredAmount()) {
                        player.sendMessage(com.cropsplus.utils.ChatUtils.color("&a[Crops+] Quest Completed: " + quest.getDescription()));
                        giveReward(player, quest.getReward());
                    }
                }
            }
        }
    }

    private void giveReward(Player player, String rewardStr) {
        try {
            String[] parts = rewardStr.split(":");
            Material mat = Material.valueOf(parts[0]);
            int amt = Integer.parseInt(parts[1]);
            player.getInventory().addItem(new ItemStack(mat, amt));
        } catch (Exception e) {
            plugin.getLogger().warning("Invalid reward format: " + rewardStr);
        }
    }

    public List<Quest> getDailyQuests() { return dailyQuests; }
}