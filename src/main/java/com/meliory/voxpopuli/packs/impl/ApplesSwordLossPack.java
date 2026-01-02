package com.meliory.voxpopuli.packs.impl;

import com.meliory.voxpopuli.VoxPopuli;
import com.meliory.voxpopuli.packs.Pack;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

import java.util.List;

/**
 * Recibes 3 manzanas normales PERO pierdes todas tus espadas
 */
public class ApplesSwordLossPack extends Pack {

    private final VoxPopuli plugin;

    public ApplesSwordLossPack(VoxPopuli plugin) {
        super(
            "apples_sword_loss",
            "Recibes 3 manzanas normales",
            "Pierdes todas tus espadas"
        );
        this.plugin = plugin;
    }

    @Override
    public void applyPositiveEffect(List<Player> players) {
        ItemStack apples = new ItemStack(Material.APPLE, 3);

        for (Player player : players) {
            var overflow = player.getInventory().addItem(apples);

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
            // Eliminar TODAS las espadas del inventario
            ItemStack[] contents = player.getInventory().getContents();

            for (int i = 0; i < contents.length; i++) {
                ItemStack item = contents[i];
                if (item != null && isSword(item.getType())) {
                    player.getInventory().setItem(i, null);
                }
            }
        }
    }

    private boolean isSword(Material material) {
        return material == Material.WOODEN_SWORD ||
               material == Material.STONE_SWORD ||
               material == Material.IRON_SWORD ||
               material == Material.GOLDEN_SWORD ||
               material == Material.DIAMOND_SWORD ||
               material == Material.NETHERITE_SWORD ||
               material.name().equals("COPPER_SWORD");
    }
}
