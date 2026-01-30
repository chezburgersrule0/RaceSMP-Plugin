package com.racesmp.abilities;

import com.racesmp.RaceSMPPlugin;
import com.racesmp.models.PlayerData;
import org.bukkit.*;
import org.bukkit.block.Block;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.scheduler.BukkitRunnable;

import java.util.Arrays;

public class MemoryCallAbility extends Ability {
    
    private RaceSMPPlugin plugin;
    
    public MemoryCallAbility(RaceSMPPlugin plugin) {
        super("memory_call", "Memory Call", 0);
        this.plugin = plugin;
    }
    
    @Override
    public ItemStack getAbilityItem() {
        // Waypoint placer
        ItemStack waypoint = new ItemStack(Material.LODESTONE);
        ItemMeta meta = waypoint.getItemMeta();
        meta.setDisplayName(ChatColor.GOLD + "Pathfinder's Waypoint");
        meta.setLore(Arrays.asList(
            ChatColor.GRAY + "Place to set your waypoint",
            ChatColor.GRAY + "Use Memory Key to teleport"
        ));
        waypoint.setItemMeta(meta);
        
        return waypoint;
    }
    
    public ItemStack getMemoryKey() {
        ItemStack key = new ItemStack(Material.ECHO_SHARD);
        ItemMeta meta = key.getItemMeta();
        meta.setDisplayName(ChatColor.LIGHT_PURPLE + "Memory Key");
        meta.setLore(Arrays.asList(
            ChatColor.GRAY + "Right-click to create portal",
            ChatColor.GRAY + "to your waypoint",
            ChatColor.YELLOW + "5 second windup",
            ChatColor.YELLOW + "4x4 teleport circle"
        ));
        key.setItemMeta(meta);
        return key;
    }
    
    @Override
    public void execute(Player player) {
        PlayerData data = plugin.getDataManager().getPlayerData(player.getUniqueId());
        
        if (data.getWaypoint() == null) {
            player.sendMessage(ChatColor.RED + "You haven't set a waypoint yet!");
            return;
        }
        
        player.sendMessage(ChatColor.LIGHT_PURPLE + "Summoning memory portal...");
        player.playSound(player.getLocation(), Sound.BLOCK_BEACON_ACTIVATE, 1.0f, 1.5f);
        
        Location castLoc = player.getLocation();
        Location waypoint = data.getWaypoint();
        
        // 5 second windup
        new BukkitRunnable() {
            int count = 5;
            
            @Override
            public void run() {
                if (count > 0) {
                    player.sendTitle("", ChatColor.LIGHT_PURPLE + "" + count, 0, 20, 10);
                    player.playSound(castLoc, Sound.BLOCK_NOTE_BLOCK_CHIME, 1.0f, 1.0f);
                    
                    // Create circle particles
                    for (int i = 0; i < 360; i += 20) {
                        double radians = Math.toRadians(i);
                        double x = castLoc.getX() + Math.cos(radians) * 2;
                        double z = castLoc.getZ() + Math.sin(radians) * 2;
                        Location particleLoc = new Location(castLoc.getWorld(), x, castLoc.getY(), z);
                        castLoc.getWorld().spawnParticle(Particle.ENCHANTMENT_TABLE, particleLoc, 1);
                    }
                    
                    count--;
                } else {
                    // Teleport all entities in 4x4 circle (2 block radius)
                    teleportEntities(castLoc, waypoint);
                    cancel();
                }
            }
        }.runTaskTimer(plugin, 0, 20);
    }
    
    private void teleportEntities(Location circleLoc, Location destination) {
        for (Entity entity : circleLoc.getWorld().getNearbyEntities(circleLoc, 2, 2, 2)) {
            if (entity instanceof Player) {
                entity.teleport(destination);
                ((Player) entity).playSound(destination, Sound.ENTITY_ENDERMAN_TELEPORT, 1.0f, 1.0f);
                ((Player) entity).sendMessage(ChatColor.LIGHT_PURPLE + "Teleported to waypoint!");
            }
        }
        
        // Visual effect
        circleLoc.getWorld().spawnParticle(Particle.PORTAL, circleLoc, 100, 2, 1, 2);
        destination.getWorld().spawnParticle(Particle.PORTAL, destination, 100, 2, 1, 2);
    }
    
    public void setWaypoint(Player player, Location location) {
        PlayerData data = plugin.getDataManager().getPlayerData(player.getUniqueId());
        data.setWaypoint(location);
        plugin.getDataManager().savePlayerData(player.getUniqueId());
        
        player.sendMessage(ChatColor.GOLD + "Waypoint set!");
        player.playSound(location, Sound.BLOCK_BEACON_POWER_SELECT, 1.0f, 1.0f);
        location.getWorld().spawnParticle(Particle.TOTEM, location, 50, 1, 1, 1);
        
        // Give memory key if they don't have it
        if (!player.getInventory().contains(getMemoryKey())) {
            player.getInventory().addItem(getMemoryKey());
            player.sendMessage(ChatColor.LIGHT_PURPLE + "Received Memory Key!");
        }
    }
}
