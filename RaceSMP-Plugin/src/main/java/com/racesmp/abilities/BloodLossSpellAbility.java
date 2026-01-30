package com.racesmp.abilities;

import com.racesmp.RaceSMPPlugin;
import org.bukkit.*;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.util.RayTraceResult;

import java.util.Arrays;

public class BloodLossSpellAbility extends Ability {
    
    private RaceSMPPlugin plugin;
    
    public BloodLossSpellAbility(RaceSMPPlugin plugin) {
        super("blood_loss_spell", "Blood Loss", 15);
        this.plugin = plugin;
    }
    
    @Override
    public ItemStack getAbilityItem() {
        ItemStack item = new ItemStack(Material.FERMENTED_SPIDER_EYE);
        ItemMeta meta = item.getItemMeta();
        meta.setDisplayName(ChatColor.DARK_RED + "Blood Loss");
        meta.setLore(Arrays.asList(
            ChatColor.GRAY + "Right-click to drain blood",
            ChatColor.GRAY + "Deal 4 damage",
            ChatColor.GRAY + "Range: 5 blocks",
            ChatColor.RED + "Cost: 2❤",
            ChatColor.YELLOW + "Cooldown: 15 seconds"
        ));
        item.setItemMeta(meta);
        return item;
    }
    
    @Override
    public void execute(Player player) {
        if (plugin.getAbilityManager().isOnCooldown(player, getId())) {
            long remaining = plugin.getAbilityManager().getRemainingCooldown(player, getId());
            player.sendActionBar(ChatColor.RED + "Cooldown: " + remaining + "s");
            return;
        }
        
        if (player.getHealth() <= 2.0) {
            player.sendActionBar(ChatColor.RED + "Not enough HP! (Need 2❤)");
            return;
        }
        
        // Raycast to find target
        RayTraceResult result = player.getWorld().rayTraceEntities(
            player.getEyeLocation(),
            player.getLocation().getDirection(),
            5.0,
            entity -> entity instanceof LivingEntity && entity != player
        );
        
        if (result == null || result.getHitEntity() == null) {
            player.sendActionBar(ChatColor.RED + "No target in range!");
            return;
        }
        
        LivingEntity target = (LivingEntity) result.getHitEntity();
        
        // Cost HP
        player.damage(2.0);
        
        // Deal damage
        target.damage(8.0); // 4 hearts
        
        // Red pentagram particles at enemy's feet
        Location feetLoc = target.getLocation();
        new BukkitRunnable() {
            int ticks = 0;
            
            @Override
            public void run() {
                if (ticks++ >= 20) { // 1 second
                    cancel();
                    return;
                }
                
                // Draw pentagram with particles
                for (int i = 0; i < 5; i++) {
                    double angle = (i * 72 + ticks * 18) * Math.PI / 180;
                    double x = Math.cos(angle) * 1.0;
                    double z = Math.sin(angle) * 1.0;
                    Location particleLoc = feetLoc.clone().add(x, 0.1, z);
                    feetLoc.getWorld().spawnParticle(Particle.REDSTONE, particleLoc, 1, 
                        new Particle.DustOptions(Color.RED, 1.0f));
                }
            }
        }.runTaskTimer(plugin, 0, 1);
        
        // Sound effect
        player.playSound(player.getLocation(), Sound.ENTITY_PLAYER_HURT, 1.0f, 0.5f);
        target.playSound(target.getLocation(), Sound.ENTITY_GENERIC_HURT, 1.0f, 0.8f);
        
        player.sendActionBar(ChatColor.DARK_RED + "Drained blood!");
        
        // Set cooldown
        plugin.getAbilityManager().setCooldown(player, getId(), getCooldown());
    }
}
