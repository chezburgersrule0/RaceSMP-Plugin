package com.racesmp.abilities;

import com.racesmp.RaceSMPPlugin;
import com.racesmp.models.PlayerData;
import org.bukkit.*;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import org.bukkit.scheduler.BukkitRunnable;

import java.util.Arrays;

public class ShadestepSpellAbility extends Ability {
    
    private RaceSMPPlugin plugin;
    
    public ShadestepSpellAbility(RaceSMPPlugin plugin) {
        super("shadestep_spell", "Shadestep", 15);
        this.plugin = plugin;
    }
    
    @Override
    public ItemStack getAbilityItem() {
        ItemStack item = new ItemStack(Material.ENDER_PEARL);
        ItemMeta meta = item.getItemMeta();
        meta.setDisplayName(ChatColor.BLACK + "Shadestep");
        meta.setLore(Arrays.asList(
            ChatColor.GRAY + "Right-click to enter shadows",
            ChatColor.GRAY + "Invisibility + Speed II (10s)",
            ChatColor.GRAY + "Breaks on attack or damage",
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
        
        PlayerData data = plugin.getDataManager().getPlayerData(player.getUniqueId());
        
        // Cost HP
        player.damage(2.0);
        
        // Apply effects
        player.addPotionEffect(new PotionEffect(PotionEffectType.INVISIBILITY, 200, 0)); // 10s
        player.addPotionEffect(new PotionEffect(PotionEffectType.SPEED, 200, 1)); // 10s, level 2
        data.setShadestepActive(true);
        
        // Black particles on disappearance
        player.getWorld().spawnParticle(Particle.SMOKE, player.getLocation(), 30, 0.3, 1, 0.3, 0.1);
        player.getWorld().spawnParticle(Particle.SQUID_INK, player.getLocation(), 20, 0.5, 0.5, 0.5);
        player.playSound(player.getLocation(), Sound.ENTITY_ENDERMAN_TELEPORT, 1.0f, 0.5f);
        
        player.sendActionBar(ChatColor.BLACK + "Entered the shadows...");
        
        // Auto-deactivate after 10 seconds
        new BukkitRunnable() {
            @Override
            public void run() {
                if (data.isShadestepActive()) {
                    data.setShadestepActive(false);
                    player.sendActionBar(ChatColor.GRAY + "Shadestep ended.");
                }
            }
        }.runTaskLater(plugin, 200);
        
        // Set cooldown
        plugin.getAbilityManager().setCooldown(player, getId(), getCooldown());
    }
}
