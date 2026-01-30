package com.racesmp.abilities;

import com.racesmp.RaceSMPPlugin;
import org.bukkit.*;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;

import java.util.Arrays;

public class WillfulAscentAbility extends Ability {
    
    private RaceSMPPlugin plugin;
    
    public WillfulAscentAbility(RaceSMPPlugin plugin) {
        super("willful_ascent", "Willful Ascent", 15);
        this.plugin = plugin;
    }
    
    @Override
    public ItemStack getAbilityItem() {
        ItemStack item = new ItemStack(Material.BREEZE_ROD);
        ItemMeta meta = item.getItemMeta();
        meta.setDisplayName(ChatColor.WHITE + "Willful Ascent");
        meta.setLore(Arrays.asList(
            ChatColor.GRAY + "Right-click to ascend",
            ChatColor.GRAY + "Levitation 50 for 1 second",
            ChatColor.AQUA + "Shoots you upward rapidly!",
            ChatColor.YELLOW + "Cooldown: 15 seconds"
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
        
        // Apply levitation 50 for 1 second
        player.addPotionEffect(new PotionEffect(PotionEffectType.LEVITATION, 20, 49, false, false));
        
        // Visual and sound effects
        player.getWorld().spawnParticle(Particle.CLOUD, player.getLocation(), 30, 0.5, 0.5, 0.5, 0.2);
        player.getWorld().spawnParticle(Particle.WHITE_SMOKE, player.getLocation(), 20, 0.3, 0.3, 0.3, 0.1);
        player.getWorld().spawnParticle(Particle.GUST_EMITTER_LARGE, player.getLocation(), 3);
        
        player.playSound(player.getLocation(), Sound.ENTITY_BREEZE_JUMP, 1.0f, 1.5f);
        player.playSound(player.getLocation(), Sound.ENTITY_WIND_CHARGE_WIND_BURST, 1.0f, 1.2f);
        
        player.sendMessage(ChatColor.WHITE + "⬆ WILLFUL ASCENT!");
        
        // Set cooldown
        plugin.getAbilityManager().setCooldown(player, getId(), getCooldown());
    }
}
