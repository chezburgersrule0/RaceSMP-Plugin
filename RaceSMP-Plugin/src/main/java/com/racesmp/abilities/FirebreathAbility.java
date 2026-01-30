package com.racesmp.abilities;

import com.racesmp.RaceSMPPlugin;
import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.entity.Fireball;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

import java.util.Arrays;

public class FirebreathAbility extends Ability {
    
    private RaceSMPPlugin plugin;
    
    public FirebreathAbility(RaceSMPPlugin plugin) {
        super("firebreath", "Firebreath", 15);
        this.plugin = plugin;
    }
    
    @Override
    public ItemStack getAbilityItem() {
        ItemStack item = new ItemStack(Material.FIRE_CHARGE);
        ItemMeta meta = item.getItemMeta();
        meta.setDisplayName(ChatColor.RED + "Firebreath");
        meta.setLore(Arrays.asList(
            ChatColor.GRAY + "Right-click to breathe fire",
            ChatColor.GRAY + "Explosive fireball projectile",
            ChatColor.RED + "1-2 hearts damage",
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
        
        // Shoot fireball
        Fireball fireball = player.launchProjectile(Fireball.class);
        fireball.setYield(2.0f); // Explosion power (1-2 hearts damage)
        fireball.setIsIncendiary(true); // Sets fire
        fireball.setShooter(player);
        
        // Sound and visual
        player.playSound(player.getLocation(), Sound.ENTITY_BLAZE_SHOOT, 1.0f, 0.8f);
        player.playSound(player.getLocation(), Sound.ENTITY_ENDER_DRAGON_SHOOT, 0.5f, 1.2f);
        
        player.sendMessage(ChatColor.RED + "🔥 FIREBREATH!");
        
        // Set cooldown
        plugin.getAbilityManager().setCooldown(player, getId(), getCooldown());
    }
}
