package com.cropsplus;

import com.cropsplus.commands.MainCommand;
import com.cropsplus.managers.*;
import com.cropsplus.listeners.CropListener;
import com.cropsplus.listeners.GuiListener;
import org.bukkit.plugin.java.JavaPlugin;

public class CropsPlus extends JavaPlugin {

    private static CropsPlus instance;
    private StorageManager storageManager;
    private QuestManager questManager;
    private AutomationManager automationManager;
    private HologramManager hologramManager;
    private GuiManager guiManager;

    @Override
    public void onEnable() {
        instance = this;
        saveDefaultConfig();

        // Initialize Managers
        storageManager = new StorageManager(this);
        hologramManager = new HologramManager(this);
        questManager = new QuestManager(this);
        automationManager = new AutomationManager(this);
        guiManager = new GuiManager(this);

        // Load Data
        storageManager.loadData();
        questManager.checkDailyReset();

        // Register Commands & Listeners
        getCommand("crops").setExecutor(new MainCommand(this));
        getServer().getPluginManager().registerEvents(new CropListener(this), this);
        getServer().getPluginManager().registerEvents(new GuiListener(this), this);

        // Start Automation Task
        automationManager.startTasks();

        getLogger().info("Crops+ has been enabled successfully!");
    }

    @Override
    public void onDisable() {
        if (automationManager != null) automationManager.stopTasks();
        if (hologramManager != null) hologramManager.removeAllHolograms(); // Cleanup displays
        if (storageManager != null) storageManager.saveData();
        getLogger().info("Crops+ has been disabled.");
    }

    public static CropsPlus getInstance() { return instance; }
    public StorageManager getStorageManager() { return storageManager; }
    public QuestManager getQuestManager() { return questManager; }
    public AutomationManager getAutomationManager() { return automationManager; }
    public HologramManager getHologramManager() { return hologramManager; }
    public GuiManager getGuiManager() { return guiManager; }
}