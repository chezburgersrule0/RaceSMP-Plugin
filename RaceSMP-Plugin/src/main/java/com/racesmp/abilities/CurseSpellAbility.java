package com.racesmp.abilities;

import com.racesmp.RaceSMPPlugin;
import org.bukkit.*;
import org.bukkit.entity.Entity;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import org.bukkit.util.RayTraceResult;

import java.util.Arrays;

public class CurseSpellAbility extends Ability {
    
    private RaceSMPPlugin plugin;
    
    public CurseSpellAbility(RaceSMPPlugin plugin) {
        super("curse_spell", "Curse", 15);
        this.plugin = plugin;
    }
    
    @Override
    public ItemStack getAbilityItem() {
        ItemStack item = new ItemStack(Material.WITHER_SKELETON_SKULL);
        ItemMeta meta = item.getItemMeta();
        meta.setDisplayName(ChatColor.DARK_PURPLE + "Curse");
        meta.setLore(Arrays.asList(
            ChatColor.GRAY + "Right-click to curse enemy",
            ChatColor.GRAY + "Slowness II + Weakness (10s)",
            ChatColor.GRAY + "Range: 4 blocks",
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
        
        // Raycast to find target
        RayTraceResult result = player.getWorld().rayTraceEntities(
            player.getEyeLocation(),
            player.getLocation().getDirection(),
            4.0,
            entity -> entity instanceof LivingEntity && entity != player
        );
        
        if (result == null || result.getHitEntity() == null) {
            player.sendActionBar(ChatColor.RED + "No target in range!");
            return;
        }
        
        LivingEntity target = (LivingEntity) result.getHitEntity();
        
        // Cost HP
        player.damage(2.0);
        
        // Apply curse
        target.addPotionEffect(new PotionEffect(PotionEffectType.SLOWNESS, 200, 1)); // 10s, level 2
        target.addPotionEffect(new PotionEffect(PotionEffectType.WEAKNESS, 200, 0)); // 10s, level 1
        
        // Visual and sound effects
        target.getWorld().spawnParticle(Particle.ELDER_GUARDIAN, target.getLocation(), 20, 0.5, 1, 0.5);
        target.getWorld().spawnParticle(Particle.SMOKE, target.getLocation(), 10, 0.3, 0.5, 0.3);
        player.playSound(player.getLocation(), Sound.ENTITY_WITCH_CELEBRATE, 1.0f, 0.5f);
        
        player.sendActionBar(ChatColor.DARK_PURPLE + "Cursed enemy!");
        
        // Set cooldown
        plugin.getAbilityManager().setCooldown(player, getId(), getCooldown());
    }
}
