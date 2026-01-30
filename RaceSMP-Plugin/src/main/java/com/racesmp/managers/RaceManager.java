package com.racesmp.managers;

import com.racesmp.RaceSMPPlugin;
import com.racesmp.races.Race;
import org.bukkit.entity.Player;

import java.util.*;

public class RaceManager {
    
    private RaceSMPPlugin plugin;
    private Map<String, Race> races;
    private Map<String, Integer> raceSlotsTaken;
    private boolean selectionEnabled;
    
    public RaceManager(RaceSMPPlugin plugin) {
        this.plugin = plugin;
        this.races = new HashMap<>();
        this.raceSlotsTaken = new HashMap<>();
        this.selectionEnabled = false;
    }
    
    public void registerRace(Race race) {
        races.put(race.getName(), race);
        raceSlotsTaken.put(race.getName(), 0);
    }
    
    public Race getRace(String name) {
        return races.get(name);
    }
    
    public Collection<Race> getAllRaces() {
        return races.values();
    }
    
    public boolean selectRace(Player player, String raceName) {
        Race race = races.get(raceName);
        if (race == null) {
            return false;
        }
        
        // Check if slots are available
        int taken = raceSlotsTaken.get(raceName);
        if (taken >= race.getMaxSlots()) {
            player.sendMessage("§cThis race is full!");
            return false;
        }
        
        // Assign race
        plugin.getDataManager().getPlayerData(player.getUniqueId()).setRaceName(raceName);
        raceSlotsTaken.put(raceName, taken + 1);
        
        // Call race selection event
        race.onRaceSelected(player);
        
        return true;
    }
    
    public boolean isSlotAvailable(String raceName) {
        Race race = races.get(raceName);
        if (race == null) return false;
        
        return raceSlotsTaken.get(raceName) < race.getMaxSlots();
    }
    
    public int getAvailableSlots(String raceName) {
        Race race = races.get(raceName);
        if (race == null) return 0;
        
        return race.getMaxSlots() - raceSlotsTaken.get(raceName);
    }
    
    public void enableSelection() {
        this.selectionEnabled = true;
    }
    
    public boolean isSelectionEnabled() {
        return selectionEnabled;
    }
    
    public void applyPassiveEffects(Player player) {
        String raceName = plugin.getDataManager().getPlayerData(player.getUniqueId()).getRaceName();
        if (raceName == null) return;
        
        Race race = getRace(raceName);
        if (race != null) {
            Set<String> unlockedSkills = plugin.getDataManager().getPlayerData(player.getUniqueId()).getUnlockedSkills();
            race.applyPassiveEffects(player, unlockedSkills);
        }
    }
}
