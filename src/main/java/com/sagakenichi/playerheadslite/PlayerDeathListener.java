package com.sagakenichi.playerheadslite;

import org.bukkit.ChatColor;
import org.bukkit.damage.DamageSource;
import org.bukkit.entity.Entity;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.PlayerDeathEvent;
import org.bukkit.inventory.ItemStack;

import java.util.concurrent.ThreadLocalRandom;

public final class PlayerDeathListener implements Listener {

    private final PlayerHeadsLitePlugin plugin;
    private final HeadFactory headFactory;

    public PlayerDeathListener(
            PlayerHeadsLitePlugin plugin,
            HeadFactory headFactory
    ) {
        this.plugin = plugin;
        this.headFactory = headFactory;
    }

    @EventHandler(priority = EventPriority.MONITOR)
    public void onPlayerDeath(PlayerDeathEvent event) {
        if (!plugin.getConfig().getBoolean("death-drop.enabled", true)) {
            return;
        }

        Player victim = event.getEntity();

        /*
         * In Spigot 1.21.1, PlayerDeathEvent inherits getDamageSource().
         * getCausingEntity() represents the entity ultimately responsible for
         * the damage, including the shooter of an indirect projectile.
         */
        DamageSource damageSource = event.getDamageSource();
        Entity killer = damageSource.getCausingEntity();

        if (killer == null || killer.getUniqueId().equals(victim.getUniqueId())) {
            return;
        }

        boolean killedByPlayer = killer instanceof Player;
        boolean killedByMob = killer instanceof LivingEntity && !(killer instanceof Player);

        if (!killedByPlayer && !killedByMob) {
            return;
        }

        if (killedByPlayer
                && !plugin.getConfig().getBoolean(
                        "death-drop.when-killed-by-player",
                        true
                )) {
            return;
        }

        if (killedByMob
                && !plugin.getConfig().getBoolean(
                        "death-drop.when-killed-by-mob",
                        true
                )) {
            return;
        }

        double chancePercent = Math.max(
                0.0D,
                Math.min(
                        100.0D,
                        plugin.getConfig().getDouble(
                                "death-drop.chance-percent",
                                100.0D
                        )
                )
        );

        if (chancePercent <= 0.0D) {
            return;
        }

        if (chancePercent < 100.0D
                && ThreadLocalRandom.current().nextDouble(100.0D) >= chancePercent) {
            return;
        }

        try {
            ItemStack head = headFactory.createHead(
                    victim.getPlayerProfile(),
                    victim.getName()
            );

            /*
             * Drop directly at the death location. This also makes the custom
             * head appear even on servers where keepInventory is enabled.
             */
            victim.getWorld().dropItemNaturally(victim.getLocation(), head);

            if (plugin.getConfig().getBoolean("death-drop.broadcast-drop", false)) {
                plugin.getServer().broadcastMessage(
                        ChatColor.GOLD
                                + victim.getName()
                                + " の頭がドロップしました。"
                );
            }
        } catch (RuntimeException exception) {
            plugin.getLogger().warning(
                    "Failed to create death head for "
                            + victim.getName()
                            + ": "
                            + exception.getMessage()
            );
        }
    }
}
