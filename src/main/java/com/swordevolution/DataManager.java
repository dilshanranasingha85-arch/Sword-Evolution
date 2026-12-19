package com.swordevolution;

import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.configuration.file.YamlConfiguration;

import java.io.File;
import java.io.IOException;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

public class DataManager {

    private final SwordEvolution plugin;
    private final File file;
    private final FileConfiguration config;

    private final Map<UUID, Integer> kills = new HashMap<>();
    private final Map<UUID, Map<UUID, Integer>> victimKillCounts = new HashMap<>();
    private final Set<UUID> bannedPlayers = new HashSet<>();

    public DataManager(SwordEvolution plugin) {
        this.plugin = plugin;
        if (!plugin.getDataFolder().exists()) {
            plugin.getDataFolder().mkdirs();
        }
        this.file = new File(plugin.getDataFolder(), "data.yml");
        this.config = YamlConfiguration.loadConfiguration(file);
        load();
    }

    public void load() {
        kills.clear();
        victimKillCounts.clear();
        bannedPlayers.clear();

        if (config.contains("kills")) {
            for (String key : config.getConfigurationSection("kills").getKeys(false)) {
                try {
                    UUID uuid = UUID.fromString(key);
                    kills.put(uuid, config.getInt("kills." + key, 0));
                } catch (IllegalArgumentException ignored) {
                }
            }
        }

        if (config.contains("banned")) {
            for (String key : config.getStringList("banned")) {
                try {
                    bannedPlayers.add(UUID.fromString(key));
                } catch (IllegalArgumentException ignored) {
                }
            }
        }

        if (config.contains("victim-kills")) {
            for (String killerKey : config.getConfigurationSection("victim-kills").getKeys(false)) {
                try {
                    UUID killerId = UUID.fromString(killerKey);
                    Map<UUID, Integer> map = new HashMap<>();
                    for (String victimKey : config.getConfigurationSection("victim-kills." + killerKey).getKeys(false)) {
                        try {
                            UUID victimId = UUID.fromString(victimKey);
                            map.put(victimId, config.getInt("victim-kills." + killerKey + "." + victimKey, 0));
                        } catch (IllegalArgumentException ignored) {
                        }
                    }
                    victimKillCounts.put(killerId, map);
                } catch (IllegalArgumentException ignored) {
                }
            }
        }
    }

    public void save() {
        config.set("kills", null);
        for (Map.Entry<UUID, Integer> entry : kills.entrySet()) {
            config.set("kills." + entry.getKey(), entry.getValue());
        }

        config.set("banned", bannedPlayers.stream().map(UUID::toString).toList());

        config.set("victim-kills", null);
        for (Map.Entry<UUID, Map<UUID, Integer>> entry : victimKillCounts.entrySet()) {
            String killerKey = entry.getKey().toString();
            for (Map.Entry<UUID, Integer> sub : entry.getValue().entrySet()) {
                config.set("victim-kills." + killerKey + "." + sub.getKey(), sub.getValue());
            }
        }

        try {
            config.save(file);
        } catch (IOException e) {
            plugin.getLogger().warning("Failed to save data.yml: " + e.getMessage());
        }
    }

    public int getKills(UUID uuid) {
        return kills.getOrDefault(uuid, 0);
    }

    public void setKills(UUID uuid, int amount) {
        kills.put(uuid, Math.max(0, amount));
        save();
    }

    public int incrementVictimKills(UUID killer, UUID victim) {
        Map<UUID, Integer> map = victimKillCounts.computeIfAbsent(killer, k -> new HashMap<>());
        int next = map.getOrDefault(victim, 0) + 1;
        map.put(victim, next);
        save();
        return next;
    }

    public boolean isBanned(UUID uuid) {
        return bannedPlayers.contains(uuid);
    }

    public void setBanned(UUID uuid, boolean banned) {
        if (banned) {
            bannedPlayers.add(uuid);
        } else {
            bannedPlayers.remove(uuid);
        }
        save();
    }
}
