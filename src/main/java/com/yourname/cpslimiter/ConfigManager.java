package com.yourname.cpslimiter;

public class ConfigManager {
    
    private final CpsLimiterPlugin plugin;
    
    public ConfigManager(CpsLimiterPlugin plugin) {
        this.plugin = plugin;
    }
    
    public void reload() {
        plugin.reloadConfig();
    }
    
    public boolean isEventBasedEnabled() {
        return plugin.getConfig().getBoolean("event-based.enabled", true);
    }
    
    public boolean isPacketBasedEnabled() {
        return plugin.getConfig().getBoolean("packet-based.enabled", false);
    }
    
    public int getCpsLimit() {
        return plugin.getConfig().getInt("cps-limit", 15);
    }
    
    public long getCpsWindow() {
        return plugin.getConfig().getLong("cps-window", 1000L);
    }
    
    public String getCpsExceededMessage() {
        return plugin.getConfig().getString("messages.cps-exceeded", "&cYou are clicking above 15 CPS");
    }
    
    public String getReloadSuccessMessage() {
        return plugin.getConfig().getString("messages.reload-success", "&aCPS Limiter reloaded successfully!");
    }
    
    public String getReloadErrorMessage() {
        return plugin.getConfig().getString("messages.reload-error", "&cError reloading config!");
    }
}

