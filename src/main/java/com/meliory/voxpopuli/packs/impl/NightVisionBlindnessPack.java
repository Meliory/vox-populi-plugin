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
import java.util.Random;
import java.util.UUID;

/**
 * Recibes Night Vision permanente PERO recibes 5 segundos de blindness de forma aleatoria cada 3 a 5 minutos
 */
public class NightVisionBlindnessPack extends Pack {

    private final VoxPopuli plugin;
    private final Map<UUID, BukkitTask> periodicTasks;
    private final Random random;

    public NightVisionBlindnessPack(VoxPopuli plugin) {
        super(
            "night_vision_blindness",
            "Recibes Night Vision permanente",
            "Recibes 5 segundos de blindness de forma aleatoria"
        );
        this.plugin = plugin;
        this.periodicTasks = new HashMap<>();
        this.random = new Random();
    }

    @Override
    public void applyPositiveEffect(List<Player> players) {
        PotionEffect nightVision = new PotionEffect(
            PotionEffectType.NIGHT_VISION,
            PotionEffect.INFINITE_DURATION,
            0,
            false,
            false
        );

        for (Player player : players) {
            plugin.getPermanentEffectsManager().addPermanentEffect(player, nightVision);
        }
    }

    @Override
    public void applyNegativeEffect(List<Player> players) {
        for (Player player : players) {
            scheduleNextBlindness(player);
        }
    }

    private void scheduleNextBlindness(Player player) {
        // Tiempo aleatorio entre 3 y 5 minutos (3600-6000 ticks)
        long delay = 3600L + random.nextInt(2401); // 3600 + 0-2400 = 3600-6000

        BukkitTask task = Bukkit.getScheduler().runTaskLater(plugin, () -> {
            if (player.isOnline()) {
                player.addPotionEffect(new PotionEffect(
                    PotionEffectType.BLINDNESS,
                    100, // 5 segundos = 100 ticks
                    0,
                    false,
                    true
                ));

                // Programar el siguiente
                scheduleNextBlindness(player);
            }
        }, delay);

        periodicTasks.put(player.getUniqueId(), task);
    }

    @Override
    public void cleanup(Player player) {
        plugin.getPermanentEffectsManager().removePermanentEffect(player, PotionEffectType.NIGHT_VISION);

        BukkitTask task = periodicTasks.remove(player.getUniqueId());
        if (task != null) {
            task.cancel();
        }
    }
}
