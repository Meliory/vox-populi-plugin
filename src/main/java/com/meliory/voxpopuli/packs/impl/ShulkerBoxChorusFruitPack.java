package com.meliory.voxpopuli.packs.impl;

import com.meliory.voxpopuli.VoxPopuli;
import com.meliory.voxpopuli.packs.Pack;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

import java.util.List;

/**
 * Recibes 1 shulker pero tu comida se cambia por chorus fruits
 */
public class ShulkerBoxChorusFruitPack extends Pack {

    private final VoxPopuli plugin;

    public ShulkerBoxChorusFruitPack(VoxPopuli plugin) {
        super(
            "shulker_box_chorus_fruit",
            "Recibes 1 shulker",
            "Tu comida se cambia por chorus fruits"
        );
        this.plugin = plugin;
    }

    @Override
    public void applyPositiveEffect(List<Player> players) {
        ItemStack shulkerBox = new ItemStack(Material.SHULKER_BOX, 1);

        for (Player player : players) {
            var overflow = player.getInventory().addItem(shulkerBox);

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
            ItemStack[] contents = player.getInventory().getContents();

            for (int i = 0; i < contents.length; i++) {
                ItemStack item = contents[i];
                if (item != null && item.getType().isEdible()) {
                    // Reemplazar comida con chorus fruit (misma cantidad)
                    int amount = item.getAmount();
                    player.getInventory().setItem(i, new ItemStack(Material.CHORUS_FRUIT, amount));
                }
            }
        }
    }
}
