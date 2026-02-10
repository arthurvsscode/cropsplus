package com.example.banpanel;

import org.bukkit.plugin.java.JavaPlugin;

public class BanPanelPlugin extends JavaPlugin {

    @Override
    public void onEnable() {
        getCommand("ban-panel").setExecutor(new CommandBanPanel(this));
        getServer().getPluginManager().registerEvents(new BanGuiListener(this), this);
        getLogger().info("BanPanel has been enabled!");
    }

    @Override
    public void onDisable() {
        getLogger().info("BanPanel has been disabled!");
    }
}