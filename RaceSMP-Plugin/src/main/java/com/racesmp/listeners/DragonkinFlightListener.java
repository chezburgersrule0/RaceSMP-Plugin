package com.racesmp.listeners;

import com.racesmp.RaceSMPPlugin;
import com.racesmp.models.PlayerData;
import org.bukkit.*;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerToggleSneakEvent;
import org.bukkit.util.Vector;

public class DragonkinFlightListener implements Listener {
    
    private RaceSMPPlugin plugin;
    
    public DragonkinFlightListener(RaceSMPPlugin plugin) {
        this.plugin = plugin;
    }
    
    @EventHandler
    public void onPlayerSneak(PlayerToggleSneakEvent event) {
        Player player = event.getPlayer();
        PlayerData data = plugin.getDataManager().getPlayerData(player.getUniqueId());
        
        // Check if Dragonkin with Dragon's Wings
        if (!"Dragonkin".equals(data.getRaceName()) || !data.hasSkill("dragons_wings")) {
            return;
        }
        
        // Check if sneaking (space bar pressed while gliding triggers this for some reason in some configs)
        // Actually we need to detect jump - let me use a different approach
        // We'll handle this in a repeating task that checks for space bar
    }
}
