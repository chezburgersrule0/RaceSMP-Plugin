package com.racesmp.listeners;

import com.racesmp.RaceSMPPlugin;
import com.racesmp.models.PlayerData;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageByEntityEvent;

public class DamageListener implements Listener {
    
    private RaceSMPPlugin plugin;
    
    public DamageListener(RaceSMPPlugin plugin) {
        this.plugin = plugin;
    }
    
    @EventHandler
    public void onEntityDamage(EntityDamageByEntityEvent event) {
        // Check if damager is a Hourfract player (0.7x damage)
        if (event.getDamager() instanceof Player) {
            Player damager = (Player) event.getDamager();
            PlayerData damagerData = plugin.getDataManager().getPlayerData(damager.getUniqueId());
            
            if ("Hourfract".equals(damagerData.getRaceName())) {
                // Apply 0.7x damage multiplier
                double originalDamage = event.getDamage();
                event.setDamage(originalDamage * 0.7);
            }
            
            // Blood Witch lifesteal
            if ("Blood Witch".equals(damagerData.getRaceName())) {
                double damage = event.getFinalDamage();
                double heal = damage * 0.15; // 15% lifesteal
                double newHealth = Math.min(damager.getHealth() + heal, 
                    damager.getAttribute(org.bukkit.attribute.Attribute.GENERIC_MAX_HEALTH).getValue());
                damager.setHealth(newHealth);
            }
            
            // Blood Witch Soul Siphon damage bonus
            if ("Blood Witch".equals(damagerData.getRaceName()) && damagerData.hasSkill("soul_siphon")) {
                int soulCount = damagerData.getSoulCount();
                if (soulCount > 0 && soulCount < 25) {
                    // Apply damage bonus (+1% per soul)
                    double bonus = event.getDamage() * (soulCount * 0.01);
                    event.setDamage(event.getDamage() + bonus);
                } else if (soulCount == 25) {
                    // 25th kill - special hit
                    if (event.getEntity() instanceof org.bukkit.entity.LivingEntity) {
                        org.bukkit.entity.LivingEntity victim = (org.bukkit.entity.LivingEntity) event.getEntity();
                        
                        // Deal 20 damage (no bonus)
                        event.setDamage(20.0);
                        
                        // Heal 25% of victim's max health (max 6 hearts)
                        double maxHealth = victim.getAttribute(org.bukkit.attribute.Attribute.GENERIC_MAX_HEALTH).getValue();
                        double healAmount = Math.min(maxHealth * 0.25, 12.0); // Max 6 hearts
                        double newHealth = Math.min(damager.getHealth() + healAmount,
                            damager.getAttribute(org.bukkit.attribute.Attribute.GENERIC_MAX_HEALTH).getValue());
                        damager.setHealth(newHealth);
                        
                        // Reset soul count
                        damagerData.resetSoulCount();
                        
                        // Epic effects
                        victim.getWorld().playSound(victim.getLocation(), org.bukkit.Sound.ENTITY_ALLAY_DEATH, 1.0f, 1.0f);
                        victim.getWorld().spawnParticle(org.bukkit.Particle.SOUL, victim.getLocation(), 30, 0.5, 1, 0.5, 0.1);
                        
                        // Particle trail from victim to player
                        new org.bukkit.scheduler.BukkitRunnable() {
                            @Override
                            public void run() {
                                for (double t = 0; t <= 1; t += 0.05) {
                                    org.bukkit.Location loc = victim.getLocation().clone().add(
                                        (damager.getLocation().getX() - victim.getLocation().getX()) * t,
                                        (damager.getLocation().getY() - victim.getLocation().getY()) * t + 1,
                                        (damager.getLocation().getZ() - victim.getLocation().getZ()) * t
                                    );
                                    victim.getWorld().spawnParticle(org.bukkit.Particle.SOUL_FIRE_FLAME, loc, 1);
                                }
                            }
                        }.runTaskLater(plugin, 5);
                        
                        damager.sendActionBar(org.bukkit.ChatColor.DARK_PURPLE + "Soul ripped! +" + (int)(healAmount/2) + "❤");
                    }
                }
            }
            
            // Shadestep breaks on attack
            if ("Blood Witch".equals(damagerData.getRaceName()) && damagerData.isShadestepActive()) {
                damagerData.setShadestepActive(false);
                damager.removePotionEffect(org.bukkit.potion.PotionEffectType.INVISIBILITY);
                damager.removePotionEffect(org.bukkit.potion.PotionEffectType.SPEED);
                
                // Reappear particles
                damager.getWorld().spawnParticle(org.bukkit.Particle.SMOKE, damager.getLocation(), 20, 0.3, 1, 0.3, 0.1);
                damager.sendActionBar(org.bukkit.ChatColor.GRAY + "Stepped out of shadows!");
            }
        }
        
        // Check if victim is Blood Witch taking damage
        if (event.getEntity() instanceof Player) {
            Player victim = (Player) event.getEntity();
            PlayerData victimData = plugin.getDataManager().getPlayerData(victim.getUniqueId());
            
            // Shadestep breaks on taking damage
            if ("Blood Witch".equals(victimData.getRaceName()) && victimData.isShadestepActive()) {
                victimData.setShadestepActive(false);
                victim.removePotionEffect(org.bukkit.potion.PotionEffectType.INVISIBILITY);
                victim.removePotionEffect(org.bukkit.potion.PotionEffectType.SPEED);
                
                victim.getWorld().spawnParticle(org.bukkit.Particle.SMOKE, victim.getLocation(), 20, 0.3, 1, 0.3, 0.1);
                victim.sendActionBar(org.bukkit.ChatColor.GRAY + "Forced out of shadows!");
            }
            
            // Fallen Angel's Fury trigger
            if ("Blood Witch".equals(victimData.getRaceName()) && victimData.hasSkill("blood_rush_fury")) {
                double healthAfter = victim.getHealth() - event.getFinalDamage();
                
                // Check if would die from this hit and HP was above 5
                if (healthAfter <= 0 && victim.getHealth() > 5.0) {
                    long currentTime = System.currentTimeMillis();
                    long cooldown = victimData.getFallenAngelCooldown();
                    
                    // Check 15 minute cooldown
                    if (currentTime - cooldown >= 900000) {
                        // Trigger Fallen Angel's Fury
                        event.setCancelled(true); // Prevent death
                        triggerFallenAngelsFury(victim, victimData);
                    }
                }
            }
        }
    }
    
    private void triggerFallenAngelsFury(Player player, PlayerData data) {
        data.setFallenAngelCooldown(System.currentTimeMillis());
        
        // Set HP to 5
        player.setHealth(5.0);
        
        // 1 second windup - freeze and invulnerable
        player.setInvulnerable(true);
        player.setWalkSpeed(0);
        
        player.sendActionBar(org.bukkit.ChatColor.DARK_RED + "FALLEN ANGEL'S FURY!");
        
        new org.bukkit.scheduler.BukkitRunnable() {
            int ticks = 0;
            
            @Override
            public void run() {
                if (ticks >= 20) { // 1 second windup complete
                    // Shriek sound
                    player.playSound(player.getLocation(), org.bukkit.Sound.ENTITY_GHAST_HURT, 2.0f, 0.5f);
                    
                    // Explosion
                    org.bukkit.Location center = player.getLocation();
                    for (org.bukkit.entity.Entity entity : center.getWorld().getNearbyEntities(center, 10, 10, 10)) {
                        if (entity instanceof org.bukkit.entity.LivingEntity && entity != player) {
                            ((org.bukkit.entity.LivingEntity) entity).damage(12.0); // Explosion damage
                            entity.setFireTicks(100); // 5 seconds of fire
                        }
                    }
                    
                    // Explosion effects
                    center.getWorld().spawnParticle(org.bukkit.Particle.EXPLOSION, center, 50, 5, 5, 5);
                    center.getWorld().spawnParticle(org.bukkit.Particle.FLAME, center, 100, 5, 5, 5, 0.2);
                    center.getWorld().playSound(center, org.bukkit.Sound.ENTITY_GENERIC_EXPLODE, 2.0f, 0.8f);
                    
                    // Apply resistance
                    player.addPotionEffect(new org.bukkit.potion.PotionEffect(
                        org.bukkit.potion.PotionEffectType.RESISTANCE, 200, 0));
                    
                    // Restore movement and vulnerability after 1 more second
                    new org.bukkit.scheduler.BukkitRunnable() {
                        @Override
                        public void run() {
                            player.setInvulnerable(false);
                            player.setWalkSpeed(0.2f);
                        }
                    }.runTaskLater(plugin, 20);
                    
                    cancel();
                    return;
                }
                
                // Windup particles - red particles moving toward player
                for (int i = 0; i < 5; i++) {
                    double angle = Math.random() * Math.PI * 2;
                    double distance = 5 + Math.random() * 5;
                    double x = player.getLocation().getX() + Math.cos(angle) * distance;
                    double z = player.getLocation().getZ() + Math.sin(angle) * distance;
                    double y = player.getLocation().getY() + Math.random() * 3;
                    
                    org.bukkit.Location particleLoc = new org.bukkit.Location(player.getWorld(), x, y, z);
                    org.bukkit.util.Vector direction = player.getLocation().toVector().subtract(particleLoc.toVector()).normalize().multiply(0.3);
                    
                    player.getWorld().spawnParticle(org.bukkit.Particle.REDSTONE, particleLoc, 1, 0, 0, 0, 0,
                        new org.bukkit.Particle.DustOptions(org.bukkit.Color.MAROON, 1.5f));
                }
                
                ticks++;
            }
        }.runTaskTimer(plugin, 0, 1);
    }
}
