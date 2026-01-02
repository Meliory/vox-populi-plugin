package com.meliory.voxpopuli.packs.impl;

import com.meliory.voxpopuli.VoxPopuli;
import com.meliory.voxpopuli.packs.Pack;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityRegainHealthEvent;
import org.bukkit.event.player.PlayerItemConsumeEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import org.bukkit.scheduler.BukkitTask;

import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

/**
 * Recibes 10 patatas PERO recibes Hunger permanente cuando estás por debajo de 5 corazones
 */
public class Potatoes10ConditionalHungerPack extends Pack implements Listener {

    private final VoxPopuli plugin;
    private final Set<UUID> affectedPlayers;
    private final Map<UUID, BukkitTask> monitorTasks;

    public Potatoes10ConditionalHungerPack(VoxPopuli plugin) {
        super(
            "potatoes_10_conditional_hunger",
            "Recibes 10 patatas",
            "Recibes Hunger permanente cuando estás por debajo de 5 corazones"
        );
        this.plugin = plugin;
        this.affectedPlayers = new HashSet<>();
        this.monitorTasks = new HashMap<>();
    }

    @Override
    public void applyPositiveEffect(List<Player> players) {
        ItemStack potatoes = new ItemStack(Material.POTATO, 10);

        for (Player player : players) {
            var overflow = player.getInventory().addItem(potatoes);

            if (!overflow.isEmpty()) {
                for (ItemStack drop : overflow.values()) {
                    player.getWorld().dropItemNaturally(player.getLocation(), drop);
                }
            }
        }
    }

    @Override
    public void applyNegativeEffect(List<Player> players) {
        for (Player player : players) {
            affectedPlayers.add(player.getUniqueId());

            // Monitorear la salud cada segundo (20 ticks)
            BukkitTask task = Bukkit.getScheduler().runTaskTimer(plugin, () -> {
                if (!player.isOnline()) {
                    return;
                }

                if (player.getHealth() < 10.0) { // Menos de 5 corazones
                    // Aplicar Hunger si no lo tiene
                    if (!player.hasPotionEffect(PotionEffectType.HUNGER)) {
                        player.addPotionEffect(new PotionEffect(
                            PotionEffectType.HUNGER,
                            PotionEffect.INFINITE_DURATION,
                            0,
                            false,
                            false
                        ));
                    }
                } else {
                    // Remover Hunger si lo tiene y está por encima de 5 corazones
                    if (player.hasPotionEffect(PotionEffectType.HUNGER)) {
                        player.removePotionEffect(PotionEffectType.HUNGER);
                    }
                }
            }, 0L, 20L);

            monitorTasks.put(player.getUniqueId(), task);
        }
    }

    @Override
    public void cleanup(Player player) {
        affectedPlayers.remove(player.getUniqueId());

        BukkitTask task = monitorTasks.remove(player.getUniqueId());
        if (task != null) {
            task.cancel();
        }

        // Remover el efecto de Hunger si lo tiene
        if (player.hasPotionEffect(PotionEffectType.HUNGER)) {
            player.removePotionEffect(PotionEffectType.HUNGER);
        }
    }
}
