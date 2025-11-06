package com.yourname.cpslimiter;

import org.bukkit.plugin.java.JavaPlugin;

public class CpsLimiterPlugin extends JavaPlugin {
    
    private CpsLimiterListener eventListener;
    private PacketCpsLimiter packetListener;
    private ConfigManager configManager;
    
    @Override
    public void onEnable() {
        // Load configuration
        saveDefaultConfig();
        configManager = new ConfigManager(this);
        
        // Initialize event-based listener
        if (configManager.isEventBasedEnabled()) {
            eventListener = new CpsLimiterListener(this, configManager);
            getServer().getPluginManager().registerEvents(eventListener, this);
            getLogger().info("Event-based CPS limiter enabled");
        }
        
        // Initialize packet-based listener (if ProtocolLib is available)
        if (configManager.isPacketBasedEnabled()) {
            if (getServer().getPluginManager().getPlugin("ProtocolLib") != null) {
                try {
                    packetListener = new PacketCpsLimiter(this, configManager);
                    packetListener.start();
                    getLogger().info("Packet-based CPS limiter enabled (ProtocolLib)");
                } catch (Exception e) {
                    getLogger().warning("Failed to initialize packet-based limiter: " + e.getMessage());
                    getLogger().warning("Falling back to event-based limiter only");
                }
            } else {
                getLogger().warning("Packet-based limiter is enabled but ProtocolLib is not installed!");
                getLogger().warning("Falling back to event-based limiter only");
            }
        }
        
        // Register command
        getCommand("cpslimiter").setExecutor(new CpsLimiterCommand(this, configManager));
        
        getLogger().info("CPS Limiter plugin enabled!");
    }
    
    @Override
    public void onDisable() {
        if (packetListener != null) {
            packetListener.stop();
        }
        
        if (eventListener != null) {
            eventListener.clearAll();
        }
        
        getLogger().info("CPS Limiter plugin disabled!");
    }
    
    public void reload() {
        reloadConfig();
        configManager.reload();
        
        // Re-register listeners if needed
        if (eventListener != null) {
            eventListener.clearAll();
        }
        
        if (configManager.isEventBasedEnabled()) {
            if (eventListener == null) {
                eventListener = new CpsLimiterListener(this, configManager);
            }
            getServer().getPluginManager().registerEvents(eventListener, this);
        }
        
        if (packetListener != null) {
            packetListener.stop();
            packetListener = null;
        }
        
        if (configManager.isPacketBasedEnabled()) {
            if (getServer().getPluginManager().getPlugin("ProtocolLib") != null) {
                try {
                    packetListener = new PacketCpsLimiter(this, configManager);
                    packetListener.start();
                } catch (Exception e) {
                    getLogger().warning("Failed to reinitialize packet-based limiter: " + e.getMessage());
                }
            }
        }
    }
}

