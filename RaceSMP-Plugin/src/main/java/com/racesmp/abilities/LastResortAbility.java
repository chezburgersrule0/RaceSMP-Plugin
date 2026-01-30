package com.racesmp.abilities;

import com.racesmp.RaceSMPPlugin;
import com.racesmp.models.PlayerData;
import org.bukkit.*;
import org.bukkit.entity.Entity;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import org.bukkit.scheduler.BukkitRunnable;

import java.util.Arrays;

public class LastResortAbility extends Ability {
    
    private RaceSMPPlugin plugin;
    
    public LastResortAbility(RaceSMPPlugin plugin) {
        super("last_resort", "Last Resort", 300); // 5 minutes
        this.plugin = plugin;
    }
    
    @Override
    public ItemStack getAbilityItem() {
        ItemStack item = new ItemStack(Material.LIGHTNING_ROD);
        ItemMeta meta = item.getItemMeta();
        meta.setDisplayName(ChatColor.YELLOW + "Last Resort");
        meta.setLore(Arrays.asList(
            ChatColor.GRAY + "Right-click to activate",
            ChatColor.GRAY + "Lasts 5 seconds",
            ChatColor.RED + "If health drops below 3 hearts:",
            ChatColor.GREEN + "  - Regeneration 3 (3s)",
            ChatColor.GOLD + "  - Lightning strike",
            ChatColor.YELLOW + "  - Absorption 2 (5s)",
            ChatColor.DARK_GRAY + "  - Nausea (3s)",
            ChatColor.YELLOW + "Cooldown: 5 minutes"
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
        data.setLastResortActive(true);
        
        player.sendMessage(ChatColor.YELLOW + "⚡ LAST RESORT ACTIVATED!");
        player.playSound(player.getLocation(), Sound.BLOCK_BEACON_ACTIVATE, 1.0f, 0.5f);
        player.getWorld().spawnParticle(Particle.ELECTRIC_SPARK, player.getLocation(), 50, 1, 1, 1);
        
        // Monitor health for 5 seconds
        new BukkitRunnable() {
            int ticks = 0;
            final int duration = 100; // 5 seconds
            boolean triggered = false;
            
            @Override
            public void run() {
                if (!player.isOnline() || ticks >= duration) {
                    data.setLastResortActive(false);
                    if (player.isOnline() && !triggered) {
                        player.sendMessage(ChatColor.GRAY + "Last Resort expired (not triggered).");
                    }
                    cancel();
                    return;
                }
                
                // Check if health below 3 hearts (6 HP)
                if (!triggered && player.getHealth() <= 6.0) {
                    triggered = true;
                    triggerLastResort(player);
                }
                
                // Ambient effects while active
                if (ticks % 10 == 0) {
                    player.getWorld().spawnParticle(Particle.ELECTRIC_SPARK, 
                        player.getLocation().add(0, 1, 0), 3, 0.3, 0.5, 0.3);
                }
                
                ticks++;
            }
        }.runTaskTimer(plugin, 0, 1);
        
        // Set cooldown
        plugin.getAbilityManager().setCooldown(player, getId(), getCooldown());
    }
    
    private void triggerLastResort(Player player) {
        player.sendMessage(ChatColor.RED + "⚡⚡⚡ LAST RESORT TRIGGERED! ⚡⚡⚡");
        
        // Apply effects
        player.addPotionEffect(new PotionEffect(PotionEffectType.REGENERATION, 60, 2)); // 3 seconds, level 3
        player.addPotionEffect(new PotionEffect(PotionEffectType.ABSORPTION, 100, 1)); // 5 seconds, level 2
        player.addPotionEffect(new PotionEffect(PotionEffectType.NAUSEA, 60, 0)); // 3 seconds
        
        // Lightning strike (damages both player and nearby entities)
        Location strikeLoc = player.getLocation();
        strikeLoc.getWorld().strikeLightning(strikeLoc);
        
        // Sound and visual effects
        player.playSound(player.getLocation(), Sound.ENTITY_LIGHTNING_BOLT_THUNDER, 2.0f, 1.0f);
        player.getWorld().spawnParticle(Particle.ELECTRIC_SPARK, player.getLocation(), 100, 1, 2, 1);
        player.getWorld().spawnParticle(Particle.FLASH, player.getLocation(), 5);
        
        // Damage nearby entities from lightning
        for (Entity entity : player.getNearbyEntities(3, 3, 3)) {
            if (entity instanceof LivingEntity) {
                ((LivingEntity) entity).damage(5.0);
            }
        }
    }
}
