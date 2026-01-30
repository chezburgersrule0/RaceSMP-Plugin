package com.racesmp.abilities;

import com.racesmp.RaceSMPPlugin;
import org.bukkit.*;
import org.bukkit.entity.Entity;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.util.Vector;

import java.util.Arrays;

public class MusicSurgeAbility extends Ability {
    
    private RaceSMPPlugin plugin;
    
    public MusicSurgeAbility(RaceSMPPlugin plugin) {
        super("music_surge", "Music Surge", 15);
        this.plugin = plugin;
    }
    
    @Override
    public ItemStack getAbilityItem() {
        ItemStack item = new ItemStack(Material.NOTE_BLOCK);
        ItemMeta meta = item.getItemMeta();
        meta.setDisplayName(ChatColor.YELLOW + "Music Surge");
        meta.setLore(Arrays.asList(
            ChatColor.GRAY + "Right-click to release surge",
            ChatColor.GRAY + "High-pitched note",
            ChatColor.YELLOW + "10 block knockback radius",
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
        
        Location center = player.getLocation();
        
        // Knockback all nearby entities
        for (Entity entity : player.getNearbyEntities(10, 10, 10)) {
            if (entity instanceof LivingEntity) {
                Vector direction = entity.getLocation().subtract(center).toVector().normalize();
                direction.multiply(2.5); // Strong knockback
                direction.setY(direction.getY() + 0.5); // Add upward component
                entity.setVelocity(direction);
            }
        }
        
        // Epic visual effects - expanding wave
        for (int i = 0; i < 10; i++) {
            final int radius = i;
            new org.bukkit.scheduler.BukkitRunnable() {
                @Override
                public void run() {
                    // Circle of particles
                    for (int angle = 0; angle < 360; angle += 10) {
                        double radians = Math.toRadians(angle);
                        double x = Math.cos(radians) * radius;
                        double z = Math.sin(radians) * radius;
                        Location particleLoc = center.clone().add(x, 0.5, z);
                        
                        center.getWorld().spawnParticle(Particle.NOTE, particleLoc, 1, 0, 0, 0, 1);
                        center.getWorld().spawnParticle(Particle.SONIC_BOOM, particleLoc, 1);
                    }
                }
            }.runTaskLater(plugin, i * 2);
        }
        
        // High-pitched sound
        player.playNote(center, Instrument.PIANO, new Note(2, Note.Tone.C, true));
        player.playSound(center, Sound.ENTITY_PLAYER_LEVELUP, 1.0f, 2.0f);
        player.playSound(center, Sound.BLOCK_NOTE_BLOCK_CHIME, 2.0f, 2.0f);
        
        player.sendMessage(ChatColor.YELLOW + "♫ MUSIC SURGE!");
        
        // Set cooldown
        plugin.getAbilityManager().setCooldown(player, getId(), getCooldown());
    }
}
