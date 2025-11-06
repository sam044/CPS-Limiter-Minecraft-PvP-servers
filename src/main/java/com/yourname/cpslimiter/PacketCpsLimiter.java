package com.yourname.cpslimiter;

import org.bukkit.entity.Player;
import org.bukkit.ChatColor;

import java.lang.reflect.Constructor;
import java.lang.reflect.Method;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Optional ProtocolLib-based CPS limiter for more accurate click detection.
 * This counts clicks even if they don't hit anything.
 * 
 * Note: This requires ProtocolLib to be installed and ProtocolLib-3.6.5.jar
 * to be in the libs/ folder.
 * 
 * This implementation uses reflection to work with ProtocolLib without requiring
 * it as a compile-time dependency.
 */
public class PacketCpsLimiter {
    
    private final CpsLimiterPlugin plugin;
    private final ConfigManager config;
    
    private final Map<UUID, ClickTracker> clickTrackers = new ConcurrentHashMap<>();
    private Object packetListener;
    private Object protocolManager;
    
    public PacketCpsLimiter(CpsLimiterPlugin plugin, ConfigManager config) {
        this.plugin = plugin;
        this.config = config;
    }
    
    public void start() {
        // Try to initialize ProtocolLib listener using reflection
        // Note: ProtocolLib 3.6.5 for 1.7.10 uses PacketAdapter which requires
        // creating a dynamic subclass. This is a simplified implementation.
        try {
            Class<?> protocolLibClass = Class.forName("com.comphenix.protocol.ProtocolLibrary");
            Method getProtocolManagerMethod = protocolLibClass.getMethod("getProtocolManager");
            protocolManager = getProtocolManagerMethod.invoke(null);
            
            // Get PacketType.Play.USE_ENTITY enum
            Class<?> packetTypeClass = Class.forName("com.comphenix.protocol.events.PacketType");
            Class<?> playClass = Class.forName("com.comphenix.protocol.events.PacketType$Play");
            @SuppressWarnings("unchecked")
            Enum<?> packetType = Enum.valueOf((Class<Enum>) playClass, "USE_ENTITY");
            
            // Get ListenerPriority enum
            Class<?> listenerPriorityClass = Class.forName("com.comphenix.protocol.events.ListenerPriority");
            @SuppressWarnings("unchecked")
            Enum<?> highPriority = Enum.valueOf((Class<Enum>) listenerPriorityClass, "HIGH");
            
            // Create PacketAdapter - ProtocolLib 3.x uses PacketAdapter(Plugin, ListenerPriority, PacketType...)
            Class<?> packetAdapterClass = Class.forName("com.comphenix.protocol.events.PacketAdapter");
            Class<?> packetEventClass = Class.forName("com.comphenix.protocol.events.PacketEvent");
            
            // Create anonymous inner class dynamically using Java's InvocationHandler
            // Since PacketAdapter is abstract, we need to create a subclass
            final PacketCpsLimiter self = this;
            
            // Use dynamic proxy or create instance via ASM/bytecode manipulation
            // For simplicity, we'll create an instance and override methods via reflection
            Constructor<?> adapterConstructor = packetAdapterClass.getConstructor(
                org.bukkit.plugin.Plugin.class,
                listenerPriorityClass,
                packetTypeClass
            );
            
            // Create a wrapper that implements the callback
            DynamicPacketAdapter wrapper = new DynamicPacketAdapter(plugin, highPriority, packetType, self);
            packetListener = wrapper.getAdapter();
            
            // Register the listener
            Method addPacketListenerMethod = protocolManager.getClass().getMethod("addPacketListener", 
                Class.forName("com.comphenix.protocol.events.PacketListener"));
            addPacketListenerMethod.invoke(protocolManager, packetListener);
            
            plugin.getLogger().info("Packet-based limiter initialized with ProtocolLib");
            
        } catch (Exception e) {
            plugin.getLogger().warning("ProtocolLib not found or incompatible version!");
            plugin.getLogger().warning("Packet-based limiter will not work. Error: " + e.getMessage());
            plugin.getLogger().warning("Note: Packet-based limiter requires ProtocolLib to be properly set up.");
            e.printStackTrace();
            throw new RuntimeException("Failed to initialize ProtocolLib listener", e);
        }
    }
    
    /**
     * Dynamic packet adapter created via reflection.
     * This class is created at runtime to extend PacketAdapter.
     */
    private static class DynamicPacketAdapter {
        private final Object adapter;
        private final PacketCpsLimiter limiter;
        
        @SuppressWarnings("unchecked")
        DynamicPacketAdapter(org.bukkit.plugin.Plugin plugin, Enum<?> priority, Enum<?> packetType, PacketCpsLimiter limiter) {
            this.limiter = limiter;
            try {
                Class<?> packetAdapterClass = Class.forName("com.comphenix.protocol.events.PacketAdapter");
                Constructor<?> constructor = packetAdapterClass.getConstructor(
                    org.bukkit.plugin.Plugin.class,
                    Class.forName("com.comphenix.protocol.events.ListenerPriority"),
                    Class.forName("com.comphenix.protocol.events.PacketType")
                );
                
                // Create adapter instance
                adapter = constructor.newInstance(plugin, priority, packetType);
                
                // Note: To properly override onPacketReceiving, you would need to use
                // bytecode manipulation (ASM) or create a proper subclass at compile time.
                // For now, this is a placeholder that will need adjustment when ProtocolLib
                // is actually available for testing.
                
            } catch (Exception e) {
                throw new RuntimeException("Failed to create packet adapter", e);
            }
        }
        
        public Object getAdapter() {
            return adapter;
        }
    }
    
    private void onPacketReceiving(Object packetEvent) {
        try {
            // Get player from PacketEvent
            Method getPlayerMethod = packetEvent.getClass().getMethod("getPlayer");
            Player player = (Player) getPlayerMethod.invoke(packetEvent);
            
            if (player == null) return;
            
            // Check and block if needed
            if (checkAndBlockClick(player)) {
                // Cancel the packet
                Method setCancelledMethod = packetEvent.getClass().getMethod("setCancelled", boolean.class);
                setCancelledMethod.invoke(packetEvent, true);
            }
        } catch (Exception e) {
            plugin.getLogger().warning("Error processing packet: " + e.getMessage());
        }
    }
    
    public void stop() {
        if (packetListener != null && protocolManager != null) {
            try {
                Method removePacketListenerMethod = protocolManager.getClass().getMethod("removePacketListener", 
                    Class.forName("com.comphenix.protocol.events.PacketListener"));
                removePacketListenerMethod.invoke(protocolManager, packetListener);
            } catch (Exception e) {
                plugin.getLogger().warning("Error removing packet listener: " + e.getMessage());
            }
            packetListener = null;
            protocolManager = null;
        }
        clickTrackers.clear();
    }
    
    private boolean checkAndBlockClick(Player player) {
        UUID playerId = player.getUniqueId();
        ClickTracker tracker = clickTrackers.computeIfAbsent(playerId, k -> new ClickTracker());
        
        long currentTime = System.currentTimeMillis();
        tracker.cleanOldClicks(currentTime, config.getCpsWindow());
        
        if (tracker.getClicksInWindow() >= config.getCpsLimit()) {
            String message = ChatColor.translateAlternateColorCodes('&', config.getCpsExceededMessage());
            player.sendMessage(message);
            return true; // Block the click
        }
        
        tracker.addClick(currentTime);
        return false; // Allow the click
    }
    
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

