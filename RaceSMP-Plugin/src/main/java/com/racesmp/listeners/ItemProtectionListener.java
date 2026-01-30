package com.racesmp.listeners;

import com.racesmp.RaceSMPPlugin;
import com.racesmp.models.PlayerData;
import com.racesmp.races.Race;
import org.bukkit.ChatColor;
import org.bukkit.entity.Item;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.PlayerDeathEvent;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryType;
import org.bukkit.event.player.PlayerDropItemEvent;
import org.bukkit.event.player.PlayerRespawnEvent;
import org.bukkit.inventory.ItemStack;

import java.util.*;

public class ItemProtectionListener implements Listener {
    
    private RaceSMPPlugin plugin;
    private Map<UUID, List<ItemStack>> savedAbilityItems;
    
    public ItemProtectionListener(RaceSMPPlugin plugin) {
        this.plugin = plugin;
        this.savedAbilityItems = new HashMap<>();
    }
    
    @EventHandler
    public void onPlayerDropItem(PlayerDropItemEvent event) {
        Player player = event.getPlayer();
        ItemStack item = event.getItemDrop().getItemStack();
        
        // Check if it's an ability item
        if (isAbilityItem(item)) {
            event.setCancelled(true);
            player.sendMessage(ChatColor.RED + "You cannot drop ability items!");
        }
    }
    
    @EventHandler
    public void onPlayerDeath(PlayerDeathEvent event) {
        Player player = event.getEntity();
        List<ItemStack> abilityItems = new ArrayList<>();
        
        // Find and save all ability items
        Iterator<ItemStack> iterator = event.getDrops().iterator();
        while (iterator.hasNext()) {
            ItemStack item = iterator.next();
            if (isAbilityItem(item)) {
                abilityItems.add(item.clone());
                iterator.remove(); // Remove from drops
            }
        }
        
        // Save ability items for respawn
        if (!abilityItems.isEmpty()) {
            savedAbilityItems.put(player.getUniqueId(), abilityItems);
        }
    }
    
    @EventHandler
    public void onPlayerRespawn(PlayerRespawnEvent event) {
        Player player = event.getPlayer();
        UUID uuid = player.getUniqueId();
        
        // Return saved ability items
        if (savedAbilityItems.containsKey(uuid)) {
            List<ItemStack> items = savedAbilityItems.get(uuid);
            
            // Give items back after a short delay (inventory needs to be ready)
            org.bukkit.scheduler.BukkitRunnable task = new org.bukkit.scheduler.BukkitRunnable() {
                @Override
                public void run() {
                    for (ItemStack item : items) {
                        player.getInventory().addItem(item);
                    }
                    player.sendMessage(ChatColor.GREEN + "Your ability items have been returned!");
                }
            };
            task.runTaskLater(plugin, 1L);
            
            savedAbilityItems.remove(uuid);
        }
    }
    
    @EventHandler
    public void onInventoryClick(InventoryClickEvent event) {
        if (!(event.getWhoClicked() instanceof Player)) {
            return;
        }
        
        // Prevent ability items from being used in crafting, anvils, enchanting, etc.
        if (event.getInventory().getType() == InventoryType.CRAFTING ||
            event.getInventory().getType() == InventoryType.WORKBENCH ||
            event.getInventory().getType() == InventoryType.ANVIL ||
            event.getInventory().getType() == InventoryType.ENCHANTING ||
            event.getInventory().getType() == InventoryType.GRINDSTONE ||
            event.getInventory().getType() == InventoryType.SMITHING) {
            
            ItemStack cursor = event.getCursor();
            ItemStack current = event.getCurrentItem();
            
            if (isAbilityItem(cursor) || isAbilityItem(current)) {
                event.setCancelled(true);
                ((Player) event.getWhoClicked()).sendMessage(ChatColor.RED + "You cannot use ability items in crafting!");
            }
        }
    }
    
    private boolean isAbilityItem(ItemStack item) {
        if (item == null || !item.hasItemMeta() || !item.getItemMeta().hasDisplayName()) {
            return false;
        }
        
        String displayName = ChatColor.stripColor(item.getItemMeta().getDisplayName());
        
        // List of all ability item names
        Set<String> abilityNames = new HashSet<>(Arrays.asList(
            // Atherial
            "Rift Key", "Portal Jump", "Memory Key", "Pathfinder's Waypoint", "Mindspace Flight",
            // Mycari
            "Nutrient Conversion", "Airborne Spores", "Chubby Shroom", "Spore Summon", "Shroom Halo",
            // Dragonkin
            "Firebreath", "Dominating Aura",
            // Peregrine Falcon
            "Divebomb", "Willful Ascent",
            // Cyborg
            "Overclock", "Mega Beam", "Last Resort",
            // Merfolk
            "Echolocation", "Trident Summon", "Bubble Shield",
            // Hourfract
            "Time Bump", "Futurefold Blink", "Time Stop",
            // Tempotist
            "Music Surge", "Sharp Shot", "Crescendo Lift", "Aria Ascension",
            // Mole
            "Place Mole Hole", "Teleport to Mole Hole", "Mole Drill", "Bombs Away!!",
            // Blood Witch
            "Curse", "Blood Loss", "Shadestep", "Blood Steal", "Blood Rush"
        ));
        
        return abilityNames.contains(displayName);
    }
}
