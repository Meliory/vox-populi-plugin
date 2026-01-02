package com.meliory.voxpopuli.packs.impl;

import com.meliory.voxpopuli.VoxPopuli;
import com.meliory.voxpopuli.packs.Pack;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

import java.util.List;

/**
 * Recibes 1 manzana dorada PERO pierdes tu arco y todas tus flechas
 */
public class GoldenAppleBowLossPack extends Pack {

    private final VoxPopuli plugin;

    public GoldenAppleBowLossPack(VoxPopuli plugin) {
        super(
            "golden_apple_bow_loss",
            "Recibes 1 manzana dorada",
            "Pierdes tu arco y todas tus flechas"
        );
        this.plugin = plugin;
    }

    @Override
    public void applyPositiveEffect(List<Player> players) {
        ItemStack goldenApple = new ItemStack(Material.GOLDEN_APPLE, 1);

        for (Player player : players) {
            var overflow = player.getInventory().addItem(goldenApple);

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
                if (item != null && (item.getType() == Material.BOW ||
                    item.getType() == Material.ARROW ||
                    item.getType() == Material.SPECTRAL_ARROW ||
                    item.getType() == Material.TIPPED_ARROW)) {
                    player.getInventory().setItem(i, null);
                }
            }
        }
    }
}
