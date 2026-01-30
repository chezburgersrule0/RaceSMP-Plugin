package com.racesmp.abilities;

import com.racesmp.RaceSMPPlugin;
import org.bukkit.*;
import org.bukkit.entity.Entity;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.util.Vector;

import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

public class DominatingAuraAbility extends Ability {
    
    private RaceSMPPlugin plugin;
    private Set<UUID> activeAuras;
    
    public DominatingAuraAbility(RaceSMPPlugin plugin) {
        super("dominating_aura", "Dominating Aura", 30);
        this.plugin = plugin;
        this.activeAuras = new HashSet<>();
    }
    
    @Override
    public ItemStack getAbilityItem() {
        ItemStack item = new ItemStack(Material.DRAGON_HEAD);
        ItemMeta meta = item.getItemMeta();
        meta.setDisplayName(ChatColor.DARK_RED + "Dominating Aura");
        meta.setLore(Arrays.asList(
            ChatColor.GRAY + "Right-click to dominate area",
            ChatColor.GRAY + "5 block radius gravity prison",
            ChatColor.GRAY + "Entities can't jump, arrows drop",
            ChatColor.GRAY + "Lasts 5 seconds",
            ChatColor.YELLOW + "Cooldown: 30 seconds"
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
        
        if (activeAuras.contains(player.getUniqueId())) {
            player.sendMessage(ChatColor.RED + "Aura already active!");
            return;
        }
        
        activeAuras.add(player.getUniqueId());
        
        player.sendMessage(ChatColor.DARK_RED + "⚡ DOMINATING AURA ACTIVATED!");
        player.playSound(player.getLocation(), Sound.ENTITY_WITHER_SPAWN, 0.5f, 1.5f);
        player.playSound(player.getLocation(), Sound.ENTITY_ENDER_DRAGON_GROWL, 1.0f, 0.8f);
        
        // Run aura effect for 5 seconds
        new BukkitRunnable() {
            int ticks = 0;
            final int maxTicks = 100; // 5 seconds = 100 ticks
            
            @Override
            public void run() {
                if (!player.isOnline() || ticks >= maxTicks) {
                    activeAuras.remove(player.getUniqueId());
                    if (player.isOnline()) {
                        player.sendMessage(ChatColor.GRAY + "Dominating Aura expired.");
                    }
                    cancel();
                    return;
                }
                
                Location center = player.getLocation();
                
                // Visual effects - dark particles in sphere
                if (ticks % 5 == 0) {
                    for (int i = 0; i < 20; i++) {
                        double angle = Math.random() * Math.PI * 2;
                        double y = (Math.random() - 0.5) * 10;
                        double radius = 5;
                        double x = Math.cos(angle) * radius;
                        double z = Math.sin(angle) * radius;
                        
                        Location particleLoc = center.clone().add(x, y, z);
                        center.getWorld().spawnParticle(Particle.SMOKE, particleLoc, 1, 0, 0, 0, 0);
                        center.getWorld().spawnParticle(Particle.DRAGON_BREATH, particleLoc, 1, 0, 0, 0, 0);
                    }
                }
                
                // Apply gravity effects to nearby entities
                for (Entity entity : center.getWorld().getNearbyEntities(center, 5, 5, 5)) {
                    if (entity.equals(player)) continue; // Don't affect caster
                    
                    // Force entities down
                    Vector velocity = entity.getVelocity();
                    velocity.setY(Math.min(velocity.getY(), -1.0)); // Force downward
                    entity.setVelocity(velocity);
                    
                    // Apply jump boost negative (prevents jumping)
                    if (entity instanceof LivingEntity) {
                        LivingEntity living = (LivingEntity) entity;
                        living.addPotionEffect(new PotionEffect(PotionEffectType.JUMP_BOOST, 10, -10, false, false));
                        living.addPotionEffect(new PotionEffect(PotionEffectType.SLOWNESS, 10, 2, false, false));
                    }
                }
                
                // Sound effect every second
                if (ticks % 20 == 0) {
                    center.getWorld().playSound(center, Sound.BLOCK_ANVIL_LAND, 0.3f, 0.5f);
                }
                
                ticks++;
            }
        }.runTaskTimer(plugin, 0, 1);
        
        // Set cooldown
        plugin.getAbilityManager().setCooldown(player, getId(), getCooldown());
    }
}
