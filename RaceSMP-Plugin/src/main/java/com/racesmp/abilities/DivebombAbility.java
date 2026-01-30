package com.racesmp.abilities;

import com.racesmp.RaceSMPPlugin;
import org.bukkit.*;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.util.Vector;

import java.util.Arrays;

public class DivebombAbility extends Ability {
    
    private RaceSMPPlugin plugin;
    
    public DivebombAbility(RaceSMPPlugin plugin) {
        super("divebomb", "Divebomb", 10);
        this.plugin = plugin;
    }
    
    @Override
    public ItemStack getAbilityItem() {
        ItemStack item = new ItemStack(Material.ANVIL);
        ItemMeta meta = item.getItemMeta();
        meta.setDisplayName(ChatColor.DARK_GRAY + "Divebomb");
        meta.setLore(Arrays.asList(
            ChatColor.GRAY + "Right-click to dive",
            ChatColor.GRAY + "Triple gravity for 2 seconds",
            ChatColor.RED + "⚠ Dangerous while flying!",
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
        
        player.sendMessage(ChatColor.DARK_GRAY + "⚡ DIVEBOMB!");
        player.playSound(player.getLocation(), Sound.ENTITY_BREEZE_WIND_BURST, 1.0f, 0.5f);
        player.playSound(player.getLocation(), Sound.ENTITY_PHANTOM_SWOOP, 1.0f, 1.0f);
        
        // Apply triple gravity for 2 seconds
        new BukkitRunnable() {
            int ticks = 0;
            final int maxTicks = 40; // 2 seconds = 40 ticks
            
            @Override
            public void run() {
                if (!player.isOnline() || ticks >= maxTicks) {
                    cancel();
                    if (player.isOnline()) {
                        player.sendMessage(ChatColor.GRAY + "Divebomb ended.");
                    }
                    return;
                }
                
                // Apply strong downward force (triple gravity)
                Vector velocity = player.getVelocity();
                velocity.add(new Vector(0, -0.3, 0)); // Extra downward acceleration
                player.setVelocity(velocity);
                
                // Visual effects
                if (ticks % 2 == 0) {
                    player.getWorld().spawnParticle(Particle.CLOUD, player.getLocation(), 3, 0.2, 0.2, 0.2, 0.1);
                    player.getWorld().spawnParticle(Particle.SONIC_BOOM, player.getLocation(), 1);
                }
                
                // Sound effect every half second
                if (ticks % 10 == 0) {
                    player.playSound(player.getLocation(), Sound.ENTITY_BREEZE_SHOOT, 0.3f, 2.0f);
                }
                
                ticks++;
            }
        }.runTaskTimer(plugin, 0, 1);
        
        // Set cooldown
        plugin.getAbilityManager().setCooldown(player, getId(), getCooldown());
    }
}
