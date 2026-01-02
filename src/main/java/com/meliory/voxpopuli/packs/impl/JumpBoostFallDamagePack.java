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
 * Recibes Jump Boost II permanente PERO Levitation I durante 3 segundos cada 5 minutos
 */
public class JumpBoostFallDamagePack extends Pack {

    private final VoxPopuli plugin;
    private final Map<UUID, BukkitTask> periodicTasks;

    public JumpBoostFallDamagePack(VoxPopuli plugin) {
        super(
            "jump_boost_levitation",
            "Recibes Jump Boost II permanente",
            "Levitation I durante 3 segundos cada 5 minutos"
        );
        this.plugin = plugin;
        this.periodicTasks = new HashMap<>();
    }

    @Override
    public void applyPositiveEffect(List<Player> players) {
        PotionEffect jumpBoost = new PotionEffect(
            PotionEffectType.JUMP_BOOST,
            PotionEffect.INFINITE_DURATION,
            1, // Level II
            false,
            false
        );

        for (Player player : players) {
            plugin.getPermanentEffectsManager().addPermanentEffect(player, jumpBoost);
        }
    }

    @Override
    public void applyNegativeEffect(List<Player> players) {
        for (Player player : players) {
            // Crear tarea periódica que aplica Levitation I por 3 segundos cada 5 minutos
            BukkitTask task = Bukkit.getScheduler().runTaskTimer(plugin, () -> {
                if (player.isOnline()) {
                    player.addPotionEffect(new PotionEffect(
                        PotionEffectType.LEVITATION,
                        60, // 3 segundos = 60 ticks
                        0, // Level I
                        false,
                        true
                    ));
                }
            }, 0L, 6000L); // 0 delay inicial, 6000 ticks = 5 minutos

            periodicTasks.put(player.getUniqueId(), task);
        }
    }

    @Override
    public void cleanup(Player player) {
        plugin.getPermanentEffectsManager().removePermanentEffect(player, PotionEffectType.JUMP_BOOST);

        BukkitTask task = periodicTasks.remove(player.getUniqueId());
        if (task != null) {
            task.cancel();
        }
    }
}
