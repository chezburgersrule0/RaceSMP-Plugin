package com.racesmp.listeners;

import com.racesmp.RaceSMPPlugin;
import com.racesmp.models.PlayerData;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.ChatColor;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.scheduler.BukkitRunnable;

public class PlayerTickListener implements Listener {
    
    private RaceSMPPlugin plugin;
    
    public PlayerTickListener(RaceSMPPlugin plugin) {
        this.plugin = plugin;
        startPassiveEffectTask();
    }
    
    private void startPassiveEffectTask() {
        new BukkitRunnable() {
            @Override
            public void run() {
                for (Player player : Bukkit.getOnlinePlayers()) {
                    plugin.getRaceManager().applyPassiveEffects(player);
                    
                    // Mycari specific: mushroom drops and UI
                    handleMycariPassives(player);
                    
                    // Dragonkin specific: power regen and UI
                    handleDragonkinPassives(player);
                    
                    // Peregrine Falcon specific: power regen and reduced gravity
                    handlePeregrineFalconPassives(player);
                    
                    // Cyborg specific: Mega Beam charge display
                    handleCyborgPassives(player);
                    
                    // Hourfract specific: Location tracking
                    handleHourfractPassives(player);
                    
                    // Blood Witch specific: Soul UI and kitten companion
                    handleBloodWitchPassives(player);
                }
            }
        }.runTaskTimer(plugin, 0, 20); // Run every second
    }
    
    private void handleBloodWitchPassives(Player player) {
        PlayerData data = plugin.getDataManager().getPlayerData(player.getUniqueId());
        
        if (!"Blood Witch".equals(data.getRaceName())) {
            return;
        }
        
        // Display Soul Siphon bar if awakening unlocked
        if (data.hasSkill("soul_siphon")) {
            int soulCount = data.getSoulCount();
            ChatColor color = soulCount == 25 ? ChatColor.LIGHT_PURPLE : soulCount >= 15 ? ChatColor.RED : ChatColor.DARK_RED;
            String indicator = soulCount == 25 ? " ⚡READY⚡" : "";
            String bar = color + "☠ Souls: " + soulCount + "/25" + indicator;
            player.sendActionBar(bar);
            
            // Spawn/maintain kitten companion
            handleKittenCompanion(player, data);
        }
    }
    
    private void handleKittenCompanion(Player player, PlayerData data) {
        java.util.UUID kittenUUID = data.getCompanionKittenUUID();
        org.bukkit.entity.Cat kitten = null;
        
        // Find existing kitten
        if (kittenUUID != null) {
            org.bukkit.entity.Entity entity = player.getServer().getEntity(kittenUUID);
            if (entity instanceof org.bukkit.entity.Cat && !entity.isDead()) {
                kitten = (org.bukkit.entity.Cat) entity;
            }
        }
        
        // Spawn new kitten if needed
        if (kitten == null) {
            kitten = (org.bukkit.entity.Cat) player.getWorld().spawnEntity(
                player.getLocation(), org.bukkit.entity.EntityType.CAT);
            kitten.setCatType(org.bukkit.entity.Cat.Type.BLACK);
            kitten.setAge(-24000); // Keep as kitten
            kitten.setAgeLock(true);
            kitten.setOwner(player);
            kitten.setCustomName(org.bukkit.ChatColor.DARK_RED + player.getName() + "'s Familiar");
            kitten.setCustomNameVisible(true);
            kitten.setInvulnerable(true);
            data.setCompanionKittenUUID(kitten.getUniqueId());
        }
        
        // Teleport kitten if too far
        if (kitten.getLocation().distance(player.getLocation()) > 10) {
            kitten.teleport(player.getLocation());
        }
    }
    
    private void handleHourfractPassives(Player player) {
        PlayerData data = plugin.getDataManager().getPlayerData(player.getUniqueId());
        
        if (!"Hourfract".equals(data.getRaceName())) {
            return;
        }
        
        // Track location every second for Time Bump
        data.addLocationToHistory(player.getLocation());
    }
    
    private void handleCyborgPassives(Player player) {
        PlayerData data = plugin.getDataManager().getPlayerData(player.getUniqueId());
        
        if (!"Cyborg".equals(data.getRaceName())) {
            return;
        }
        
        // Display Mega Beam charge if unlocked
        if (data.hasSkill("mega_beam")) {
            int charge = data.getMegaBeamCharge();
            ChatColor color = charge >= 100 ? ChatColor.GREEN : charge >= 50 ? ChatColor.YELLOW : ChatColor.RED;
            String bar = color + "⚡ Mega Beam: " + charge + "%";
            player.sendActionBar(bar);
        }
    }
    
    private void handlePeregrineFalconPassives(Player player) {
        PlayerData data = plugin.getDataManager().getPlayerData(player.getUniqueId());
        
        if (!"Peregrine Falcon".equals(data.getRaceName())) {
            return;
        }
        
        long currentTime = System.currentTimeMillis();
        
        // Power regeneration (if Mayfly unlocked)
        if (data.hasSkill("mayfly")) {
            if (currentTime - data.getLastPowerRegen() >= 1000 && data.getPowerPoints() < 10) {
                data.addPowerPoints(1);
                data.setLastPowerRegen(currentTime);
            }
            
            // Display power bar
            String bar = ChatColor.AQUA + "⚡ Power: " + data.getPowerPoints() + "/10";
            player.sendActionBar(bar);
            
            // Wing boost when gliding and looking up
            if (player.isGliding()) {
                Vector velocity = player.getVelocity();
                double pitch = player.getLocation().getPitch();
                
                if (pitch < -20 && data.getPowerPoints() >= 4) {
                    if (!data.isWingBoosting()) {
                        data.removePowerPoints(4);
                        Vector direction = player.getLocation().getDirection();
                        player.setVelocity(direction.multiply(2.5));
                        
                        player.playSound(player.getLocation(), Sound.ENTITY_FIREWORK_ROCKET_LAUNCH, 1.0f, 1.0f);
                        player.getWorld().spawnParticle(Particle.CLOUD, player.getLocation(), 20, 0.2, 0.2, 0.2, 0.1);
                        
                        data.setWingBoosting(true);
                    }
                } else {
                    data.setWingBoosting(false);
                }
            } else {
                data.setWingBoosting(false);
            }
        }
        
        // Reduced gravity (0.8x = slower fall)
        if (!player.isOnGround() && !player.isGliding()) {
            player.setVelocity(player.getVelocity().add(new org.bukkit.util.Vector(0, 0.02, 0)));
        }
    }
    
    private void handleDragonkinPassives(Player player) {
        PlayerData data = plugin.getDataManager().getPlayerData(player.getUniqueId());
        
        if (!"Dragonkin".equals(data.getRaceName())) {
            return;
        }
        
        long currentTime = System.currentTimeMillis();
        
        // Power regeneration (1 point per second)
        if (data.hasSkill("dragons_wings")) {
            if (currentTime - data.getLastPowerRegen() >= 1000 && data.getPowerPoints() < 10) {
                data.addPowerPoints(1);
                data.setLastPowerRegen(currentTime);
            }
            
            // Display power bar
            String bar = ChatColor.GOLD + "⚡ Power: " + data.getPowerPoints() + "/10";
            player.sendActionBar(bar);
            
            // Wing boost when gliding and trying to go up
            if (player.isGliding()) {
                Vector velocity = player.getVelocity();
                // Detect if player is trying to boost (looking up while gliding)
                double pitch = player.getLocation().getPitch();
                
                // If looking up (negative pitch) and have power
                if (pitch < -20 && data.getPowerPoints() >= 4) {
                    // Check if they just started looking up (boost trigger)
                    if (!data.isWingBoosting()) {
                        // Boost!
                        data.removePowerPoints(4);
                        Vector direction = player.getLocation().getDirection();
                        player.setVelocity(direction.multiply(2.5));
                        
                        player.playSound(player.getLocation(), Sound.ENTITY_FIREWORK_ROCKET_LAUNCH, 1.0f, 1.0f);
                        player.getWorld().spawnParticle(Particle.FLAME, player.getLocation(), 20, 0.2, 0.2, 0.2, 0.1);
                        
                        data.setWingBoosting(true);
                    }
                } else {
                    data.setWingBoosting(false);
                }
            } else {
                data.setWingBoosting(false);
            }
            
            // Enhanced gravity (1.25x)
            if (!player.isOnGround() && !player.isGliding()) {
                player.setVelocity(player.getVelocity().add(new org.bukkit.util.Vector(0, -0.05, 0)));
            }
        }
    }
    
    private void handleMycariPassives(Player player) {
        PlayerData data = plugin.getDataManager().getPlayerData(player.getUniqueId());
        
        if (!"Mycari".equals(data.getRaceName())) {
            return;
        }
        
        long currentTime = System.currentTimeMillis();
        
        // Passive mushroom drop every 45 seconds
        if (currentTime - data.getLastMushroomDropTime() >= 45000) {
            // Alternate between red and brown mushroom
            boolean isRed = (System.currentTimeMillis() / 45000) % 2 == 0;
            ItemStack mushroom = new ItemStack(isRed ? Material.RED_MUSHROOM : Material.BROWN_MUSHROOM, 1);
            
            player.getWorld().dropItemNaturally(player.getLocation(), mushroom);
            player.playSound(player.getLocation(), Sound.BLOCK_FUNGUS_PLACE, 0.5f, 1.0f);
            
            data.setLastMushroomDropTime(currentTime);
        }
        
        // Display mushroom bar if Nutrient Storage is unlocked
        if (data.hasSkill("nutrient_storage")) {
            String bar = ChatColor.GREEN + "🍄 " + data.getMushroomPoints() + "/10";
            player.sendActionBar(bar);
        }
    }
}
