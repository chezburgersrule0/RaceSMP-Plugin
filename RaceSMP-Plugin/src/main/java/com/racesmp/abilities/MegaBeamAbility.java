package com.racesmp.abilities;

import com.racesmp.RaceSMPPlugin;
import com.racesmp.models.PlayerData;
import org.bukkit.*;
import org.bukkit.entity.Entity;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.util.RayTraceResult;
import org.bukkit.util.Vector;

import java.util.Arrays;

public class MegaBeamAbility extends Ability {
    
    private RaceSMPPlugin plugin;
    
    public MegaBeamAbility(RaceSMPPlugin plugin) {
        super("mega_beam", "Mega Beam", 120);
        this.plugin = plugin;
    }
    
    @Override
    public ItemStack getAbilityItem() {
        ItemStack item = new ItemStack(Material.OBSERVER);
        ItemMeta meta = item.getItemMeta();
        meta.setDisplayName(ChatColor.BLUE + "Mega Beam");
        meta.setLore(Arrays.asList(
            ChatColor.GRAY + "Right-click to fire beam",
            ChatColor.GRAY + "Requires 100% charge",
            ChatColor.GRAY + "50 block range",
            ChatColor.RED + "MASSIVE knockback",
            ChatColor.YELLOW + "4 second windup",
            ChatColor.YELLOW + "Cooldown: 2 minutes"
        ));
        item.setItemMeta(meta);
        return item;
    }
    
    @Override
    public void execute(Player player) {
        PlayerData data = plugin.getDataManager().getPlayerData(player.getUniqueId());
        
        if (data.getMegaBeamCharge() < 100) {
            player.sendMessage(ChatColor.RED + "Mega Beam not charged! (" + data.getMegaBeamCharge() + "%)");
            return;
        }
        
        if (plugin.getAbilityManager().isOnCooldown(player, getId())) {
            long remaining = plugin.getAbilityManager().getRemainingCooldown(player, getId());
            player.sendMessage(ChatColor.RED + "Cooldown: " + remaining + " seconds");
            return;
        }
        
        player.sendMessage(ChatColor.BLUE + "⚡ CHARGING MEGA BEAM...");
        player.playSound(player.getLocation(), Sound.BLOCK_BEACON_POWER_SELECT, 1.0f, 0.5f);
        
        // 4 second windup
        new BukkitRunnable() {
            int ticks = 0;
            final int windupTicks = 80; // 4 seconds
            
            @Override
            public void run() {
                if (!player.isOnline() || ticks >= windupTicks) {
                    if (player.isOnline() && ticks >= windupTicks) {
                        fireMegaBeam(player);
                    }
                    cancel();
                    return;
                }
                
                // Charging effects
                if (ticks % 10 == 0) {
                    player.playSound(player.getLocation(), Sound.BLOCK_BEACON_AMBIENT, 0.5f, 1.5f + (ticks / 80f));
                }
                
                player.getWorld().spawnParticle(Particle.ELECTRIC_SPARK, 
                    player.getEyeLocation(), 5, 0.2, 0.2, 0.2);
                player.getWorld().spawnParticle(Particle.ENCHANT, 
                    player.getEyeLocation(), 3, 0.3, 0.3, 0.3);
                
                ticks++;
            }
        }.runTaskTimer(plugin, 0, 1);
    }
    
    private void fireMegaBeam(Player player) {
        PlayerData data = plugin.getDataManager().getPlayerData(player.getUniqueId());
        
        // Consume charge
        data.setMegaBeamCharge(0);
        
        player.sendMessage(ChatColor.AQUA + "💥 MEGA BEAM FIRED!");
        player.playSound(player.getLocation(), Sound.ENTITY_WITHER_SHOOT, 2.0f, 0.5f);
        player.playSound(player.getLocation(), Sound.ENTITY_LIGHTNING_BOLT_THUNDER, 1.0f, 1.2f);
        
        Location start = player.getEyeLocation();
        Vector direction = start.getDirection();
        
        // Create beam particles and knock back entities
        for (int i = 0; i < 50; i++) {
            Location beamLoc = start.clone().add(direction.clone().multiply(i));
            
            // Beam particles
            beamLoc.getWorld().spawnParticle(Particle.ELECTRIC_SPARK, beamLoc, 10, 0.1, 0.1, 0.1, 0);
            beamLoc.getWorld().spawnParticle(Particle.SOUL_FIRE_FLAME, beamLoc, 5, 0.1, 0.1, 0.1, 0);
            beamLoc.getWorld().spawnParticle(Particle.FIREWORK, beamLoc, 3, 0.1, 0.1, 0.1, 0);
            
            // Check for entities to knock back
            for (Entity entity : beamLoc.getWorld().getNearbyEntities(beamLoc, 1.5, 1.5, 1.5)) {
                if (entity instanceof LivingEntity && entity != player) {
                    // MASSIVE knockback
                    Vector knockback = direction.clone().multiply(5.0);
                    knockback.setY(knockback.getY() + 1.0); // Add upward component
                    entity.setVelocity(knockback);
                    
                    // Visual effect on hit
                    entity.getWorld().spawnParticle(Particle.EXPLOSION, entity.getLocation(), 3);
                }
            }
            
            // Stop if hit solid block
            if (beamLoc.getBlock().getType().isSolid()) {
                beamLoc.getWorld().spawnParticle(Particle.EXPLOSION, beamLoc, 10, 0.5, 0.5, 0.5);
                break;
            }
        }
        
        // Set cooldown
        plugin.getAbilityManager().setCooldown(player, getId(), getCooldown());
    }
}
