package com.racesmp.races;

import com.racesmp.models.Skill;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

import java.util.*;

public abstract class Race {
    
    protected String name;
    protected String description;
    protected List<Skill> skills;
    protected int maxSlots;
    
    public Race(String name, String description, int maxSlots) {
        this.name = name;
        this.description = description;
        this.maxSlots = maxSlots;
        this.skills = new ArrayList<>();
        initializeSkills();
    }
    
    protected abstract void initializeSkills();
    
    public abstract void applyPassiveEffects(Player player, Set<String> unlockedSkills);
    
    public abstract void onRaceSelected(Player player);
    
    public String getName() {
        return name;
    }
    
    public String getDescription() {
        return description;
    }
    
    public List<Skill> getSkills() {
        return skills;
    }
    
    public int getMaxSlots() {
        return maxSlots;
    }
    
    public Material getGemMaterial() {
        return Material.DIAMOND; // Default, can be overridden
    }
}
