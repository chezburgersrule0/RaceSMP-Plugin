package com.racesmp.listeners;

import com.racesmp.RaceSMPPlugin;
import com.racesmp.models.PlayerData;
import org.bukkit.ChatColor;
import org.bukkit.Particle;
import org.bukkit.Sound;
import org.bukkit.entity.Player;
import org.bukkit.entity.Projectile;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.ProjectileHitEvent;

public class ProjectileListener implements Listener {
    
    private RaceSMPPlugin plugin;
    
    public ProjectileListener(RaceSMPPlugin plugin) {
        this.plugin = plugin;
    }
    
    @EventHandler
    public void onProjectileHit(ProjectileHitEvent event) {
        if (!(event.getHitEntity() instanceof Player)) {
            return;
        }
        
        Player player = (Player) event.getHitEntity();
        PlayerData data = plugin.getDataManager().getPlayerData(player.getUniqueId());
        
        // Check for Merfolk Bubble Shield
        if ("Merfolk".equals(data.getRaceName()) && data.hasBubbleShield()) {
            // Cancel the projectile hit
            event.setCancelled(true);
            
            // Increment projectile counter
            data.incrementBubbleShieldProjectiles();
            int count = data.getBubbleShieldProjectiles();
            
            // Visual and sound effects
            player.getWorld().spawnParticle(Particle.BUBBLE_POP, player.getLocation(), 20, 0.5, 0.5, 0.5);
            player.playSound(player.getLocation(), Sound.BLOCK_BUBBLE_COLUMN_BUBBLE_POP, 0.5f, 1.5f);
            
            player.sendMessage(ChatColor.BLUE + "Bubble Shield deflected projectile! (" + count + "/10)");
            
            // Remove projectile
            if (event.getEntity() instanceof Projectile) {
                event.getEntity().remove();
            }
            
            // Check if shield should dissipate
            if (count >= 10) {
                player.sendMessage(ChatColor.GRAY + "Bubble Shield dissipated (10 projectiles blocked)!");
                player.playSound(player.getLocation(), Sound.BLOCK_GLASS_BREAK, 0.5f, 1.0f);
            }
            return;
        }
        
        // Check for Hourfract Temporal Reverb (awakening passive)
        if ("Hourfract".equals(data.getRaceName()) && data.hasSkill("temporal_reverb")) {
            // Check if projectile is within 1x1 area (0.5 block radius)
            if (event.getEntity().getLocation().distance(player.getLocation()) <= 0.5) {
                // Freeze projectile temporarily
                event.setCancelled(true);
                
                Projectile projectile = event.getEntity();
                org.bukkit.util.Vector originalVelocity = projectile.getVelocity().clone();
                
                // Freeze for a moment
                projectile.setVelocity(new org.bukkit.util.Vector(0, 0, 0));
                projectile.setGravity(false);
                
                // Visual effect
                player.getWorld().spawnParticle(Particle.END_ROD, projectile.getLocation(), 5, 0.1, 0.1, 0.1);
                player.playSound(player.getLocation(), Sound.BLOCK_PORTAL_AMBIENT, 0.3f, 2.0f);
                
                // Un-freeze after 0.5 seconds
                new org.bukkit.scheduler.BukkitRunnable() {
                    @Override
                    public void run() {
                        if (projectile.isValid() && !projectile.isDead()) {
                            projectile.setVelocity(originalVelocity);
                            projectile.setGravity(true);
                        }
                    }
                }.runTaskLater(plugin, 10); // 0.5 seconds
            }
        }
    }
}
