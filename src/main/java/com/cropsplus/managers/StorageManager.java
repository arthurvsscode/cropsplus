package com.cropsplus.managers;

import com.cropsplus.CropsPlus;
import com.cropsplus.model.CropField;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.configuration.file.YamlConfiguration;

import java.io.File;
import java.util.*;

public class StorageManager {
    private final CropsPlus plugin;
    private final File fieldsFile;
    private final File playerDataFile;
    private final List<CropField> fields = new ArrayList<>();
    private final Map<UUID, Map<String, Integer>> playerQuestProgress = new HashMap<>();

    public StorageManager(CropsPlus plugin) {
        this.plugin = plugin;
        this.fieldsFile = new File(plugin.getDataFolder(), "fields.yml");
        this.playerDataFile = new File(plugin.getDataFolder(), "playerdata.yml");
    }

    public void loadData() {
        // Load Fields
        if (fieldsFile.exists()) {
            YamlConfiguration config = YamlConfiguration.loadConfiguration(fieldsFile);
            if (config.contains("fields")) {
                for (String key : config.getConfigurationSection("fields").getKeys(false)) {
                    UUID owner = UUID.fromString(config.getString("fields." + key + ".owner"));
                    Location loc = config.getLocation("fields." + key + ".center");
                    int radius = config.getInt("fields." + key + ".radius");
                    fields.add(new CropField(owner, loc, radius));
                }
            }
        }

        // Load Player Quest Progress
        if (playerDataFile.exists()) {
            YamlConfiguration config = YamlConfiguration.loadConfiguration(playerDataFile);
            for (String uuidStr : config.getKeys(false)) {
                UUID uuid = UUID.fromString(uuidStr);
                Map<String, Integer> progress = new HashMap<>();
                if (config.contains(uuidStr + ".quests")) {
                    for (String questId : config.getConfigurationSection(uuidStr + ".quests").getKeys(false)) {
                        progress.put(questId, config.getInt(uuidStr + ".quests." + questId));
                    }
                }
                playerQuestProgress.put(uuid, progress);
            }
        }
    }

    public void saveData() {
        // Save Fields
        YamlConfiguration fieldsConfig = new YamlConfiguration();
        for (int i = 0; i < fields.size(); i++) {
            CropField field = fields.get(i);
            fieldsConfig.set("fields." + i + ".owner", field.getOwner().toString());
            fieldsConfig.set("fields." + i + ".center", field.getCenter());
            fieldsConfig.set("fields." + i + ".radius", field.getRadius());
        }
        try { fieldsConfig.save(fieldsFile); } catch (Exception e) { e.printStackTrace(); }

        // Save Player Data
        YamlConfiguration playerConfig = new YamlConfiguration();
        for (Map.Entry<UUID, Map<String, Integer>> entry : playerQuestProgress.entrySet()) {
            for (Map.Entry<String, Integer> questEntry : entry.getValue().entrySet()) {
                playerConfig.set(entry.getKey().toString() + ".quests." + questEntry.getKey(), questEntry.getValue());
            }
        }
        try { playerConfig.save(playerDataFile); } catch (Exception e) { e.printStackTrace(); }
    }

    public List<CropField> getFields() { return fields; }
    public void addField(CropField field) { fields.add(field); }
    public Map<String, Integer> getPlayerProgress(UUID uuid) {
        return playerQuestProgress.computeIfAbsent(uuid, k -> new HashMap<>());
    }
    
    public void clearQuestProgress() {
        playerQuestProgress.clear();
        saveData();
    }
}