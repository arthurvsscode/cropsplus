package com.cropsplus.commands;

import com.cropsplus.CropsPlus;
import com.cropsplus.utils.ChatUtils;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

public class MainCommand implements CommandExecutor {
    private final CropsPlus plugin;

    public MainCommand(CropsPlus plugin) {
        this.plugin = plugin;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player)) {
            sender.sendMessage("Players only.");
            return true;
        }

        Player player = (Player) sender;

        if (args.length == 0) {
            plugin.getGuiManager().openMainMenu(player);
            return true;
        }

        if (args[0].equalsIgnoreCase("clearholo")) {
            if (!player.hasPermission("crops.admin")) {
                player.sendMessage(ChatUtils.color(plugin.getConfig().getString("messages.no-permission")));
                return true;
            }
            plugin.getHologramManager().removeAllHolograms();
            player.sendMessage(ChatUtils.color("&aAll holograms cleared."));
            return true;
        }

        if (args[0].equalsIgnoreCase("reload")) {
            if (!player.hasPermission("crops.admin")) {
                player.sendMessage(ChatUtils.color(plugin.getConfig().getString("messages.no-permission")));
                return true;
            }
            plugin.reloadConfig();
            player.sendMessage(ChatUtils.color(plugin.getConfig().getString("messages.reload")));
            return true;
        }

        return true;
    }
}