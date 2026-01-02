package com.meliory.voxpopuli.packs.impl;

import com.meliory.voxpopuli.VoxPopuli;
import com.meliory.voxpopuli.packs.Pack;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import org.bukkit.scheduler.BukkitTask;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * Recibes Slow Falling permanente PERO recibes 10 segundos de nausea cada 3 minutos
 */
public class SlowFallingNauseaPack extends Pack {

    private final VoxPopuli plugin;
    private final Map<UUID, BukkitTask> periodicTasks;

    public SlowFallingNauseaPack(VoxPopuli plugin) {
        super(
            "slow_falling_nausea",
            "Recibes Slow Falling permanente",
            "Recibes 10 segundos de nausea cada 3 minutos"
        );
        this.plugin = plugin;
        this.periodicTasks = new HashMap<>();
    }

    @Override
    public void applyPositiveEffect(List<Player> players) {
        PotionEffect slowFalling = new PotionEffect(
            PotionEffectType.SLOW_FALLING,
            PotionEffect.INFINITE_DURATION,
            0,
            false,
            false
        );

        for (Player player : players) {
            plugin.getPermanentEffectsManager().addPermanentEffect(player, slowFalling);
        }
    }

    @Override
    public void applyNegativeEffect(List<Player> players) {
        for (Player player : players) {
            // Crear tarea periódica que aplica Nausea 100 por 10 segundos cada 3 minutos
            BukkitTask task = Bukkit.getScheduler().runTaskTimer(plugin, () -> {
                if (player.isOnline()) {
                    player.addPotionEffect(new PotionEffect(
                        PotionEffectType.NAUSEA,
                        200, // 10 segundos = 200 ticks
                        99, // Level 100 (0-indexed, so 99)
                        false,
                        true
                    ));
                }
            }, 0L, 3600L); // 0 delay inicial, 3600 ticks = 3 minutos

            periodicTasks.put(player.getUniqueId(), task);
        }
    }

    @Override
    public void cleanup(Player player) {
        plugin.getPermanentEffectsManager().removePermanentEffect(player, PotionEffectType.SLOW_FALLING);

        BukkitTask task = periodicTasks.remove(player.getUniqueId());
        if (task != null) {
            task.cancel();
        }
    }
}
