package com.racesmp.abilities;

import com.racesmp.RaceSMPPlugin;
import org.bukkit.*;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;

import java.util.Arrays;

public class FuturefoldBlinkAbility extends Ability {
    
    private RaceSMPPlugin plugin;
    
    public FuturefoldBlinkAbility(RaceSMPPlugin plugin) {
        super("futurefold_blink", "Futurefold Blink", 5);
        this.plugin = plugin;
    }
    
    @Override
    public ItemStack getAbilityItem() {
        ItemStack item = new ItemStack(Material.SUGAR);
        ItemMeta meta = item.getItemMeta();
        meta.setDisplayName(ChatColor.AQUA + "Futurefold Blink");
        meta.setLore(Arrays.asList(
            ChatColor.GRAY + "Right-click to blink",
            ChatColor.GRAY + "Speed 4 for 1 second",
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
        
        // Apply Speed 4 for 1 second
        player.addPotionEffect(new PotionEffect(PotionEffectType.SPEED, 20, 3)); // 1 second, level 4
        
        // Visual and sound effects
        player.getWorld().spawnParticle(Particle.END_ROD, player.getLocation(), 20, 0.3, 0.5, 0.3, 0.1);
        player.getWorld().spawnParticle(Particle.PORTAL, player.getLocation(), 30, 0.5, 0.5, 0.5, 1);
        player.playSound(player.getLocation(), Sound.ENTITY_ENDERMAN_TELEPORT, 0.5f, 2.0f);
        
        player.sendMessage(ChatColor.AQUA + "⚡ FUTUREFOLD BLINK!");
        
        // Set cooldown
        plugin.getAbilityManager().setCooldown(player, getId(), getCooldown());
    }
}
