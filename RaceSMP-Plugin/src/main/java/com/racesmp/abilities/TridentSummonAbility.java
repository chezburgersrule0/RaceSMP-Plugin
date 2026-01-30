package com.racesmp.abilities;

import com.racesmp.RaceSMPPlugin;
import org.bukkit.*;
import org.bukkit.entity.Player;
import org.bukkit.entity.Trident;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.util.Vector;

import java.util.Arrays;

public class TridentSummonAbility extends Ability {
    
    private RaceSMPPlugin plugin;
    
    public TridentSummonAbility(RaceSMPPlugin plugin) {
        super("trident_summon", "Trident Summon", 10);
        this.plugin = plugin;
    }
    
    @Override
    public ItemStack getAbilityItem() {
        ItemStack item = new ItemStack(Material.TRIDENT);
        ItemMeta meta = item.getItemMeta();
        meta.setDisplayName(ChatColor.AQUA + "Trident Summon");
        meta.setLore(Arrays.asList(
            ChatColor.GRAY + "Right-click to summon tridents",
            ChatColor.GRAY + "Shoot 3 tridents rapidly",
            ChatColor.GRAY + "Aimed at cursor",
            ChatColor.YELLOW + "Cooldown: 10 seconds"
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
        
        player.sendActionBar(ChatColor.AQUA + "Trident Summon!");
        player.playSound(player.getLocation(), Sound.ITEM_TRIDENT_THROW, 1.0f, 1.0f);
        
        // Shoot 3 tridents rapidly
        new BukkitRunnable() {
            int count = 0;
            
            @Override
            public void run() {
                if (count >= 3) {
                    cancel();
                    return;
                }
                
                // Spawn trident
                Location spawnLoc = player.getEyeLocation().add(player.getLocation().getDirection());
                Trident trident = player.getWorld().spawn(spawnLoc, Trident.class);
                
                // Set velocity toward cursor
                Vector direction = player.getLocation().getDirection();
                trident.setVelocity(direction.multiply(2.0));
                
                // Make trident not pickupable
                trident.setPickupStatus(org.bukkit.entity.AbstractArrow.PickupStatus.DISALLOWED);
                
                // Visual and sound effects
                player.getWorld().spawnParticle(Particle.BUBBLE, spawnLoc, 10, 0.2, 0.2, 0.2, 0.1);
                player.playSound(player.getLocation(), Sound.ITEM_TRIDENT_THROW, 0.8f, 1.2f + (count * 0.2f));
                
                count++;
            }
        }.runTaskTimer(plugin, 0, 3); // Shoot every 3 ticks (0.15 seconds apart)
        
        // Set cooldown
        plugin.getAbilityManager().setCooldown(player, getId(), getCooldown());
    }
}
