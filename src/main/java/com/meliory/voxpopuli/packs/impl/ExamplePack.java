package com.meliory.voxpopuli.packs.impl;

import com.meliory.voxpopuli.VoxPopuli;
import com.meliory.voxpopuli.packs.Pack;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

import java.util.List;

/**
 * Pack de ejemplo obligatorio para el modo show
 * "Recibes 4 bloques de oro PERO pierdes todos tus niveles de experiencia"
 */
public class ExamplePack extends Pack {

    private final VoxPopuli plugin;

    public ExamplePack(VoxPopuli plugin) {
        super(
            "example",
            "Recibes 4 bloques de oro",
            "Pierdes todos tus niveles de experiencia"
        );
        this.plugin = plugin;
    }

    @Override
    public void applyPositiveEffect(List<Player> players) {
        ItemStack goldBlocks = new ItemStack(Material.GOLD_BLOCK, 4);

        for (Player player : players) {
            // Intentar añadir al inventario
            var overflow = player.getInventory().addItem(goldBlocks);

            // Si el inventario está lleno, dropear al suelo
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
            player.setLevel(0);
            player.setExp(0.0f);
        }
    }
}
