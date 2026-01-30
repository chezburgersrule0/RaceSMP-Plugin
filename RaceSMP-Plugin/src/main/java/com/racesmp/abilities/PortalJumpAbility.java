package com.racesmp.abilities;

import com.racesmp.RaceSMPPlugin;
import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.Particle;
import org.bukkit.Sound;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.util.Vector;

import java.util.Arrays;

public class PortalJumpAbility extends Ability {
    
    private RaceSMPPlugin plugin;
    
    public PortalJumpAbility(RaceSMPPlugin plugin) {
        super("portal_jump", "Portal Jump", 5);
        this.plugin = plugin;
    }
    
    @Override
    public ItemStack getAbilityItem() {
        ItemStack item = new ItemStack(Material.FEATHER);
        ItemMeta meta = item.getItemMeta();
        meta.setDisplayName(ChatColor.AQUA + "Portal Jump");
        meta.setLore(Arrays.asList(
            ChatColor.GRAY + "Right-click to perform",
            ChatColor.GRAY + "a medium leap",
            ChatColor.YELLOW + "Cooldown: 5 seconds"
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
        
        // Play sound and particles
        player.playSound(player.getLocation(), Sound.ENTITY_ENDER_DRAGON_FLAP, 0.5f, 1.5f);
        player.getWorld().spawnParticle(Particle.PORTAL, player.getLocation(), 30, 0.5, 0.5, 0.5);
        
        // Calculate leap direction
        Vector direction = player.getLocation().getDirection();
        Vector velocity = direction.multiply(1.5).setY(0.8); // Forward and upward
        
        player.setVelocity(velocity);
        player.sendMessage(ChatColor.AQUA + "Portal Jump!");
        
        // Set cooldown
        plugin.getAbilityManager().setCooldown(player, getId(), getCooldown());
    }
}
