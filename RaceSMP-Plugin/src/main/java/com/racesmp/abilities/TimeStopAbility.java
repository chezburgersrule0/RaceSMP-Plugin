package com.racesmp.abilities;

import com.racesmp.RaceSMPPlugin;
import com.racesmp.models.PlayerData;
import org.bukkit.*;
import org.bukkit.entity.Entity;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.entity.Projectile;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.util.Vector;

import java.util.*;

public class TimeStopAbility extends Ability {
    
    private RaceSMPPlugin plugin;
    
    public TimeStopAbility(RaceSMPPlugin plugin) {
        super("time_stop", "Time Stop", 10);
        this.plugin = plugin;
    }
    
    @Override
    public ItemStack getAbilityItem() {
        ItemStack item = new ItemStack(Material.RECOVERY_COMPASS);
        ItemMeta meta = item.getItemMeta();
        meta.setDisplayName(ChatColor.LIGHT_PURPLE + "Time Stop");
        meta.setLore(Arrays.asList(
            ChatColor.GRAY + "Right-click to stop time",
            ChatColor.GRAY + "5x5 area frozen for 2 seconds",
            ChatColor.GRAY + "Entities & projectiles frozen",
            ChatColor.GRAY + "Follows you",
            ChatColor.YELLOW + "Cooldown: 10 seconds"
        ));
        item.setItemMeta(meta);
        return item;
    }
    
    @Override
    public void execute(Player player) {
        if (plugin.getAbilityManager().isOnCooldown(player, getId())) {
            long remaining = plugin.getAbilityManager().getRemainingCooldown(player, getId());
            player.sendMessage(ChatColor.RED + "Cooldown: " + remaining + " seconds");
            return;
        }
        
        PlayerData data = plugin.getDataManager().getPlayerData(player.getUniqueId());
        data.setTimeStopActive(true);
        
        player.sendMessage(ChatColor.LIGHT_PURPLE + "⏸ TIME STOP!");
        player.playSound(player.getLocation(), Sound.BLOCK_PORTAL_TRIGGER, 1.0f, 0.5f);
        player.getWorld().spawnParticle(Particle.REVERSE_PORTAL, player.getLocation(), 100, 2.5, 2.5, 2.5);
        
        // Store frozen entities and their velocities
        Map<Entity, Vector> frozenEntities = new HashMap<>();
        
        // Freeze time for 2 seconds
        new BukkitRunnable() {
            int ticks = 0;
            final int duration = 40; // 2 seconds
            
            @Override
            public void run() {
                if (!player.isOnline() || ticks >= duration) {
                    // Unfreeze all entities
                    for (Map.Entry<Entity, Vector> entry : frozenEntities.entrySet()) {
                        if (entry.getKey().isValid()) {
                            entry.getKey().setVelocity(entry.getValue());
                            entry.getKey().setGravity(true);
                        }
                    }
                    
                    data.setTimeStopActive(false);
                    if (player.isOnline()) {
                        player.sendMessage(ChatColor.GRAY + "Time resumes.");
                        player.playSound(player.getLocation(), Sound.BLOCK_PORTAL_AMBIENT, 0.5f, 1.0f);
                    }
                    cancel();
                    return;
                }
                
                Location center = player.getLocation();
                
                // Freeze entities in 5x5 area
                for (Entity entity : center.getWorld().getNearbyEntities(center, 2.5, 2.5, 2.5)) {
                    if (entity.equals(player)) continue;
                    
                    // Store original velocity if not already frozen
                    if (!frozenEntities.containsKey(entity)) {
                        frozenEntities.put(entity, entity.getVelocity().clone());
                    }
                    
                    // Freeze entity
                    entity.setVelocity(new Vector(0, 0, 0));
                    entity.setGravity(false);
                    
                    // Apply glowing effect to show it's frozen
                    if (entity instanceof LivingEntity) {
                        ((LivingEntity) entity).addPotionEffect(
                            new org.bukkit.potion.PotionEffect(
                                org.bukkit.potion.PotionEffectType.GLOWING, 10, 0, false, false
                            )
                        );
                    }
                }
                
                // Visual effects
                if (ticks % 5 == 0) {
                    center.getWorld().spawnParticle(Particle.END_ROD, center, 20, 2.5, 2.5, 2.5, 0);
                    center.getWorld().spawnParticle(Particle.REVERSE_PORTAL, center, 10, 2.5, 2.5, 2.5, 0);
                }
                
                ticks++;
            }
        }.runTaskTimer(plugin, 0, 1);
        
        // Set cooldown
        plugin.getAbilityManager().setCooldown(player, getId(), getCooldown());
    }
}
