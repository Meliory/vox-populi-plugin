package com.meliory.voxpopuli.packs.impl;

import com.meliory.voxpopuli.VoxPopuli;
import com.meliory.voxpopuli.packs.Pack;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;

import java.util.List;

/**
 * Recibes Haste II permanente PERO todos tus picos se rompen
 */
public class HastePickaxeBreakPack extends Pack {

    private final VoxPopuli plugin;

    public HastePickaxeBreakPack(VoxPopuli plugin) {
        super(
            "haste_pickaxe_break",
            "Recibes Haste II permanente",
            "Tu pico actual se rompe"
        );
        this.plugin = plugin;
    }

    @Override
    public void applyPositiveEffect(List<Player> players) {
        PotionEffect haste = new PotionEffect(
            PotionEffectType.HASTE,
            PotionEffect.INFINITE_DURATION,
            1, // Level II
            false,
            false
        );

        for (Player player : players) {
            plugin.getPermanentEffectsManager().addPermanentEffect(player, haste);
        }
    }

    @Override
    public void applyNegativeEffect(List<Player> players) {
        for (Player player : players) {
            // Eliminar TODOS los picos del inventario
            ItemStack[] contents = player.getInventory().getContents();

            for (int i = 0; i < contents.length; i++) {
                ItemStack item = contents[i];
                if (item != null && isPickaxe(item.getType())) {
                    player.getInventory().setItem(i, null);
                }
            }
        }
    }

    private boolean isPickaxe(Material material) {
        return material == Material.WOODEN_PICKAXE ||
               material == Material.STONE_PICKAXE ||
               material == Material.IRON_PICKAXE ||
               material == Material.GOLDEN_PICKAXE ||
               material == Material.DIAMOND_PICKAXE ||
               material == Material.NETHERITE_PICKAXE ||
               material.name().equals("COPPER_PICKAXE");
    }

    @Override
    public void cleanup(Player player) {
        plugin.getPermanentEffectsManager().removePermanentEffect(player, PotionEffectType.HASTE);
    }
}
