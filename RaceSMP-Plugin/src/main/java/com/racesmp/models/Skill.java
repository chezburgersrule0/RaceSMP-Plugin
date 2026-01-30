package com.racesmp.models;

import org.bukkit.Material;
import org.bukkit.inventory.ItemStack;

import java.util.HashMap;
import java.util.Map;

public class Skill {
    
    private String id;
    private String name;
    private String description;
    private int level; // 0 = starting, 1-5 = unlocks
    private SkillType type;
    private Map<Material, Integer> requiredItems;
    
    public Skill(String id, String name, String description, int level, SkillType type) {
        this.id = id;
        this.name = name;
        this.description = description;
        this.level = level;
        this.type = type;
        this.requiredItems = new HashMap<>();
    }
    
    public Skill addRequirement(Material material, int amount) {
        requiredItems.put(material, amount);
        return this;
    }
    
    public String getId() {
        return id;
    }
    
    public String getName() {
        return name;
    }
    
    public String getDescription() {
        return description;
    }
    
    public int getLevel() {
        return level;
    }
    
    public SkillType getType() {
        return type;
    }
    
    public Map<Material, Integer> getRequiredItems() {
        return requiredItems;
    }
    
    public enum SkillType {
        PASSIVE,
        ABILITY
    }
}
