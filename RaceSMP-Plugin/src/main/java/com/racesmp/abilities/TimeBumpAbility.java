package com.racesmp.abilities;

import com.racesmp.RaceSMPPlugin;
import com.racesmp.models.PlayerData;
import org.bukkit.*;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

import java.util.Arrays;

public class TimeBumpAbility extends Ability {
    
    private RaceSMPPlugin plugin;
    
    public TimeBumpAbility(RaceSMPPlugin plugin) {
        super("time_bump", "Time Bump", 10);
        this.plugin = plugin;
    }
    
    @Override
    public ItemStack getAbilityItem() {
        ItemStack item = new ItemStack(Material.CLOCK);
        ItemMeta meta = item.getItemMeta();
        meta.setDisplayName(ChatColor.WHITE + "Time Bump");
        meta.setLore(Arrays.asList(
            ChatColor.GRAY + "Right-click to rewind",
            ChatColor.GRAY + "Teleport to where you were",
            ChatColor.GRAY + "5 seconds ago",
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
        
        PlayerData data = plugin.getDataManager().getPlayerData(player.getUniqueId());
        Location pastLocation = data.getLocationFromFiveSecondsAgo();
        
        if (pastLocation == null) {
            player.sendMessage(ChatColor.RED + "Not enough location history!");
            return;
        }
        
        // Teleport to past location
        Location currentLoc = player.getLocation();
        player.teleport(pastLocation);
        
        // Visual and sound effects
        player.getWorld().spawnParticle(Particle.REVERSE_PORTAL, currentLoc, 50, 0.5, 1, 0.5);
        player.getWorld().spawnParticle(Particle.END_ROD, pastLocation, 50, 0.5, 1, 0.5);
        player.playSound(currentLoc, Sound.ENTITY_ENDERMAN_TELEPORT, 1.0f, 0.5f);
        player.playSound(pastLocation, Sound.BLOCK_PORTAL_TRAVEL, 0.5f, 2.0f);
        
        player.sendMessage(ChatColor.WHITE + "⏰ TIME BUMP! Returned to 5 seconds ago.");
        
        // Set cooldown
        plugin.getAbilityManager().setCooldown(player, getId(), getCooldown());
    }
}
