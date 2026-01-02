package com.meliory.voxpopuli.packs.impl;

import com.meliory.voxpopuli.VoxPopuli;
import com.meliory.voxpopuli.packs.Pack;
import org.bukkit.Material;
import org.bukkit.entity.Blaze;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

import java.util.List;

/**
 * TE aparece un blaze donde estés pero se borran tus cubos de agua
 */
public class BlazeWaterBucketLossPack extends Pack {

    private final VoxPopuli plugin;

    public BlazeWaterBucketLossPack(VoxPopuli plugin) {
        super(
            "blaze_water_bucket_loss",
            "TE aparece un blaze donde estés",
            "Se borran tus cubos de agua"
        );
        this.plugin = plugin;
    }

    @Override
    public void applyPositiveEffect(List<Player> players) {
        for (Player player : players) {
            // Spawnear un Blaze en la ubicación del jugador
            player.getWorld().spawnEntity(player.getLocation(), EntityType.BLAZE);
        }
    }

    @Override
    public void applyNegativeEffect(List<Player> players) {
        for (Player player : players) {
            ItemStack[] contents = player.getInventory().getContents();

            for (int i = 0; i < contents.length; i++) {
                ItemStack item = contents[i];
                if (item != null && item.getType() == Material.WATER_BUCKET) {
                    player.getInventory().setItem(i, null);
                }
            }
        }
    }
}
