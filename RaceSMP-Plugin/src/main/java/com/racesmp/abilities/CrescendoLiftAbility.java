package com.racesmp.abilities;

import com.racesmp.RaceSMPPlugin;
import org.bukkit.*;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import org.bukkit.scheduler.BukkitRunnable;

import java.util.Arrays;

public class CrescendoLiftAbility extends Ability {
    
    private RaceSMPPlugin plugin;
    
    public CrescendoLiftAbility(RaceSMPPlugin plugin) {
        super("crescendo_lift", "Crescendo Lift", 10);
        this.plugin = plugin;
    }
    
    @Override
    public ItemStack getAbilityItem() {
        ItemStack item = new ItemStack(Material.GOAT_HORN);
        ItemMeta meta = item.getItemMeta();
        meta.setDisplayName(ChatColor.LIGHT_PURPLE + "Crescendo Lift");
        meta.setLore(Arrays.asList(
            ChatColor.GRAY + "Right-click to ascend",
            ChatColor.GRAY + "Note tornado lifts you",
            ChatColor.AQUA + "Levitation 4 for 3 seconds",
            ChatColor.GRAY + "Plays crescendo tune",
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
        
        // Apply Levitation 4 for 3 seconds
        player.addPotionEffect(new PotionEffect(PotionEffectType.LEVITATION, 60, 3));
        
        player.sendMessage(ChatColor.LIGHT_PURPLE + "🎵 CRESCENDO LIFT!");
        
        // Play crescendo (rising notes)
        Note.Tone[] crescendo = {Note.Tone.C, Note.Tone.D, Note.Tone.E, Note.Tone.F, Note.Tone.G, Note.Tone.A, Note.Tone.B};
        
        new BukkitRunnable() {
            int noteIndex = 0;
            int ticks = 0;
            
            @Override
            public void run() {
                if (noteIndex >= crescendo.length || ticks >= 60) {
                    cancel();
                    return;
                }
                
                // Play note every 8 ticks (crescendo speed)
                if (ticks % 8 == 0 && noteIndex < crescendo.length) {
                    player.playNote(player.getLocation(), Instrument.PIANO, new Note(1, crescendo[noteIndex], false));
                    noteIndex++;
                }
                
                // Tornado of notes
                double angle = (ticks * 20) % 360;
                double radius = 1.0;
                double height = (ticks / 60.0) * 3; // Rise 3 blocks over 3 seconds
                
                for (int i = 0; i < 3; i++) {
                    double currentAngle = Math.toRadians(angle + (i * 120));
                    double x = Math.cos(currentAngle) * radius;
                    double z = Math.sin(currentAngle) * radius;
                    
                    Location particleLoc = player.getLocation().add(x, height, z);
                    player.getWorld().spawnParticle(Particle.NOTE, particleLoc, 1, 0, 0, 0, 1);
                    player.getWorld().spawnParticle(Particle.END_ROD, particleLoc, 1, 0, 0, 0, 0);
                }
                
                // Swirl particles at base
                player.getWorld().spawnParticle(Particle.PORTAL, player.getLocation(), 5, 0.5, 0.1, 0.5, 0);
                
                ticks++;
            }
        }.runTaskTimer(plugin, 0, 1);
        
        // Set cooldown
        plugin.getAbilityManager().setCooldown(player, getId(), getCooldown());
    }
}
