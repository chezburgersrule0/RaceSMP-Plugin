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

public class OverclockAbility extends Ability {
    
    private RaceSMPPlugin plugin;
    
    public OverclockAbility(RaceSMPPlugin plugin) {
        super("overclock", "Overclock", 45);
        this.plugin = plugin;
    }
    
    @Override
    public ItemStack getAbilityItem() {
        ItemStack item = new ItemStack(Material.REPEATER);
        ItemMeta meta = item.getItemMeta();
        meta.setDisplayName(ChatColor.RED + "Overclock");
        meta.setLore(Arrays.asList(
            ChatColor.GRAY + "Right-click to overclock",
            ChatColor.GRAY + "Speed I, Haste II,",
            ChatColor.GRAY + "Strength I, Jump Boost I",
            ChatColor.YELLOW + "Duration: 15 seconds",
            ChatColor.RED + "Glowing 5s after",
            ChatColor.YELLOW + "Cooldown: 45 seconds"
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
        
        // Apply stat boosts
        player.addPotionEffect(new PotionEffect(PotionEffectType.SPEED, 300, 0)); // 15 seconds, level 1
        player.addPotionEffect(new PotionEffect(PotionEffectType.HASTE, 300, 1)); // 15 seconds, level 2
        player.addPotionEffect(new PotionEffect(PotionEffectType.STRENGTH, 300, 0)); // 15 seconds, level 1
        player.addPotionEffect(new PotionEffect(PotionEffectType.JUMP_BOOST, 300, 0)); // 15 seconds, level 1
        
        // Visual and sound effects
        player.getWorld().spawnParticle(Particle.ELECTRIC_SPARK, player.getLocation(), 50, 0.5, 1, 0.5);
        player.getWorld().spawnParticle(Particle.ENCHANT, player.getLocation(), 30, 0.5, 1, 0.5);
        player.playSound(player.getLocation(), Sound.BLOCK_BEACON_ACTIVATE, 1.0f, 1.5f);
        player.playSound(player.getLocation(), Sound.BLOCK_ENCHANTMENT_TABLE_USE, 1.0f, 1.0f);
        
        player.sendMessage(ChatColor.RED + "⚡ OVERCLOCKED!");
        
        // Apply glowing after 15 seconds
        new BukkitRunnable() {
            @Override
            public void run() {
                if (player.isOnline()) {
                    player.addPotionEffect(new PotionEffect(PotionEffectType.GLOWING, 100, 0)); // 5 seconds
                    player.sendMessage(ChatColor.YELLOW + "Overclock ended - Glowing!");
                    player.playSound(player.getLocation(), Sound.BLOCK_BEACON_DEACTIVATE, 0.5f, 1.0f);
                }
            }
        }.runTaskLater(plugin, 300); // 15 seconds = 300 ticks
        
        // Set cooldown
        plugin.getAbilityManager().setCooldown(player, getId(), getCooldown());
    }
}
