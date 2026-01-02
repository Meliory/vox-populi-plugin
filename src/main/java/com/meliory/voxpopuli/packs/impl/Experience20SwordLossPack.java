package com.meliory.voxpopuli.packs.impl;

import com.meliory.voxpopuli.VoxPopuli;
import com.meliory.voxpopuli.packs.Pack;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

import java.util.List;

/**
 * Recibes 20 niveles de experiencia pero pierdes tu Espada
 */
public class Experience20SwordLossPack extends Pack {

    private final VoxPopuli plugin;

    public Experience20SwordLossPack(VoxPopuli plugin) {
        super(
            "experience_20_sword_loss",
            "Recibes 20 niveles de experiencia",
            "Pierdes tu Espada"
        );
        this.plugin = plugin;
    }

    @Override
    public void applyPositiveEffect(List<Player> players) {
        for (Player player : players) {
            player.giveExpLevels(20);
        }
    }

    @Override
    public void applyNegativeEffect(List<Player> players) {
        for (Player player : players) {
            // Romper solo la espada que está en la mano principal
            ItemStack mainHand = player.getInventory().getItemInMainHand();
            if (mainHand != null && isSword(mainHand.getType())) {
                player.getInventory().setItemInMainHand(null);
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
