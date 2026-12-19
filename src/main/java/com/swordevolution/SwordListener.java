package com.swordevolution;

import org.bukkit.BanList;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.block.Block;
import org.bukkit.entity.Entity;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.entity.PlayerDeathEvent;
import org.bukkit.event.player.PlayerDropItemEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerLoginEvent;
import org.bukkit.event.player.PlayerRespawnEvent;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.inventory.ItemStack;

public class SwordListener implements Listener {

    private final SwordEvolution plugin;
    private final DataManager dataManager;
    private final SwordManager swordManager;

    public SwordListener(SwordEvolution plugin, DataManager dataManager, SwordManager swordManager) {
        this.plugin = plugin;
        this.dataManager = dataManager;
        this.swordManager = swordManager;
    }

    @EventHandler(priority = EventPriority.HIGHEST)
    public void onPlayerLogin(PlayerLoginEvent event) {
        Player player = event.getPlayer();
        if (dataManager.isBanned(player.getUniqueId())) {
            event.disallow(PlayerLoginEvent.Result.KICK_BANNED,
                    "§c§lBanned by God Sword!\n§7You were killed 3 times by the same player.");
        }
    }

    @EventHandler
    public void onPlayerJoin(PlayerJoinEvent event) {
        Player player = event.getPlayer();
        Bukkit.getScheduler().runTaskLater(plugin, () -> {
            if (player.isOnline()) {
                swordManager.ensureSwordAndEffects(player);
            }
        }, 5L);
    }

    @EventHandler
    public void onPlayerRespawn(PlayerRespawnEvent event) {
        Player player = event.getPlayer();
        Bukkit.getScheduler().runTaskLater(plugin, () -> {
            if (player.isOnline()) {
                swordManager.ensureSwordAndEffects(player);
            }
        }, 5L);
    }

    @EventHandler
    public void onPlayerDropItem(PlayerDropItemEvent event) {
        ItemStack dropped = event.getItemDrop().getItemStack();
        if (swordManager.isEvolutionSword(dropped)) {
            event.setCancelled(true);
            event.getPlayer().sendMessage("§cYou cannot drop your Evolution Sword!");
        }
    }

    @EventHandler
    public void onPlayerInteract(PlayerInteractEvent event) {
        if (event.getHand() != EquipmentSlot.HAND) {
            return;
        }
        Action action = event.getAction();
        if (action != Action.RIGHT_CLICK_AIR && action != Action.RIGHT_CLICK_BLOCK) {
            return;
        }

        Player player = event.getPlayer();
        ItemStack item = event.getItem();
        if (!swordManager.isEvolutionSword(item)) {
            return;
        }

        int kills = dataManager.getKills(player.getUniqueId());
        if (SwordTier.fromKills(kills) != SwordTier.GOD) {
            return;
        }

        event.setCancelled(true);

        if (!swordManager.canUseLightning(player)) {
            long rem = swordManager.getRemainingLightningSeconds(player);
            player.sendMessage("§eLightning cooldown: §c" + rem + "s");
            return;
        }

        Block targetBlock = player.getTargetBlockExact(35);
        Location strikeLoc = (targetBlock != null)
                ? targetBlock.getLocation().add(0.5, 1.0, 0.5)
                : player.getLocation().add(player.getLocation().getDirection().normalize().multiply(10));

        player.getWorld().strikeLightning(strikeLoc);

        for (Entity entity : player.getWorld().getNearbyEntities(strikeLoc, 4.0, 4.0, 4.0)) {
            if (entity instanceof LivingEntity living && !entity.getUniqueId().equals(player.getUniqueId())) {
                living.damage(8.0, player);
            }
        }

        swordManager.markLightningUsed(player);
        player.sendMessage("§6§lGOD LIGHTNING! §eStruck target location.");
    }

    @EventHandler
    public void onPlayerDeath(PlayerDeathEvent event) {
        Player victim = event.getEntity();
        Player killer = victim.getKiller();

        // Keep evolution sword out of drops
        event.getDrops().removeIf(swordManager::isEvolutionSword);

        if (killer == null || killer.equals(victim)) {
            return;
        }

        int newKills = dataManager.getKills(killer.getUniqueId()) + 1;
        dataManager.setKills(killer.getUniqueId(), newKills);

        SwordTier oldTier = SwordTier.fromKills(newKills - 1);
        SwordTier newTier = SwordTier.fromKills(newKills);

        swordManager.ensureSwordAndEffects(killer);

        if (newTier != oldTier) {
            killer.sendMessage("§a§lEVOLUTION! §fYour sword evolved to " + newTier.getColorCode() + "§l" + newTier.getDisplayName() + "§f!");
        }

        int repeatKills = dataManager.incrementVictimKills(killer.getUniqueId(), victim.getUniqueId());
        if (repeatKills >= 3) {
            dataManager.setBanned(victim.getUniqueId(), true);
            String reason = "§c§lBanned by God Sword!\n§7Killed 3 times by " + killer.getName() + ".";
            Bukkit.getBanList(BanList.Type.NAME).addBan(victim.getName(), reason, null, "SwordEvolution");
            victim.kickPlayer(reason);
            Bukkit.broadcastMessage("§6§l[SwordEvolution] §e" + victim.getName() + " §cwas banned after being killed 3 times by §e" + killer.getName() + "§c!");
        }
    }
}
