package com.yourname.cpslimiter;

import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.ChatColor;

public class CpsLimiterCommand implements CommandExecutor {
    
    private final CpsLimiterPlugin plugin;
    private final ConfigManager config;
    
    public CpsLimiterCommand(CpsLimiterPlugin plugin, ConfigManager config) {
        this.plugin = plugin;
        this.config = config;
    }
    
    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!sender.hasPermission("cpslimiter.admin")) {
            sender.sendMessage(ChatColor.RED + "You don't have permission to use this command!");
            return true;
        }
        
        if (args.length == 0 || args[0].equalsIgnoreCase("reload")) {
            try {
                plugin.reload();
                String message = ChatColor.translateAlternateColorCodes('&', config.getReloadSuccessMessage());
                sender.sendMessage(message);
            } catch (Exception e) {
                String message = ChatColor.translateAlternateColorCodes('&', config.getReloadErrorMessage());
                sender.sendMessage(message);
                plugin.getLogger().severe("Error reloading config: " + e.getMessage());
                e.printStackTrace();
            }
            return true;
        }
        
        sender.sendMessage(ChatColor.YELLOW + "Usage: /cpslimiter [reload]");
        return true;
    }
}

