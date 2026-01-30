package com.racesmp;

import com.racesmp.commands.*;
import com.racesmp.listeners.*;
import com.racesmp.races.*;
import com.racesmp.managers.*;
import org.bukkit.plugin.java.JavaPlugin;

public class RaceSMPPlugin extends JavaPlugin {
    
    private static RaceSMPPlugin instance;
    private RaceManager raceManager;
    private DataManager dataManager;
    private SkillManager skillManager;
    private AbilityManager abilityManager;
    
    @Override
    public void onEnable() {
        instance = this;
        
        // Save default config
        saveDefaultConfig();
        
        // Initialize managers
        dataManager = new DataManager(this);
        raceManager = new RaceManager(this);
        skillManager = new SkillManager(this);
        abilityManager = new AbilityManager(this);
        
        // Register races
        registerRaces();
        
        // Register commands
        getCommand("race").setExecutor(new RaceCommand(this));
        getCommand("skills").setExecutor(new SkillCommand(this));
        getCommand("startevent").setExecutor(new StartEventCommand(this));
        getCommand("racereload").setExecutor(new ReloadCommand(this));
        
        // Register listeners
        getServer().getPluginManager().registerEvents(new PlayerJoinListener(this), this);
        getServer().getPluginManager().registerEvents(new AbilityListener(this), this);
        getServer().getPluginManager().registerEvents(new PlayerTickListener(this), this);
        getServer().getPluginManager().registerEvents(new ProjectileListener(this), this);
        getServer().getPluginManager().registerEvents(new DamageListener(this), this);
        getServer().getPluginManager().registerEvents(new ItemProtectionListener(this), this);
        getServer().getPluginManager().registerEvents(new EntityDeathListener(this), this);
        
        getLogger().info("Race SMP Plugin has been enabled!");
    }
    
    @Override
    public void onDisable() {
        // Save all player data
        if (dataManager != null) {
            dataManager.saveAllPlayers();
        }
        getLogger().info("Race SMP Plugin has been disabled!");
    }
    
    private void registerRaces() {
        // Register Atherial race
        raceManager.registerRace(new AtherialRace(this));
        
        // Register Mycari race
        raceManager.registerRace(new MycariRace(this));
        
        // Register Dragonkin race
        raceManager.registerRace(new DragonkinRace(this));
        
        // Register Peregrine Falcon race
        raceManager.registerRace(new PeregrineFalconRace(this));
        
        // Register Cyborg race
        raceManager.registerRace(new CyborgRace(this));
        
        // Register Merfolk race
        raceManager.registerRace(new MerfolkRace(this));
        
        // Register Hourfract race
        raceManager.registerRace(new HourfractRace(this));
        
        // Register Tempotist race
        raceManager.registerRace(new TempotistRace(this));
        
        // Register Mole race
        raceManager.registerRace(new MoleRace(this));
        
        // Register Blood Witch race
        raceManager.registerRace(new BloodWitchRace(this));
        
        // All races registered
    }
    
    public static RaceSMPPlugin getInstance() {
        return instance;
    }
    
    public RaceManager getRaceManager() {
        return raceManager;
    }
    
    public DataManager getDataManager() {
        return dataManager;
    }
    
    public SkillManager getSkillManager() {
        return skillManager;
    }
    
    public AbilityManager getAbilityManager() {
        return abilityManager;
    }
}
