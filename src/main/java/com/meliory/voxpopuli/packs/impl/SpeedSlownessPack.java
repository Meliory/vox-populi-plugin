package com.meliory.voxpopuli.packs.impl;

import com.meliory.voxpopuli.VoxPopuli;
import com.meliory.voxpopuli.packs.Pack;
import org.bukkit.entity.Player;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.scheduler.BukkitTask;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * Recibes Speed I permanente PERO cada 2 minutos tienes 10 segundos de Slowness II
 */
public class SpeedSlownessPack extends Pack {

    private final VoxPopuli plugin;
    private final Map<UUID, BukkitTask> periodicTasks;

    public SpeedSlownessPack(VoxPopuli plugin) {
        super(
            "speed_slowness",
            "Recibes Speed I permanente",
            "Cada 2 minutos tienes 10 segundos de Slowness II"
        );
        this.plugin = plugin;
        this.periodicTasks = new HashMap<>();
    }

    @Override
    public void applyPositiveEffect(List<Player> players) {
        PotionEffect speed = new PotionEffect(
            PotionEffectType.SPEED,
            PotionEffect.INFINITE_DURATION,
            0, // Level I (0-indexed)
            false,
            false
        );

        for (Player player : players) {
            plugin.getPermanentEffectsManager().addPermanentEffect(player, speed);
        }
    }

    @Override
    public void applyNegativeEffect(List<Player> players) {
        for (Player player : players) {
            // Crear tarea periódica: cada 2 minutos (2400 ticks), aplicar Slowness II por 10 segundos (200 ticks)
            BukkitTask task = new BukkitRunnable() {
                @Override
                public void run() {
                    if (!player.isOnline()) {
                        cancel();
                        return;
                    }

                    PotionEffect slowness = new PotionEffect(
                        PotionEffectType.SLOWNESS,
                        200, // 10 segundos
                        1, // Level II
                        false,
                        true
                    );

                    player.addPotionEffect(slowness);
                }
            }.runTaskTimer(plugin, 2400L, 2400L); // Iniciar después de 2 min, repetir cada 2 min

            periodicTasks.put(player.getUniqueId(), task);
        }
    }

    @Override
    public void cleanup(Player player) {
        UUID playerId = player.getUniqueId();
        if (periodicTasks.containsKey(playerId)) {
            periodicTasks.get(playerId).cancel();
            periodicTasks.remove(playerId);
        }

        // Eliminar Speed permanente
        plugin.getPermanentEffectsManager().removePermanentEffect(player, PotionEffectType.SPEED);
    }
}
