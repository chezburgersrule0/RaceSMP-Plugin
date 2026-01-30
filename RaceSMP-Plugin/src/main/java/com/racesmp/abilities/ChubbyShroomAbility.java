package com.racesmp.abilities;

import com.racesmp.RaceSMPPlugin;
import com.racesmp.models.PlayerData;
import org.bukkit.*;
import org.bukkit.attribute.Attribute;
import org.bukkit.entity.Entity;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import org.bukkit.scheduler.BukkitRunnable;

import java.util.Arrays;

public class ChubbyShroomAbility extends Ability {
    
    private RaceSMPPlugin plugin;
    
    public ChubbyShroomAbility(RaceSMPPlugin plugin) {
        super("chubby_shroom", "Chubby Shroom", 0);
        this.plugin = plugin;
    }
    
    @Override
    public ItemStack getAbilityItem() {
        ItemStack item = new ItemStack(Material.CRIMSON_FUNGUS);
        ItemMeta meta = item.getItemMeta();
        meta.setDisplayName(ChatColor.RED + "Chubby Shroom");
        meta.setLore(Arrays.asList(
            ChatColor.GRAY + "Right-click to grow bigger",
            ChatColor.GRAY + "1 point = +0.1 scale (stackable)",
            ChatColor.GRAY + "Lasts 1 minute per stack",
            ChatColor.GRAY + "Fart explosion on end!",
            ChatColor.YELLOW + "Cost: 1 mushroom point per stack"
        ));
        item.setItemMeta(meta);
        return item;
    }
    
    @Override
    public void execute(Player player) {
        PlayerData data = plugin.getDataManager().getPlayerData(player.getUniqueId());
        
        if (data.getMushroomPoints() < 1) {
            player.sendMessage(ChatColor.RED + "Not enough mushroom points! (Need 1)");
            return;
        }
        
        // Remove 1 mushroom point
        data.removeMushroomPoints(1);
        
        // Add 0.1 to scale
        double newScale = data.getChubbyScale() + 0.1;
        data.setChubbyScale(newScale);
        
        // Update player scale
        double baseScale = 0.7; // Mycari base scale
        try {
            player.getAttribute(Attribute.GENERIC_SCALE).setBaseValue(baseScale + newScale);
        } catch (Exception e) {
            // Scale attribute not available
        }
        
        // Apply slowness (1 level per 0.1 scale)
        int slownessLevel = (int) Math.round(newScale * 10) - 1;
        player.addPotionEffect(new PotionEffect(PotionEffectType.SLOWNESS, 1200, slownessLevel, false, false));
        
        // Set end time (1 minute per 0.1 scale = total stacks * 60 seconds)
        int totalStacks = (int) Math.round(newScale * 10);
        data.setChubbyEndTime(System.currentTimeMillis() + (totalStacks * 60000));
        
        // Visual effect
        player.getWorld().spawnParticle(Particle.HEART, player.getLocation().add(0, 1, 0), 5, 0.5, 0.5, 0.5);
        player.playSound(player.getLocation(), Sound.ENTITY_SLIME_SQUISH, 1.0f, 0.8f);
        
        player.sendMessage(ChatColor.RED + "You feel chubbier! Scale: " + String.format("%.1f", baseScale + newScale));
        
        // Schedule fart explosion
        scheduleFartExplosion(player, data, totalStacks);
    }
    
    private void scheduleFartExplosion(Player player, PlayerData data, int stacks) {
        long delay = stacks * 60 * 20; // stacks * 60 seconds * 20 ticks
        
        new BukkitRunnable() {
            @Override
            public void run() {
                if (!player.isOnline()) return;
                
                // Check if still the end time (not refreshed)
                if (System.currentTimeMillis() < data.getChubbyEndTime() - 1000) {
                    return; // Was refreshed, this timer is cancelled
                }
                
                // FART EXPLOSION!
                double scale = data.getChubbyScale();
                double baseDamage = 2.0;
                double scaledDamage = baseDamage + (scale * 10); // 2 + (stacks * 2) damage
                
                // Damage nearby enemies
                for (Entity entity : player.getNearbyEntities(3 * scale, 3 * scale, 3 * scale)) {
                    if (entity instanceof LivingEntity && entity != player) {
                        ((LivingEntity) entity).damage(scaledDamage);
                    }
                }
                
                // Epic fart effects
                player.getWorld().spawnParticle(Particle.EXPLOSION, player.getLocation(), (int)(10 * scale), scale, scale, scale);
                player.getWorld().spawnParticle(Particle.SMOKE, player.getLocation(), (int)(30 * scale), scale, scale, scale);
                player.playSound(player.getLocation(), Sound.ENTITY_GENERIC_EXPLODE, 1.0f, 0.5f);
                player.playSound(player.getLocation(), Sound.ENTITY_RAVAGER_ROAR, 0.5f, 0.7f);
                
                // Reset scale
                data.setChubbyScale(0.0);
                data.setChubbyEndTime(0);
                try {
                    player.getAttribute(Attribute.GENERIC_SCALE).setBaseValue(0.7);
                } catch (Exception e) {
                    // Ignore
                }
                
                player.sendMessage(ChatColor.RED + "💨 FART! Dealt " + String.format("%.1f", scaledDamage) + " damage!");
            }
        }.runTaskLater(plugin, delay);
    }
}
