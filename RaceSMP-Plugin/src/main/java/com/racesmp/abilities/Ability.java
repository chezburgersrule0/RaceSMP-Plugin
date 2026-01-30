package com.racesmp.abilities;

import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

public abstract class Ability {
    
    protected String id;
    protected String name;
    protected long cooldown;
    
    public Ability(String id, String name, long cooldown) {
        this.id = id;
        this.name = name;
        this.cooldown = cooldown;
    }
    
    public abstract ItemStack getAbilityItem();
    
    public abstract void execute(Player player);
    
    public String getId() {
        return id;
    }
    
    public String getName() {
        return name;
    }
    
    public long getCooldown() {
        return cooldown;
    }
}
