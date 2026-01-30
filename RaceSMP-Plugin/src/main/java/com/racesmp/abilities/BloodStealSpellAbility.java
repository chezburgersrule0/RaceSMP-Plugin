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

public class BloodStealSpellAbility extends Ability {
    
    private RaceSMPPlugin plugin;
    
    public BloodStealSpellAbility(RaceSMPPlugin plugin) {
        super("blood_steal_spell", "Blood Steal", 15);
        this.plugin = plugin;
    }
    
    @Override
    public ItemStack getAbilityItem() {
        ItemStack item = new ItemStack(Material.SPIDER_EYE);
        ItemMeta meta = item.getItemMeta();
        meta.setDisplayName(ChatColor.RED + "Blood Steal");
        meta.setLore(Arrays.asList(
            ChatColor.GRAY + "Right-click to steal life",
            ChatColor.GRAY + "Deal 5 damage",
            ChatColor.GREEN + "Kill = heal 5❤",
            ChatColor.RED + "Miss kill = lose 5❤",
            ChatColor.GRAY + "Range: 4 blocks",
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
        
        // Raycast to find target
        RayTraceResult result = player.getWorld().rayTraceEntities(
            player.getEyeLocation(),
            player.getLocation().getDirection(),
            4.0,
            entity -> entity instanceof LivingEntity && entity != player
        );
        
        if (result == null || result.getHitEntity() == null) {
            player.sendActionBar(ChatColor.RED + "No target in range!");
            return;
        }
        
        LivingEntity target = (LivingEntity) result.getHitEntity();
        double targetHealthBefore = target.getHealth();
        
        // Draw pentagram
        drawPentagram(target.getLocation(), target.getWorld());
        
        // Deal damage
        target.damage(10.0); // 5 hearts
        
        // Check if target died
        new BukkitRunnable() {
            @Override
            public void run() {
                if (target.isDead() || target.getHealth() <= 0) {
                    // Kill successful - heal player
                    double newHealth = Math.min(player.getHealth() + 10.0, player.getAttribute(org.bukkit.attribute.Attribute.GENERIC_MAX_HEALTH).getValue());
                    player.setHealth(newHealth);
                    
                    // Red particles from enemy to player
                    createParticleTrail(target.getLocation(), player.getLocation(), player.getWorld());
                    player.playSound(player.getLocation(), Sound.ENTITY_PLAYER_BURP, 1.0f, 1.0f);
                    player.sendActionBar(ChatColor.GREEN + "Blood stolen! +5❤");
                } else {
                    // Failed to kill - lose HP
                    player.damage(10.0); // Lose 5 hearts
                    
                    // Blood particles from player
                    player.getWorld().spawnParticle(Particle.BLOCK, player.getLocation(), 30, 0.5, 1, 0.5, 
                        Material.REDSTONE_BLOCK.createBlockData());
                    player.playSound(player.getLocation(), Sound.ENTITY_PLAYER_HURT, 1.0f, 0.5f);
                    player.sendActionBar(ChatColor.RED + "Failed to kill! -5❤");
                }
            }
        }.runTaskLater(plugin, 1);
        
        // Sound effect on cast
        player.playSound(player.getLocation(), Sound.ENTITY_EVOKER_PREPARE_ATTACK, 1.0f, 0.8f);
        
        // Set cooldown
        plugin.getAbilityManager().setCooldown(player, getId(), getCooldown());
    }
    
    private void drawPentagram(Location center, World world) {
        new BukkitRunnable() {
            int ticks = 0;
            
            @Override
            public void run() {
                if (ticks >= 20) { // 1 second
                    cancel();
                    return;
                }
                
                // Draw pentagram
                double radius = 1.0;
                for (int i = 0; i < 5; i++) {
                    double angle1 = Math.toRadians(i * 144 - 90);
                    double angle2 = Math.toRadians((i + 2) * 144 - 90);
                    
                    double x1 = center.getX() + Math.cos(angle1) * radius;
                    double z1 = center.getZ() + Math.sin(angle1) * radius;
                    double x2 = center.getX() + Math.cos(angle2) * radius;
                    double z2 = center.getZ() + Math.sin(angle2) * radius;
                    
                    for (double t = 0; t <= 1; t += 0.1) {
                        double x = x1 + (x2 - x1) * t;
                        double z = z1 + (z2 - z1) * t;
                        world.spawnParticle(Particle.REDSTONE, x, center.getY() + 0.1, z, 1,
                            new Particle.DustOptions(Color.RED, 1.0f));
                    }
                }
                
                ticks += 5;
            }
        }.runTaskTimer(plugin, 0, 5);
    }
    
    private void createParticleTrail(Location from, Location to, World world) {
        for (double t = 0; t <= 1; t += 0.1) {
            Location particleLoc = from.clone().add(
                (to.getX() - from.getX()) * t,
                (to.getY() - from.getY()) * t + 1,
                (to.getZ() - from.getZ()) * t
            );
            world.spawnParticle(Particle.REDSTONE, particleLoc, 2,
                new Particle.DustOptions(Color.MAROON, 1.5f));
        }
    }
}
