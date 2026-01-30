package com.racesmp.abilities;

import com.racesmp.RaceSMPPlugin;
import org.bukkit.*;
import org.bukkit.entity.Entity;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.entity.Snowball;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.util.Vector;

import java.util.Arrays;

public class SharpShotAbility extends Ability {
    
    private RaceSMPPlugin plugin;
    
    public SharpShotAbility(RaceSMPPlugin plugin) {
        super("sharp_shot", "Sharp Shot", 15);
        this.plugin = plugin;
    }
    
    @Override
    public ItemStack getAbilityItem() {
        ItemStack item = new ItemStack(Material.MUSIC_DISC_5);
        ItemMeta meta = item.getItemMeta();
        meta.setDisplayName(ChatColor.GOLD + "Sharp Shot");
        meta.setLore(Arrays.asList(
            ChatColor.GRAY + "Right-click to shoot",
            ChatColor.GRAY + "Music note projectile",
            ChatColor.GRAY + "Explodes on impact (damage)",
            ChatColor.YELLOW + "Cooldown: 15 seconds"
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
        
        // Shoot projectile (using snowball as base)
        Snowball projectile = player.launchProjectile(Snowball.class);
        projectile.setVelocity(player.getLocation().getDirection().multiply(1.5));
        
        // Visual trail
        new BukkitRunnable() {
            @Override
            public void run() {
                if (!projectile.isValid() || projectile.isDead()) {
                    cancel();
                    return;
                }
                
                // Music note trail
                projectile.getWorld().spawnParticle(Particle.NOTE, projectile.getLocation(), 3, 0.1, 0.1, 0.1, 1);
                projectile.getWorld().spawnParticle(Particle.FIREWORK, projectile.getLocation(), 1, 0, 0, 0, 0);
            }
        }.runTaskTimer(plugin, 0, 1);
        
        // Detect impact
        new BukkitRunnable() {
            int ticks = 0;
            
            @Override
            public void run() {
                if (!projectile.isValid() || projectile.isDead() || ticks++ > 100) {
                    if (projectile.isValid()) {
                        explode(projectile.getLocation());
                        projectile.remove();
                    }
                    cancel();
                }
            }
        }.runTaskTimer(plugin, 0, 1);
        
        // Sound
        player.playNote(player.getLocation(), Instrument.PIANO, new Note(1, Note.Tone.F, true));
        player.playSound(player.getLocation(), Sound.ENTITY_FIREWORK_ROCKET_LAUNCH, 0.5f, 1.5f);
        
        player.sendMessage(ChatColor.GOLD + "♪ SHARP SHOT!");
        
        // Set cooldown
        plugin.getAbilityManager().setCooldown(player, getId(), getCooldown());
    }
    
    private void explode(Location location) {
        // Damage nearby entities
        for (Entity entity : location.getWorld().getNearbyEntities(location, 3, 3, 3)) {
            if (entity instanceof LivingEntity) {
                ((LivingEntity) entity).damage(8.0); // 4 hearts
            }
        }
        
        // Epic explosion effects
        location.getWorld().spawnParticle(Particle.NOTE, location, 50, 1, 1, 1, 1);
        location.getWorld().spawnParticle(Particle.EXPLOSION, location, 5);
        location.getWorld().spawnParticle(Particle.FIREWORK, location, 30, 1, 1, 1, 0.2);
        
        // Explosion sound
        location.getWorld().playSound(location, Sound.ENTITY_GENERIC_EXPLODE, 1.0f, 1.5f);
        location.getWorld().playSound(location, Sound.BLOCK_NOTE_BLOCK_CHIME, 2.0f, 0.5f);
    }
}
