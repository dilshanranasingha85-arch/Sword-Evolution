package com.swordevolution;

import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;

public class SwordEvolution extends JavaPlugin {

    private DataManager dataManager;
    private SwordManager swordManager;

    @Override
    public void onEnable() {
        this.dataManager = new DataManager(this);
        this.swordManager = new SwordManager(this, dataManager);

        Bukkit.getPluginManager().registerEvents(new SwordListener(this, dataManager, swordManager), this);

        // Start RGB animation task for God Sword holders (every 2 ticks)
        swordManager.startRgbAnimationTask();

        // Re-apply effects for any online players on reload
        for (Player player : Bukkit.getOnlinePlayers()) {
            swordManager.ensureSwordAndEffects(player);
        }

        getLogger().info("SwordEvolution enabled for Paper 1.21.11!");
    }

    @Override
    public void onDisable() {
        if (dataManager != null) {
            dataManager.save();
        }
        getLogger().info("SwordEvolution disabled and data saved.");
    }

    public DataManager getDataManager() {
        return dataManager;
    }

    public SwordManager getSwordManager() {
        return swordManager;
    }
}
