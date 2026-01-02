package com.meliory.voxpopuli.packs.impl;

import com.meliory.voxpopuli.VoxPopuli;
import com.meliory.voxpopuli.packs.Pack;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

import java.util.List;

/**
 * Recibes 64 flechas y 1 perla de ender PERO tu escudo se rompe
 */
public class ArrowsPearlShieldBreakPack extends Pack {

    private final VoxPopuli plugin;

    public ArrowsPearlShieldBreakPack(VoxPopuli plugin) {
        super(
            "arrows_pearl_shield_break",
            "Recibes 16 flechas y 1 ender pearl",
            "Pierdes tu escudo"
        );
        this.plugin = plugin;
    }

    @Override
    public void applyPositiveEffect(List<Player> players) {
        ItemStack arrows = new ItemStack(Material.ARROW, 16);
        ItemStack enderPearl = new ItemStack(Material.ENDER_PEARL, 1);

        for (Player player : players) {
            var overflowArrows = player.getInventory().addItem(arrows);
            var overflowPearl = player.getInventory().addItem(enderPearl);

            if (!overflowArrows.isEmpty()) {
                for (ItemStack drop : overflowArrows.values()) {
                    player.getWorld().dropItemNaturally(player.getLocation(), drop);
                }
            }

            if (!overflowPearl.isEmpty()) {
                for (ItemStack drop : overflowPearl.values()) {
                    player.getWorld().dropItemNaturally(player.getLocation(), drop);
                }
            }
        }
    }

    @Override
    public void applyNegativeEffect(List<Player> players) {
        for (Player player : players) {
            // Eliminar todos los escudos del inventario
            ItemStack[] contents = player.getInventory().getContents();
            for (int i = 0; i < contents.length; i++) {
                ItemStack item = contents[i];
                if (item != null && item.getType() == Material.SHIELD) {
                    player.getInventory().setItem(i, null);
                }
            }

            // También verificar offhand
            if (player.getInventory().getItemInOffHand().getType() == Material.SHIELD) {
                player.getInventory().setItemInOffHand(null);
            }
        }
    }
}
