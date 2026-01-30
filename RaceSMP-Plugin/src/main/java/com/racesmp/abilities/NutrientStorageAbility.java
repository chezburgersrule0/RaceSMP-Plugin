package com.racesmp.abilities;

import com.racesmp.RaceSMPPlugin;
import com.racesmp.models.PlayerData;
import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

import java.util.Arrays;

public class NutrientStorageAbility extends Ability {
    
    private RaceSMPPlugin plugin;
    
    public NutrientStorageAbility(RaceSMPPlugin plugin) {
        super("nutrient_storage", "Nutrient Storage", 0);
        this.plugin = plugin;
    }
    
    @Override
    public ItemStack getAbilityItem() {
        ItemStack item = new ItemStack(Material.BOWL);
        ItemMeta meta = item.getItemMeta();
        meta.setDisplayName(ChatColor.YELLOW + "Nutrient Conversion");
        meta.setLore(Arrays.asList(
            ChatColor.GRAY + "Right-click to convert",
            ChatColor.GRAY + "1 mushroom point → 1 hunger bar",
            ChatColor.YELLOW + "No cooldown"
        ));
        item.setItemMeta(meta);
        return item;
    }
    
    @Override
    public void execute(Player player) {
        PlayerData data = plugin.getDataManager().getPlayerData(player.getUniqueId());
        
        if (data.getMushroomPoints() < 1) {
            player.sendMessage(ChatColor.RED + "Not enough mushroom points! (Need 1)");
            return;
        }
        
        // Remove 1 mushroom point
        data.removeMushroomPoints(1);
        
        // Add 2 hunger points (1 hunger bar)
        int currentFood = player.getFoodLevel();
        player.setFoodLevel(Math.min(20, currentFood + 2));
        
        // Add saturation too
        player.setSaturation(Math.min(20, player.getSaturation() + 1.0f));
        
        player.playSound(player.getLocation(), Sound.ENTITY_PLAYER_BURP, 0.5f, 1.0f);
        player.sendMessage(ChatColor.GREEN + "Converted 1 mushroom point to hunger!");
        
        // Update mushroom bar display
        updateMushroomBar(player, data);
    }
    
    private void updateMushroomBar(Player player, PlayerData data) {
        String bar = ChatColor.GREEN + "🍄 Mushrooms: " + data.getMushroomPoints() + "/10";
        player.sendActionBar(bar);
    }
}
