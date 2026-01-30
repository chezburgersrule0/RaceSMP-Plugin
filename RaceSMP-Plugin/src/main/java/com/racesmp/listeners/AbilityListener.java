package com.racesmp.listeners;

import com.racesmp.RaceSMPPlugin;
import com.racesmp.abilities.MemoryCallAbility;
import com.racesmp.abilities.RiftKeyAbility;
import com.racesmp.models.PlayerData;
import com.racesmp.models.Skill;
import com.racesmp.races.Race;
import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.block.BlockPlaceEvent;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.event.player.PlayerItemConsumeEvent;
import org.bukkit.inventory.ItemStack;

public class AbilityListener implements Listener {
    
    private RaceSMPPlugin plugin;
    
    public AbilityListener(RaceSMPPlugin plugin) {
        this.plugin = plugin;
    }
    
    @EventHandler
    public void onPlayerInteract(PlayerInteractEvent event) {
        Player player = event.getPlayer();
        ItemStack item = event.getItem();
        
        if (item == null || !item.hasItemMeta()) return;
        
        String displayName = ChatColor.stripColor(item.getItemMeta().getDisplayName());
        
        if (event.getAction() == Action.RIGHT_CLICK_AIR || event.getAction() == Action.RIGHT_CLICK_BLOCK) {
            // Rift Key
            if (displayName.equals("Rift Key")) {
                event.setCancelled(true);
                RiftKeyAbility riftKey = (RiftKeyAbility) plugin.getAbilityManager().getAbility("rift_key");
                if (player.getWorld().getName().equals("racesmp_whitespace")) {
                    riftKey.exitWhitespace(player);
                } else {
                    riftKey.execute(player);
                }
            }
            // Portal Jump
            else if (displayName.equals("Portal Jump")) {
                event.setCancelled(true);
                plugin.getAbilityManager().getAbility("portal_jump").execute(player);
            }
            // Memory Key
            else if (displayName.equals("Memory Key")) {
                event.setCancelled(true);
                plugin.getAbilityManager().getAbility("memory_call").execute(player);
            }
            // Mycari abilities
            else if (displayName.equals("Nutrient Conversion")) {
                event.setCancelled(true);
                plugin.getAbilityManager().getAbility("nutrient_storage").execute(player);
            }
            else if (displayName.equals("Airborne Spores")) {
                event.setCancelled(true);
                plugin.getAbilityManager().getAbility("airborne_spores").execute(player);
            }
            else if (displayName.equals("Chubby Shroom")) {
                event.setCancelled(true);
                plugin.getAbilityManager().getAbility("chubby_shroom").execute(player);
            }
            else if (displayName.equals("Spore Summon")) {
                event.setCancelled(true);
                plugin.getAbilityManager().getAbility("spore_summon").execute(player);
            }
            else if (displayName.equals("Shroom Halo")) {
                event.setCancelled(true);
                plugin.getAbilityManager().getAbility("shroom_halo").execute(player);
            }
            // Dragonkin abilities
            else if (displayName.equals("Firebreath")) {
                event.setCancelled(true);
                plugin.getAbilityManager().getAbility("firebreath").execute(player);
            }
            else if (displayName.equals("Dominating Aura")) {
                event.setCancelled(true);
                plugin.getAbilityManager().getAbility("dominating_aura").execute(player);
            }
            // Peregrine Falcon abilities
            else if (displayName.equals("Divebomb")) {
                event.setCancelled(true);
                plugin.getAbilityManager().getAbility("divebomb").execute(player);
            }
            else if (displayName.equals("Willful Ascent")) {
                event.setCancelled(true);
                plugin.getAbilityManager().getAbility("willful_ascent").execute(player);
            }
            // Cyborg abilities
            else if (displayName.equals("Overclock")) {
                event.setCancelled(true);
                plugin.getAbilityManager().getAbility("overclock").execute(player);
            }
            else if (displayName.equals("Mega Beam")) {
                event.setCancelled(true);
                plugin.getAbilityManager().getAbility("mega_beam").execute(player);
            }
            else if (displayName.equals("Last Resort")) {
                event.setCancelled(true);
                plugin.getAbilityManager().getAbility("last_resort").execute(player);
            }
            // Merfolk abilities
            else if (displayName.equals("Echolocation")) {
                event.setCancelled(true);
                plugin.getAbilityManager().getAbility("echolocation").execute(player);
            }
            else if (displayName.equals("Trident Summon")) {
                event.setCancelled(true);
                plugin.getAbilityManager().getAbility("trident_summon").execute(player);
            }
            else if (displayName.equals("Bubble Shield")) {
                event.setCancelled(true);
                plugin.getAbilityManager().getAbility("bubble_shield").execute(player);
            }
            // Hourfract abilities
            else if (displayName.equals("Time Bump")) {
                event.setCancelled(true);
                plugin.getAbilityManager().getAbility("time_bump").execute(player);
            }
            else if (displayName.equals("Futurefold Blink")) {
                event.setCancelled(true);
                plugin.getAbilityManager().getAbility("futurefold_blink").execute(player);
            }
            else if (displayName.equals("Time Stop")) {
                event.setCancelled(true);
                plugin.getAbilityManager().getAbility("time_stop").execute(player);
            }
            // Tempotist abilities
            else if (displayName.equals("Music Surge")) {
                event.setCancelled(true);
                plugin.getAbilityManager().getAbility("music_surge").execute(player);
            }
            else if (displayName.equals("Sharp Shot")) {
                event.setCancelled(true);
                plugin.getAbilityManager().getAbility("sharp_shot").execute(player);
            }
            else if (displayName.equals("Crescendo Lift")) {
                event.setCancelled(true);
                plugin.getAbilityManager().getAbility("crescendo_lift").execute(player);
            }
            else if (displayName.equals("Aria Ascension")) {
                event.setCancelled(true);
                plugin.getAbilityManager().getAbility("aria_ascension").execute(player);
            }
            // Mole abilities
            else if (displayName.equals("Place Mole Hole")) {
                event.setCancelled(true);
                plugin.getAbilityManager().getAbility("mole_hole_place").execute(player);
            }
            else if (displayName.equals("Teleport to Mole Hole")) {
                event.setCancelled(true);
                plugin.getAbilityManager().getAbility("mole_hole_teleport").execute(player);
            }
            else if (displayName.equals("Mole Drill")) {
                event.setCancelled(true);
                plugin.getAbilityManager().getAbility("mole_drill").execute(player);
            }
            else if (displayName.equals("Bombs Away!!")) {
                event.setCancelled(true);
                plugin.getAbilityManager().getAbility("bombs_away").execute(player);
            }
            // Blood Witch abilities
            else if (displayName.equals("Curse")) {
                event.setCancelled(true);
                plugin.getAbilityManager().getAbility("curse_spell").execute(player);
            }
            else if (displayName.equals("Blood Loss")) {
                event.setCancelled(true);
                plugin.getAbilityManager().getAbility("blood_loss_spell").execute(player);
            }
            else if (displayName.equals("Shadestep")) {
                event.setCancelled(true);
                plugin.getAbilityManager().getAbility("shadestep_spell").execute(player);
            }
            else if (displayName.equals("Blood Steal")) {
                event.setCancelled(true);
                plugin.getAbilityManager().getAbility("blood_steal_spell").execute(player);
            }
            else if (displayName.equals("Blood Rush")) {
                event.setCancelled(true);
                plugin.getAbilityManager().getAbility("blood_rush_spell").execute(player);
            }
        }
    }
    
    @EventHandler
    public void onPlayerEat(PlayerItemConsumeEvent event) {
        Player player = event.getPlayer();
        PlayerData data = plugin.getDataManager().getPlayerData(player.getUniqueId());
        
        // Check if Mycari race with Nutrient Storage unlocked
        if (!"Mycari".equals(data.getRaceName()) || !data.hasSkill("nutrient_storage")) {
            return;
        }
        
        Material food = event.getItem().getType();
        
        // Check if eating red or brown mushroom
        if (food == Material.RED_MUSHROOM || food == Material.BROWN_MUSHROOM) {
            // Add 1 mushroom point (max 10)
            if (data.getMushroomPoints() < 10) {
                data.addMushroomPoints(1);
                player.playSound(player.getLocation(), Sound.ENTITY_PLAYER_BURP, 0.5f, 1.2f);
                player.sendMessage(ChatColor.GREEN + "+1 Mushroom Point! (" + data.getMushroomPoints() + "/10)");
            } else {
                player.sendMessage(ChatColor.YELLOW + "Mushroom bar is full! (10/10)");
            }
        }
        
        // Cyborg: Eating redstone dust charges Mega Beam
        if ("Cyborg".equals(data.getRaceName()) && data.hasSkill("mega_beam")) {
            if (food == Material.REDSTONE) {
                // Add 5% charge
                if (data.getMegaBeamCharge() < 100) {
                    data.addMegaBeamCharge(5);
                    player.playSound(player.getLocation(), Sound.BLOCK_BEACON_AMBIENT, 0.5f, 1.5f);
                    player.sendMessage(ChatColor.AQUA + "+5% Mega Beam Charge! (" + data.getMegaBeamCharge() + "%)");
                    
                    if (data.getMegaBeamCharge() >= 100) {
                        player.sendMessage(ChatColor.GREEN + "⚡ MEGA BEAM FULLY CHARGED! ⚡");
                        player.playSound(player.getLocation(), Sound.BLOCK_BEACON_POWER_SELECT, 1.0f, 1.0f);
                    }
                } else {
                    player.sendMessage(ChatColor.YELLOW + "Mega Beam already fully charged! (100%)");
                }
            }
        }
    }
    
    @EventHandler
    public void onBlockPlace(BlockPlaceEvent event) {
        Player player = event.getPlayer();
        ItemStack item = event.getItemInHand();
        
        if (item.hasItemMeta() && item.getItemMeta().hasDisplayName()) {
            String displayName = ChatColor.stripColor(item.getItemMeta().getDisplayName());
            
            if (displayName.equals("Pathfinder's Waypoint")) {
                event.setCancelled(true);
                MemoryCallAbility memoryCall = (MemoryCallAbility) plugin.getAbilityManager().getAbility("memory_call");
                memoryCall.setWaypoint(player, event.getBlock().getLocation());
            }
        }
    }
    
    @EventHandler
    public void onInventoryClick(InventoryClickEvent event) {
        if (!(event.getWhoClicked() instanceof Player)) return;
        Player player = (Player) event.getWhoClicked();
        
        String title = event.getView().getTitle();
        
        // Race selection GUI
        if (title.equals(ChatColor.DARK_PURPLE + "Select Your Race")) {
            event.setCancelled(true);
            
            ItemStack clicked = event.getCurrentItem();
            if (clicked == null || !clicked.hasItemMeta()) return;
            
            String raceName = ChatColor.stripColor(clicked.getItemMeta().getDisplayName());
            
            if (plugin.getRaceManager().selectRace(player, raceName)) {
                player.closeInventory();
                player.sendMessage(ChatColor.GREEN + "You have selected the " + raceName + " race!");
            }
        }
        // Skill tree GUI
        else if (title.contains("Skill Tree")) {
            event.setCancelled(true);
            
            ItemStack clicked = event.getCurrentItem();
            if (clicked == null || !clicked.hasItemMeta()) return;
            
            if (clicked.getType() == Material.RED_STAINED_GLASS_PANE) {
                PlayerData data = plugin.getDataManager().getPlayerData(player.getUniqueId());
                Race race = plugin.getRaceManager().getRace(data.getRaceName());
                
                String skillName = ChatColor.stripColor(clicked.getItemMeta().getDisplayName());
                
                for (Skill skill : race.getSkills()) {
                    if (skill.getName().equals(skillName)) {
                        if (plugin.getSkillManager().tryUnlockSkill(player, skill)) {
                            player.closeInventory();
                            // Reopen GUI to show update
                            plugin.getSkillManager().openSkillTree(player);
                        }
                        break;
                    }
                }
            }
        }
        // Mole Hole teleport GUI
        else if (title.equals(ChatColor.GOLD + "Mole Holes")) {
            event.setCancelled(true);
            
            ItemStack clicked = event.getCurrentItem();
            if (clicked == null || clicked.getType() == Material.AIR) return;
            
            // Get hole index from slot
            int holeIndex = event.getSlot();
            
            // Teleport to hole
            MoleHoleTeleportAbility ability = (MoleHoleTeleportAbility) plugin.getAbilityManager().getAbility("mole_hole_teleport");
            ability.teleportToHole(player, holeIndex);
        }
    }
}
