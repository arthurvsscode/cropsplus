package com.example.simplevanish;

import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

public class SimpleVanish extends JavaPlugin implements Listener, CommandExecutor {

    private final Set<UUID> vanishedPlayers = new HashSet<>();

    @Override
    public void onEnable() {
        // Register command
        if (getCommand("vanish") != null) {
            getCommand("vanish").setExecutor(this);
        }

        // Register events
        getServer().getPluginManager().registerEvents(this, this);
        
        getLogger().info("SimpleVanish has been enabled!");
    }

    @Override
    public void onDisable() {
        // Make everyone visible again before shutting down to prevent glitches
        for (UUID uuid : vanishedPlayers) {
            Player p = Bukkit.getPlayer(uuid);
            if (p != null && p.isOnline()) {
                for (Player online : Bukkit.getOnlinePlayers()) {
                    online.showPlayer(this, p);
                }
                p.sendMessage(ChatColor.RED + "Plugin disabled, you are now visible.");
            }
        }
        vanishedPlayers.clear();
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player)) {
            sender.sendMessage(ChatColor.RED + "Only players can use this command.");
            return true;
        }

        Player player = (Player) sender;

        if (!player.hasPermission("simplevanish.use")) {
            player.sendMessage(ChatColor.RED + "You do not have permission to use this command.");
            return true;
        }

        if (vanishedPlayers.contains(player.getUniqueId())) {
            // Re-appear
            vanishedPlayers.remove(player.getUniqueId());
            for (Player target : Bukkit.getOnlinePlayers()) {
                target.showPlayer(this, player);
            }
            player.sendMessage(ChatColor.GREEN + "You are now visible!");
        } else {
            // Vanish
            vanishedPlayers.add(player.getUniqueId());
            for (Player target : Bukkit.getOnlinePlayers()) {
                // Don't hide from self or other admins (optional, here we hide from everyone except self)
                if (!target.equals(player)) {
                    target.hidePlayer(this, player);
                }
            }
            player.sendMessage(ChatColor.AQUA + "You have vanished!");
        }

        return true;
    }

    @EventHandler
    public void onPlayerJoin(PlayerJoinEvent event) {
        Player joiner = event.getPlayer();

        // Hide already vanished players from the new joiner
        for (UUID uuid : vanishedPlayers) {
            Player vanishedPlayer = Bukkit.getPlayer(uuid);
            if (vanishedPlayer != null && vanishedPlayer.isOnline()) {
                joiner.hidePlayer(this, vanishedPlayer);
            }
        }

        // Note: Generally, if the joiner themselves was vanished previously,
        // we would need persistent storage to handle that. 
        // For this simple example, they join as visible.
    }

    @EventHandler
    public void onPlayerQuit(PlayerQuitEvent event) {
        // Cleanup memory when a vanished player quits
        vanishedPlayers.remove(event.getPlayer().getUniqueId());
    }
}