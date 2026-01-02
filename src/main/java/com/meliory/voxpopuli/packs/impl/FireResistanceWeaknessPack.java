package com.meliory.voxpopuli.packs.impl;

import com.meliory.voxpopuli.VoxPopuli;
import com.meliory.voxpopuli.packs.Pack;
import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerBucketEmptyEvent;
import org.bukkit.event.player.PlayerBucketFillEvent;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;

import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;

/**
 * Recibes Fire Resistance permanente PERO no puedes usar cubos
 */
public class FireResistanceWeaknessPack extends Pack implements Listener {

    private final VoxPopuli plugin;
    private final Set<UUID> affectedPlayers;

    public FireResistanceWeaknessPack(VoxPopuli plugin) {
        super(
            "fire_resistance_no_buckets",
            "Recibes Fire Resistance permanente",
            "No puedes usar cubos"
        );
        this.plugin = plugin;
        this.affectedPlayers = new HashSet<>();
    }

    @Override
    public void applyPositiveEffect(List<Player> players) {
        PotionEffect fireResistance = new PotionEffect(
            PotionEffectType.FIRE_RESISTANCE,
            PotionEffect.INFINITE_DURATION,
            0,
            false,
            false
        );

        for (Player player : players) {
            plugin.getPermanentEffectsManager().addPermanentEffect(player, fireResistance);
        }
    }

    @Override
    public void applyNegativeEffect(List<Player> players) {
        for (Player player : players) {
            affectedPlayers.add(player.getUniqueId());

            // Eliminar todos los tipos de cubos del inventario
            org.bukkit.inventory.ItemStack[] contents = player.getInventory().getContents();

            for (int i = 0; i < contents.length; i++) {
                org.bukkit.inventory.ItemStack item = contents[i];
                if (item != null && isBucket(item.getType())) {
                    player.getInventory().setItem(i, null);
                }
            }
        }
    }

    private boolean isBucket(Material material) {
        return material == Material.BUCKET ||
               material == Material.WATER_BUCKET ||
               material == Material.LAVA_BUCKET ||
               material == Material.MILK_BUCKET ||
               material == Material.POWDER_SNOW_BUCKET ||
               material == Material.AXOLOTL_BUCKET ||
               material == Material.COD_BUCKET ||
               material == Material.PUFFERFISH_BUCKET ||
               material == Material.SALMON_BUCKET ||
               material == Material.TADPOLE_BUCKET ||
               material == Material.TROPICAL_FISH_BUCKET;
    }

    @EventHandler
    public void onBucketEmpty(PlayerBucketEmptyEvent event) {
        if (affectedPlayers.contains(event.getPlayer().getUniqueId())) {
            event.setCancelled(true);
            event.getPlayer().sendMessage(ChatColor.RED + "No puedes usar cubos!");
        }
    }

    @EventHandler
    public void onBucketFill(PlayerBucketFillEvent event) {
        if (affectedPlayers.contains(event.getPlayer().getUniqueId())) {
            event.setCancelled(true);
            event.getPlayer().sendMessage(ChatColor.RED + "No puedes usar cubos!");
        }
    }

    @Override
    public void cleanup(Player player) {
        plugin.getPermanentEffectsManager().removePermanentEffect(player, PotionEffectType.FIRE_RESISTANCE);
        affectedPlayers.remove(player.getUniqueId());
    }

    public boolean isPlayerAffected(UUID playerId) {
        return affectedPlayers.contains(playerId);
    }
}
