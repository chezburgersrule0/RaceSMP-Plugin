package com.racesmp.abilities;

import com.racesmp.RaceSMPPlugin;
import org.bukkit.*;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.scheduler.BukkitRunnable;

import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class RiftKeyAbility extends Ability {
    
    private RaceSMPPlugin plugin;
    private Map<UUID, Location> returnLocations;
    private Map<UUID, Long> portalEndTimes;
    
    public RiftKeyAbility(RaceSMPPlugin plugin) {
        super("rift_key", "Rift Key", 0);
        this.plugin = plugin;
        this.returnLocations = new HashMap<>();
        this.portalEndTimes = new HashMap<>();
    }
    
    @Override
    public ItemStack getAbilityItem() {
        ItemStack item = new ItemStack(Material.TRIPWIRE_HOOK);
        ItemMeta meta = item.getItemMeta();
        meta.setDisplayName(ChatColor.LIGHT_PURPLE + "Rift Key");
        meta.setLore(Arrays.asList(
            ChatColor.GRAY + "Right-click to open a rift",
            ChatColor.GRAY + "to The Whitespace",
            ChatColor.YELLOW + "5 second windup",
            ChatColor.YELLOW + "Portal lasts 10 seconds"
        ));
        item.setItemMeta(meta);
        return item;
    }
    
    @Override
    public void execute(Player player) {
        player.sendMessage(ChatColor.LIGHT_PURPLE + "Opening rift to The Whitespace...");
        player.playSound(player.getLocation(), Sound.BLOCK_PORTAL_TRIGGER, 1.0f, 0.5f);
        
        Location startLoc = player.getLocation();
        
        // 5 second windup
        new BukkitRunnable() {
            int count = 5;
            
            @Override
            public void run() {
                if (count > 0) {
                    player.sendTitle("", ChatColor.LIGHT_PURPLE + "" + count, 0, 20, 10);
                    player.playSound(player.getLocation(), Sound.BLOCK_NOTE_BLOCK_PLING, 1.0f, 1.0f);
                    player.getWorld().spawnParticle(Particle.PORTAL, player.getLocation(), 50, 1, 1, 1);
                    count--;
                } else {
                    // Open portal
                    createPortal(player, startLoc);
                    cancel();
                }
            }
        }.runTaskTimer(plugin, 0, 20);
    }
    
    private void createPortal(Player player, Location portalLoc) {
        World whitespace = Bukkit.getWorld("racesmp_whitespace");
        if (whitespace == null) {
            player.sendMessage(ChatColor.RED + "The Whitespace dimension is not loaded!");
            return;
        }
        
        // Store return location
        returnLocations.put(player.getUniqueId(), portalLoc);
        
        // Teleport to 0,0 in Whitespace
        Location targetLoc = new Location(whitespace, 0.5, 65, 0.5);
        player.teleport(targetLoc);
        player.playSound(targetLoc, Sound.ENTITY_ENDERMAN_TELEPORT, 1.0f, 0.5f);
        player.sendMessage(ChatColor.LIGHT_PURPLE + "You have entered The Whitespace!");
        
        // Set portal end time
        portalEndTimes.put(player.getUniqueId(), System.currentTimeMillis() + 10000);
        
        // Visual effect at portal location
        new BukkitRunnable() {
            int ticks = 0;
            
            @Override
            public void run() {
                if (ticks >= 200) { // 10 seconds
                    cancel();
                    return;
                }
                
                portalLoc.getWorld().spawnParticle(Particle.PORTAL, portalLoc, 10, 0.5, 1, 0.5);
                ticks++;
            }
        }.runTaskTimer(plugin, 0, 1);
    }
    
    public void exitWhitespace(Player player) {
        Location returnLoc = returnLocations.get(player.getUniqueId());
        Long endTime = portalEndTimes.get(player.getUniqueId());
        
        if (returnLoc == null) {
            player.sendMessage(ChatColor.RED + "No return location found!");
            return;
        }
        
        if (endTime != null && System.currentTimeMillis() > endTime) {
            player.sendMessage(ChatColor.RED + "The portal has closed!");
            returnLocations.remove(player.getUniqueId());
            portalEndTimes.remove(player.getUniqueId());
            return;
        }
        
        player.teleport(returnLoc);
        player.playSound(returnLoc, Sound.ENTITY_ENDERMAN_TELEPORT, 1.0f, 0.5f);
        player.sendMessage(ChatColor.LIGHT_PURPLE + "You have returned from The Whitespace!");
        
        returnLocations.remove(player.getUniqueId());
        portalEndTimes.remove(player.getUniqueId());
    }
    
    public boolean hasActivePortal(Player player) {
        Long endTime = portalEndTimes.get(player.getUniqueId());
        return endTime != null && System.currentTimeMillis() <= endTime;
    }
}
