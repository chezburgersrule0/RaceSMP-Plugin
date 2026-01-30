package com.racesmp.abilities;

import com.racesmp.RaceSMPPlugin;
import org.bukkit.*;
import org.bukkit.attribute.Attribute;
import org.bukkit.attribute.AttributeModifier;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.scheduler.BukkitRunnable;

import java.util.Arrays;
import java.util.UUID;

public class BloodRushSpellAbility extends Ability {
    
    private RaceSMPPlugin plugin;
    private static final UUID BLOOD_RUSH_UUID = UUID.fromString("12345678-1234-1234-1234-123456789abc");
    
    public BloodRushSpellAbility(RaceSMPPlugin plugin) {
        super("blood_rush_spell", "Blood Rush", 15);
        this.plugin = plugin;
    }
    
    @Override
    public ItemStack getAbilityItem() {
        ItemStack item = new ItemStack(Material.WEEPING_VINES);
        ItemMeta meta = item.getItemMeta();
        meta.setDisplayName(ChatColor.DARK_RED + "Blood Rush");
        meta.setLore(Arrays.asList(
            ChatColor.GRAY + "Right-click for fury mode",
            ChatColor.GRAY + "+50% attack speed (15s)",
            ChatColor.RED + "Cost: 10❤",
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
        
        if (player.getHealth() <= 10.0) {
            player.sendActionBar(ChatColor.RED + "Not enough HP! (Need 10❤)");
            return;
        }
        
        // Cost HP
        player.damage(10.0); // 5 hearts
        
        // Scream sound
        player.playSound(player.getLocation(), Sound.ENTITY_GHAST_HURT, 1.0f, 1.5f);
        
        // Apply attack speed boost
        AttributeModifier modifier = new AttributeModifier(
            BLOOD_RUSH_UUID,
            "blood_rush_attack_speed",
            0.5, // +50%
            AttributeModifier.Operation.MULTIPLY_SCALAR_1
        );
        
        player.getAttribute(Attribute.GENERIC_ATTACK_SPEED).addModifier(modifier);
        
        player.sendActionBar(ChatColor.DARK_RED + "BLOOD RUSH!");
        
        // Red particles for 15 seconds
        new BukkitRunnable() {
            int ticks = 0;
            
            @Override
            public void run() {
                if (!player.isOnline() || ticks >= 300) { // 15 seconds
                    // Remove attack speed boost
                    if (player.isOnline()) {
                        player.getAttribute(Attribute.GENERIC_ATTACK_SPEED).removeModifier(modifier);
                        player.sendActionBar(ChatColor.GRAY + "Blood Rush ended.");
                    }
                    cancel();
                    return;
                }
                
                // Red particles from player
                player.getWorld().spawnParticle(Particle.REDSTONE, player.getLocation().add(0, 1, 0), 5, 0.3, 0.5, 0.3,
                    new Particle.DustOptions(Color.RED, 1.0f));
                player.getWorld().spawnParticle(Particle.FLAME, player.getLocation().add(0, 1, 0), 2, 0.2, 0.3, 0.2, 0);
                
                ticks++;
            }
        }.runTaskTimer(plugin, 0, 1);
        
        // Set cooldown
        plugin.getAbilityManager().setCooldown(player, getId(), getCooldown());
    }
}
