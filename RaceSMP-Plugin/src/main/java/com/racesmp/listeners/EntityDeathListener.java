package com.racesmp.listeners;

import com.racesmp.RaceSMPPlugin;
import com.racesmp.models.PlayerData;
import org.bukkit.ChatColor;
import org.bukkit.Location;
import org.bukkit.Particle;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDeathEvent;
import org.bukkit.scheduler.BukkitRunnable;

public class EntityDeathListener implements Listener {
    
    private RaceSMPPlugin plugin;
    
    public EntityDeathListener(RaceSMPPlugin plugin) {
        this.plugin = plugin;
    }
    
    @EventHandler
    public void onEntityDeath(EntityDeathEvent event) {
        if (event.getEntity().getKiller() == null) {
            return;
        }
        
        Player killer = event.getEntity().getKiller();
        PlayerData data = plugin.getDataManager().getPlayerData(killer.getUniqueId());
        
        // Blood Witch Soul Siphon
        if ("Blood Witch".equals(data.getRaceName()) && data.hasSkill("soul_siphon")) {
            int currentSouls = data.getSoulCount();
            
            if (currentSouls < 25) {
                data.incrementSoulCount();
                
                // Soul flame particle from enemy to player
                Location enemyLoc = event.getEntity().getLocation();
                new BukkitRunnable() {
                    double t = 0;
                    
                    @Override
                    public void run() {
                        if (t >= 1.0) {
                            cancel();
                            return;
                        }
                        
                        Location particleLoc = enemyLoc.clone().add(
                            (killer.getLocation().getX() - enemyLoc.getX()) * t,
                            (killer.getLocation().getY() - enemyLoc.getY()) * t + 1,
                            (killer.getLocation().getZ() - enemyLoc.getZ()) * t
                        );
                        
                        enemyLoc.getWorld().spawnParticle(Particle.SOUL_FIRE_FLAME, particleLoc, 1);
                        
                        t += 0.05;
                    }
                }.runTaskTimer(plugin, 0, 1);
                
                int newCount = data.getSoulCount();
                killer.sendActionBar(ChatColor.DARK_PURPLE + "Soul absorbed! (" + newCount + "/25) [+" + newCount + "% dmg]");
            }
        }
    }
}
