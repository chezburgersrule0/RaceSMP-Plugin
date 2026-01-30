package com.racesmp.abilities;

import com.racesmp.RaceSMPPlugin;
import com.racesmp.models.PlayerData;
import org.bukkit.*;
import org.bukkit.attribute.Attribute;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.scheduler.BukkitRunnable;

import java.util.Arrays;

public class ShroomHaloAbility extends Ability {
    
    private RaceSMPPlugin plugin;
    
    public ShroomHaloAbility(RaceSMPPlugin plugin) {
        super("shroom_halo", "Shroom Halo", 0);
        this.plugin = plugin;
    }
    
    @Override
    public ItemStack getAbilityItem() {
        ItemStack item = new ItemStack(Material.RED_MUSHROOM);
        ItemMeta meta = item.getItemMeta();
        meta.setDisplayName(ChatColor.LIGHT_PURPLE + "Shroom Halo");
        meta.setLore(Arrays.asList(
            ChatColor.GRAY + "Right-click to add orbiting mushroom",
            ChatColor.GRAY + "+2 HP per mushroom",
            ChatColor.GRAY + "Max 5 mushrooms = +10 HP",
            ChatColor.GRAY + "Lasts 10 minutes",
            ChatColor.YELLOW + "Cost: 2 mushroom points per mushroom"
        ));
        item.setItemMeta(meta);
        return item;
    }
    
    @Override
    public void execute(Player player) {
        PlayerData data = plugin.getDataManager().getPlayerData(player.getUniqueId());
        
        if (data.getMushroomPoints() < 2) {
            player.sendMessage(ChatColor.RED + "Not enough mushroom points! (Need 2)");
            return;
        }
        
        if (data.getMushroomHaloCount() >= 5) {
            player.sendMessage(ChatColor.RED + "Maximum mushroom halo reached! (5/5)");
            return;
        }
        
        // Remove 2 mushroom points
        data.removeMushroomPoints(2);
        
        // Add one halo mushroom
        data.addMushroomHalo();
        int count = data.getMushroomHaloCount();
        
        // Set/extend duration to 10 minutes
        data.setMushroomHaloEndTime(System.currentTimeMillis() + 600000); // 10 minutes
        
        // Update max health (+2 HP per mushroom)
        try {
            double baseHealth = player.getAttribute(Attribute.GENERIC_MAX_HEALTH).getDefaultValue();
            player.getAttribute(Attribute.GENERIC_MAX_HEALTH).setBaseValue(baseHealth + (count * 2));
            // Heal to match new max health
            player.setHealth(Math.min(player.getHealth() + 2, player.getAttribute(Attribute.GENERIC_MAX_HEALTH).getValue()));
        } catch (Exception e) {
            // Ignore
        }
        
        // Visual effects
        player.getWorld().spawnParticle(Particle.HEART, player.getLocation().add(0, 2, 0), 5, 0.3, 0.3, 0.3);
        player.playSound(player.getLocation(), Sound.BLOCK_NOTE_BLOCK_CHIME, 1.0f, 1.5f);
        
        player.sendMessage(ChatColor.LIGHT_PURPLE + "Mushroom Halo: " + count + "/5 (+"+  (count * 2) + " HP)");
        
        // Start visual orbiting effect if this is the first mushroom
        if (count == 1) {
            startHaloVisuals(player);
        }
        
        // Schedule halo expiration (only if this extends the time)
        scheduleHaloExpiration(player, data);
    }
    
    private void startHaloVisuals(Player player) {
        new BukkitRunnable() {
            double angle = 0;
            
            @Override
            public void run() {
                if (!player.isOnline()) {
                    cancel();
                    return;
                }
                
                PlayerData data = plugin.getDataManager().getPlayerData(player.getUniqueId());
                int count = data.getMushroomHaloCount();
                
                if (count == 0) {
                    cancel();
                    return;
                }
                
                // Create orbiting mushroom particles
                Location head = player.getEyeLocation().add(0, 0.5, 0);
                
                for (int i = 0; i < count; i++) {
                    double currentAngle = angle + (i * (360.0 / count));
                    double radians = Math.toRadians(currentAngle);
                    double x = Math.cos(radians) * 0.7;
                    double z = Math.sin(radians) * 0.7;
                    
                    Location particleLoc = head.clone().add(x, 0, z);
                    
                    // Alternate between red and brown mushroom particles
                    if (i % 2 == 0) {
                        player.getWorld().spawnParticle(Particle.ITEM, particleLoc, 1, 0, 0, 0, 0,
                            new ItemStack(Material.RED_MUSHROOM));
                    } else {
                        player.getWorld().spawnParticle(Particle.ITEM, particleLoc, 1, 0, 0, 0, 0,
                            new ItemStack(Material.BROWN_MUSHROOM));
                    }
                }
                
                angle += 5; // Rotation speed
            }
        }.runTaskTimer(plugin, 0, 1); // Run every tick for smooth rotation
    }
    
    private void scheduleHaloExpiration(Player player, PlayerData data) {
        new BukkitRunnable() {
            @Override
            public void run() {
                if (!player.isOnline()) return;
                
                // Check if halo expired
                if (System.currentTimeMillis() >= data.getMushroomHaloEndTime()) {
                    // Remove halo
                    int oldCount = data.getMushroomHaloCount();
                    data.setMushroomHaloCount(0);
                    
                    // Reset max health
                    try {
                        double baseHealth = player.getAttribute(Attribute.GENERIC_MAX_HEALTH).getDefaultValue();
                        player.getAttribute(Attribute.GENERIC_MAX_HEALTH).setBaseValue(baseHealth);
                        // Adjust current health if needed
                        if (player.getHealth() > baseHealth) {
                            player.setHealth(baseHealth);
                        }
                    } catch (Exception e) {
                        // Ignore
                    }
                    
                    player.sendMessage(ChatColor.GRAY + "Your Mushroom Halo has expired.");
                    player.playSound(player.getLocation(), Sound.ENTITY_ITEM_BREAK, 1.0f, 0.8f);
                }
            }
        }.runTaskLater(plugin, 12000); // 10 minutes = 12000 ticks
    }
}
