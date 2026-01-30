package com.racesmp.managers;

import com.racesmp.RaceSMPPlugin;
import com.racesmp.models.PlayerData;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.Player;

import java.io.File;
import java.io.IOException;
import java.util.*;

public class DataManager {
    
    private RaceSMPPlugin plugin;
    private Map<UUID, PlayerData> playerDataMap;
    private File dataFile;
    private FileConfiguration dataConfig;
    
    public DataManager(RaceSMPPlugin plugin) {
        this.plugin = plugin;
        this.playerDataMap = new HashMap<>();
        this.dataFile = new File(plugin.getDataFolder(), "playerdata.yml");
        
        if (!dataFile.exists()) {
            try {
                dataFile.createNewFile();
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
        
        this.dataConfig = YamlConfiguration.loadConfiguration(dataFile);
        loadAllPlayers();
    }
    
    public PlayerData getPlayerData(UUID uuid) {
        return playerDataMap.computeIfAbsent(uuid, PlayerData::new);
    }
    
    public void loadPlayerData(UUID uuid) {
        PlayerData data = new PlayerData(uuid);
        String path = uuid.toString();
        
        if (dataConfig.contains(path)) {
            data.setRaceName(dataConfig.getString(path + ".race"));
            
            List<String> skills = dataConfig.getStringList(path + ".skills");
            for (String skill : skills) {
                data.unlockSkill(skill);
            }
            
            if (dataConfig.contains(path + ".waypoint")) {
                ConfigurationSection wpSection = dataConfig.getConfigurationSection(path + ".waypoint");
                Location waypoint = new Location(
                    Bukkit.getWorld(wpSection.getString("world")),
                    wpSection.getDouble("x"),
                    wpSection.getDouble("y"),
                    wpSection.getDouble("z"),
                    (float) wpSection.getDouble("yaw"),
                    (float) wpSection.getDouble("pitch")
                );
                data.setWaypoint(waypoint);
            }
            
            data.setLastHeartReverbTime(dataConfig.getLong(path + ".lastHeartReverb", 0));
            
            // Load Mycari data
            data.setMushroomPoints(dataConfig.getInt(path + ".mushroomPoints", 0));
            data.setLastMushroomDropTime(dataConfig.getLong(path + ".lastMushroomDrop", 0));
            data.setChubbyScale(dataConfig.getDouble(path + ".chubbyScale", 0.0));
            data.setChubbyEndTime(dataConfig.getLong(path + ".chubbyEndTime", 0));
            data.setMushroomHaloCount(dataConfig.getInt(path + ".mushroomHaloCount", 0));
            data.setMushroomHaloEndTime(dataConfig.getLong(path + ".mushroomHaloEndTime", 0));
            
            // Load Dragonkin data
            data.setPowerPoints(dataConfig.getInt(path + ".powerPoints", 10));
            data.setLastPowerRegen(dataConfig.getLong(path + ".lastPowerRegen", System.currentTimeMillis()));
            
            // Load Peregrine Falcon data
            data.setTimeEnteredWater(dataConfig.getLong(path + ".timeEnteredWater", System.currentTimeMillis()));
            
            // Load Cyborg data
            data.setMegaBeamCharge(dataConfig.getInt(path + ".megaBeamCharge", 0));
            
            // Load Merfolk data
            data.setTimeOutOfWater(dataConfig.getLong(path + ".timeOutOfWater", System.currentTimeMillis()));
            data.setBubbleShieldProjectiles(dataConfig.getInt(path + ".bubbleShieldProjectiles", 0));
            data.setBubbleShieldEndTime(dataConfig.getLong(path + ".bubbleShieldEndTime", 0));
            
            // Load Tempotist data
            data.setLastMusicNoteTime(dataConfig.getLong(path + ".lastMusicNoteTime", System.currentTimeMillis()));
            
            // Load Blood Witch data
            data.setSoulCount(dataConfig.getInt(path + ".soulCount", 0));
            data.setLastSunlightDamage(dataConfig.getLong(path + ".lastSunlightDamage", 0));
            data.setFallenAngelCooldown(dataConfig.getLong(path + ".fallenAngelCooldown", 0));
        }
        
        playerDataMap.put(uuid, data);
    }
    
    public void savePlayerData(UUID uuid) {
        PlayerData data = playerDataMap.get(uuid);
        if (data == null) return;
        
        String path = uuid.toString();
        
        if (data.hasRace()) {
            dataConfig.set(path + ".race", data.getRaceName());
        }
        
        dataConfig.set(path + ".skills", new ArrayList<>(data.getUnlockedSkills()));
        
        if (data.getWaypoint() != null) {
            Location wp = data.getWaypoint();
            dataConfig.set(path + ".waypoint.world", wp.getWorld().getName());
            dataConfig.set(path + ".waypoint.x", wp.getX());
            dataConfig.set(path + ".waypoint.y", wp.getY());
            dataConfig.set(path + ".waypoint.z", wp.getZ());
            dataConfig.set(path + ".waypoint.yaw", wp.getYaw());
            dataConfig.set(path + ".waypoint.pitch", wp.getPitch());
        }
        
        dataConfig.set(path + ".lastHeartReverb", data.getLastHeartReverbTime());
        
        // Save Mycari data
        dataConfig.set(path + ".mushroomPoints", data.getMushroomPoints());
        dataConfig.set(path + ".lastMushroomDrop", data.getLastMushroomDropTime());
        dataConfig.set(path + ".chubbyScale", data.getChubbyScale());
        dataConfig.set(path + ".chubbyEndTime", data.getChubbyEndTime());
        dataConfig.set(path + ".mushroomHaloCount", data.getMushroomHaloCount());
        dataConfig.set(path + ".mushroomHaloEndTime", data.getMushroomHaloEndTime());
        
        // Save Dragonkin data
        dataConfig.set(path + ".powerPoints", data.getPowerPoints());
        dataConfig.set(path + ".lastPowerRegen", data.getLastPowerRegen());
        
        // Save Peregrine Falcon data
        dataConfig.set(path + ".timeEnteredWater", data.getTimeEnteredWater());
        
        // Save Cyborg data
        dataConfig.set(path + ".megaBeamCharge", data.getMegaBeamCharge());
        
        // Save Merfolk data
        dataConfig.set(path + ".timeOutOfWater", data.getTimeOutOfWater());
        dataConfig.set(path + ".bubbleShieldProjectiles", data.getBubbleShieldProjectiles());
        dataConfig.set(path + ".bubbleShieldEndTime", data.getBubbleShieldEndTime());
        
        // Save Tempotist data
        dataConfig.set(path + ".lastMusicNoteTime", data.getLastMusicNoteTime());
        
        // Save Blood Witch data
        dataConfig.set(path + ".soulCount", data.getSoulCount());
        dataConfig.set(path + ".lastSunlightDamage", data.getLastSunlightDamage());
        dataConfig.set(path + ".fallenAngelCooldown", data.getFallenAngelCooldown());
        
        try {
            dataConfig.save(dataFile);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
    
    public void loadAllPlayers() {
        for (String key : dataConfig.getKeys(false)) {
            try {
                UUID uuid = UUID.fromString(key);
                loadPlayerData(uuid);
            } catch (IllegalArgumentException e) {
                // Not a valid UUID, skip
            }
        }
    }
    
    public void saveAllPlayers() {
        for (UUID uuid : playerDataMap.keySet()) {
            savePlayerData(uuid);
        }
    }
}
