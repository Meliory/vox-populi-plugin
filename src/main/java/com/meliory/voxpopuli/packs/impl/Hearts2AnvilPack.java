package com.meliory.voxpopuli.packs.impl;

import com.meliory.voxpopuli.VoxPopuli;
import com.meliory.voxpopuli.packs.Pack;
import com.meliory.voxpopuli.utils.AttributeHelper;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.attribute.AttributeInstance;
import org.bukkit.entity.FallingBlock;
import org.bukkit.entity.Player;
import org.bukkit.scheduler.BukkitTask;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * Recibes 2 corazones de forma permanente pero cae un yunque encima de ti cada 20 minutos
 */
public class Hearts2AnvilPack extends Pack {

    private final VoxPopuli plugin;
    private final Map<UUID, BukkitTask> periodicTasks;

    public Hearts2AnvilPack(VoxPopuli plugin) {
        super(
            "hearts_2_anvil",
            "Recibes 2 corazones de forma permanente",
            "Cae un yunque encima de ti cada 20 minutos"
        );
        this.plugin = plugin;
        this.periodicTasks = new HashMap<>();
    }

    @Override
    public void applyPositiveEffect(List<Player> players) {
        for (Player player : players) {
            AttributeInstance healthAttr = player.getAttribute(AttributeHelper.MAX_HEALTH);
            if (healthAttr != null) {
                double currentMax = healthAttr.getBaseValue();
                double newMax = currentMax + 4.0; // 2 corazones = 4 HP
                healthAttr.setBaseValue(newMax);

                // Curar al jugador
                player.setHealth(Math.min(player.getHealth() + 4.0, newMax));
            }
        }
    }

    @Override
    public void applyNegativeEffect(List<Player> players) {
        for (Player player : players) {
            // Crear tarea periódica que hace caer un yunque: primero a los 10 segundos, luego cada 20 minutos
            BukkitTask task = Bukkit.getScheduler().runTaskTimer(plugin, () -> {
                if (player.isOnline()) {
                    Location playerLoc = player.getLocation();
                    Location anvilLoc = playerLoc.clone().add(0, 10, 0); // 10 bloques arriba

                    FallingBlock fallingAnvil = player.getWorld().spawnFallingBlock(anvilLoc, Material.ANVIL.createBlockData());
                    fallingAnvil.setDropItem(false);
                }
            }, 200L, 24000L); // 200 ticks = 10 segundos inicial, luego cada 24000 ticks = 20 minutos

            periodicTasks.put(player.getUniqueId(), task);
        }
    }

    @Override
    public void cleanup(Player player) {
        BukkitTask task = periodicTasks.remove(player.getUniqueId());
        if (task != null) {
            task.cancel();
        }
    }
}
