package com.swordevolution;

import org.bukkit.Material;

public enum SwordTier {
    WOOD("Wood Sword", Material.WOODEN_SWORD, 0, "§7"),
    STONE("Stone Sword", Material.STONE_SWORD, 3, "§f"),
    IRON("Iron Sword", Material.IRON_SWORD, 8, "§b"),
    DIAMOND("Diamond Sword", Material.DIAMOND_SWORD, 15, "§3"),
    NETHERITE("Netherite Sword", Material.NETHERITE_SWORD, 25, "§5"),
    GOD("God Sword", Material.NETHERITE_SWORD, 40, "§6");

    private final String displayName;
    private final Material material;
    private final int killsRequired;
    private final String colorCode;

    SwordTier(String displayName, Material material, int killsRequired, String colorCode) {
        this.displayName = displayName;
        this.material = material;
        this.killsRequired = killsRequired;
        this.colorCode = colorCode;
    }

    public String getDisplayName() {
        return displayName;
    }

    public Material getMaterial() {
        return material;
    }

    public int getKillsRequired() {
        return killsRequired;
    }

    public String getColorCode() {
        return colorCode;
    }

    public static SwordTier fromKills(int kills) {
        SwordTier current = WOOD;
        for (SwordTier tier : values()) {
            if (kills >= tier.killsRequired) {
                current = tier;
            }
        }
        return current;
    }
}
