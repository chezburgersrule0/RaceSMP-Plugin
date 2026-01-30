package com.racesmp.abilities;

import com.racesmp.RaceSMPPlugin;
import org.bukkit.*;
import org.bukkit.entity.Player;
import org.bukkit.entity.TNTPrimed;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.util.Vector;

import java.util.Arrays;

public class BombsAwayAbility extends Ability {
    
    private RaceSMPPlugin plugin;
    
    public BombsAwayAbility(RaceSMPPlugin plugin) {
        super("bombs_away", "Bombs Away!!", 10);
        this.plugin = plugin;
    }
    
    @Override
    public ItemStack getAbilityItem() {
        ItemStack item = new ItemStack(Material.TNT);
        ItemMeta meta = item.getItemMeta();
        meta.setDisplayName(ChatColor.RED + "Bombs Away!!");
        meta.setLore(Arrays.asList(
            ChatColor.GRAY + "Right-click to throw TNT",
            ChatColor.GRAY + "Strong arc trajectory",
            ChatColor.RED + "Explodes on impact",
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
        
        // Spawn TNT
        Location spawnLoc = player.getEyeLocation().add(player.getLocation().getDirection());
        TNTPrimed tnt = player.getWorld().spawn(spawnLoc, TNTPrimed.class);
        
        // Set fuse to very short (will explode on impact anyway)
        tnt.setFuseTicks(100); // 5 seconds max
        
        // Strong throw velocity
        Vector throwVelocity = player.getLocation().getDirection().multiply(1.5);
        throwVelocity.setY(throwVelocity.getY() + 0.3); // Arc trajectory
        tnt.setVelocity(throwVelocity);
        
        // Sound
        player.playSound(player.getLocation(), Sound.ENTITY_TNT_PRIMED, 1.0f, 1.0f);
        player.playSound(player.getLocation(), Sound.ENTITY_SNOWBALL_THROW, 1.0f, 0.5f);
        
        player.sendMessage(ChatColor.RED + "💣 BOMBS AWAY!!");
        
        // Track TNT and explode on ground impact
        new BukkitRunnable() {
            int ticks = 0;
            Location lastLoc = tnt.getLocation();
            
            @Override
            public void run() {
                if (!tnt.isValid() || tnt.isDead() || ticks++ > 100) {
                    cancel();
                    return;
                }
                
                Location currentLoc = tnt.getLocation();
                
                // Check if TNT hit ground or moved very little (impact)
                if (currentLoc.getY() < lastLoc.getY() && 
                    (tnt.isOnGround() || currentLoc.getBlock().getType().isSolid())) {
                    
                    // Explode immediately
                    tnt.setFuseTicks(0);
                    cancel();
                    return;
                }
                
                // Trail particles
                tnt.getWorld().spawnParticle(Particle.SMOKE, currentLoc, 2, 0.1, 0.1, 0.1, 0);
                tnt.getWorld().spawnParticle(Particle.FLAME, currentLoc, 1, 0, 0, 0, 0);
                
                lastLoc = currentLoc;
            }
        }.runTaskTimer(plugin, 0, 1);
        
        // Set cooldown
        plugin.getAbilityManager().setCooldown(player, getId(), getCooldown());
    }
}
