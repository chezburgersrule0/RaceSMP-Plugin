package com.racesmp.abilities;

import com.racesmp.RaceSMPPlugin;
import org.bukkit.*;
import org.bukkit.entity.Entity;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.util.Vector;

import java.util.*;

public class AriaAscensionAbility extends Ability {
    
    private RaceSMPPlugin plugin;
    
    public AriaAscensionAbility(RaceSMPPlugin plugin) {
        super("aria_ascension", "Aria Ascension", 120); // 2 minutes
        this.plugin = plugin;
    }
    
    @Override
    public ItemStack getAbilityItem() {
        ItemStack item = new ItemStack(Material.MUSIC_DISC_PIGSTEP);
        ItemMeta meta = item.getItemMeta();
        meta.setDisplayName(ChatColor.GOLD + "Aria Ascension");
        meta.setLore(Arrays.asList(
            ChatColor.GRAY + "Right-click for ultimate aria",
            ChatColor.YELLOW + "10x10 area combo:",
            ChatColor.WHITE + "  1. High note → drag up",
            ChatColor.GRAY + "  2. Low note → lightning",
            ChatColor.DARK_GRAY + "  3. Low note → 4x gravity slam",
            ChatColor.YELLOW + "Cooldown: 2 minutes"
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
        
        player.sendMessage(ChatColor.GOLD + "🎼 ARIA ASCENSION!");
        
        Location center = player.getLocation();
        List<LivingEntity> targets = new ArrayList<>();
        
        // Get all entities except player in 10x10
        for (Entity entity : center.getWorld().getNearbyEntities(center, 5, 5, 5)) {
            if (entity instanceof LivingEntity && entity != player) {
                targets.add((LivingEntity) entity);
            }
        }
        
        // Phase 1: High note - drag up (0.5 seconds)
        new BukkitRunnable() {
            @Override
            public void run() {
                // High note
                player.playNote(center, Instrument.PIANO, new Note(2, Note.Tone.C, true));
                player.playSound(center, Sound.BLOCK_NOTE_BLOCK_CHIME, 2.0f, 2.0f);
                
                // Drag entities up
                for (LivingEntity target : targets) {
                    if (target.isValid()) {
                        target.setVelocity(new Vector(0, 1.5, 0)); // Lift up
                        target.getWorld().spawnParticle(Particle.NOTE, target.getLocation(), 20, 0.5, 0.5, 0.5, 1);
                    }
                }
                
                // Epic visual effects
                center.getWorld().spawnParticle(Particle.END_ROD, center, 100, 5, 5, 5, 0.2);
                center.getWorld().spawnParticle(Particle.NOTE, center, 50, 5, 5, 5, 1);
                
                // Phase 2: Low note - lightning (1.0 seconds total)
                new BukkitRunnable() {
                    @Override
                    public void run() {
                        // Low note
                        player.playNote(center, Instrument.PIANO, new Note(0, Note.Tone.C, false));
                        player.playSound(center, Sound.ENTITY_LIGHTNING_BOLT_THUNDER, 2.0f, 0.5f);
                        
                        // Lightning strikes
                        for (LivingEntity target : targets) {
                            if (target.isValid()) {
                                target.getWorld().strikeLightning(target.getLocation());
                                target.getWorld().spawnParticle(Particle.ELECTRIC_SPARK, target.getLocation(), 50, 0.5, 1, 0.5);
                            }
                        }
                        
                        // Phase 3: Low note - gravity slam (1.5 seconds total)
                        new BukkitRunnable() {
                            @Override
                            public void run() {
                                // Low note
                                player.playNote(center, Instrument.PIANO, new Note(0, Note.Tone.C, false));
                                player.playSound(center, Sound.ENTITY_WITHER_DEATH, 1.0f, 0.5f);
                                
                                // 4x gravity slam
                                for (LivingEntity target : targets) {
                                    if (target.isValid()) {
                                        Vector slamVelocity = new Vector(0, -4.0, 0); // 4x gravity down
                                        target.setVelocity(slamVelocity);
                                        target.getWorld().spawnParticle(Particle.EXPLOSION, target.getLocation(), 3);
                                        target.getWorld().spawnParticle(Particle.SMOKE, target.getLocation(), 30, 0.5, 1, 0.5);
                                    }
                                }
                                
                                // Final explosion effect
                                center.getWorld().spawnParticle(Particle.EXPLOSION, center, 20, 5, 1, 5);
                                center.getWorld().spawnParticle(Particle.SONIC_BOOM, center, 10, 5, 5, 5);
                                center.getWorld().playSound(center, Sound.ENTITY_GENERIC_EXPLODE, 2.0f, 0.8f);
                                
                                player.sendMessage(ChatColor.GRAY + "Aria complete.");
                            }
                        }.runTaskLater(plugin, 10); // 0.5 seconds later
                    }
                }.runTaskLater(plugin, 10); // 0.5 seconds later
            }
        }.runTaskLater(plugin, 1); // Start immediately
        
        // Set cooldown
        plugin.getAbilityManager().setCooldown(player, getId(), getCooldown());
    }
}
