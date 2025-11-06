package com.yourname.cpslimiter;

import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.ChatColor;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public class CpsLimiterListener implements Listener {
    
    private final CpsLimiterPlugin plugin;
    private final ConfigManager config;
    
    // Map to store click timestamps for each player
    private final Map<UUID, ClickTracker> clickTrackers = new ConcurrentHashMap<>();
    
    public CpsLimiterListener(CpsLimiterPlugin plugin, ConfigManager config) {
        this.plugin = plugin;
        this.config = config;
    }
    
    @EventHandler(priority = EventPriority.HIGHEST)
    public void onPlayerInteract(PlayerInteractEvent event) {
        // Only check for left-click (attack) interactions
        if (event.getAction() != org.bukkit.event.block.Action.LEFT_CLICK_AIR &&
            event.getAction() != org.bukkit.event.block.Action.LEFT_CLICK_BLOCK) {
            return;
        }
        
        Player player = event.getPlayer();
        UUID playerId = player.getUniqueId();
        
        // Get or create click tracker for this player
        ClickTracker tracker = clickTrackers.computeIfAbsent(playerId, k -> new ClickTracker());
        
        long currentTime = System.currentTimeMillis();
        
        // Clean old clicks outside the window
        tracker.cleanOldClicks(currentTime, config.getCpsWindow());
        
        // Check if adding this click would exceed the limit
        if (tracker.getClicksInWindow() >= config.getCpsLimit()) {
            // Cancel the event to prevent the attack
            event.setCancelled(true);
            
            // Send message to player
            String message = ChatColor.translateAlternateColorCodes('&', config.getCpsExceededMessage());
            player.sendMessage(message);
            
            return;
        }
        
        // Add this click to the tracker
        tracker.addClick(currentTime);
    }
    
    public void clearAll() {
        clickTrackers.clear();
    }
    
    public void clearPlayer(UUID playerId) {
        clickTrackers.remove(playerId);
    }
    
    /**
     * Simple click tracker using a rolling window
     */
    private static class ClickTracker {
        private final java.util.List<Long> clicks = new java.util.ArrayList<>();
        
        public void addClick(long timestamp) {
            clicks.add(timestamp);
        }
        
        public void cleanOldClicks(long currentTime, long window) {
            long cutoff = currentTime - window;
            clicks.removeIf(timestamp -> timestamp < cutoff);
        }
        
        public int getClicksInWindow() {
            return clicks.size();
        }
    }
}

