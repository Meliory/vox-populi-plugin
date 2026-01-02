package com.meliory.voxpopuli.packs.impl;

import com.meliory.voxpopuli.VoxPopuli;
import com.meliory.voxpopuli.packs.Pack;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

import java.util.List;

/**
 * Recibes 2 bloques de diamante PERO pierdes todas las herramientas y armaduras de hierro
 */
public class DiamondBlocks2IronLossPack extends Pack {

    private final VoxPopuli plugin;

    public DiamondBlocks2IronLossPack(VoxPopuli plugin) {
        super(
            "diamond_blocks_2_iron_loss",
            "Recibes 2 bloques de diamante",
            "Pierdes todas las herramientas y armaduras de hierro"
        );
        this.plugin = plugin;
    }

    @Override
    public void applyPositiveEffect(List<Player> players) {
        ItemStack diamondBlocks = new ItemStack(Material.DIAMOND_BLOCK, 2);

        for (Player player : players) {
            var overflow = player.getInventory().addItem(diamondBlocks);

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
            // Eliminar herramientas y armaduras de hierro del inventario
            ItemStack[] contents = player.getInventory().getContents();

            for (int i = 0; i < contents.length; i++) {
                ItemStack item = contents[i];
                if (item != null && isIronToolOrArmor(item.getType())) {
                    player.getInventory().setItem(i, null);
                }
            }

            // También verificar armadura equipada
            ItemStack[] armor = player.getInventory().getArmorContents();
            for (int i = 0; i < armor.length; i++) {
                if (armor[i] != null && isIronToolOrArmor(armor[i].getType())) {
                    armor[i] = null;
                }
            }
            player.getInventory().setArmorContents(armor);
        }
    }

    private boolean isIronToolOrArmor(Material material) {
        return material == Material.IRON_HELMET ||
               material == Material.IRON_CHESTPLATE ||
               material == Material.IRON_LEGGINGS ||
               material == Material.IRON_BOOTS ||
               material == Material.IRON_SWORD ||
               material == Material.IRON_PICKAXE ||
               material == Material.IRON_AXE ||
               material == Material.IRON_SHOVEL ||
               material == Material.IRON_HOE;
    }
}
