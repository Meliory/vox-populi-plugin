package com.meliory.voxpopuli.packs.impl;

import com.meliory.voxpopuli.VoxPopuli;
import com.meliory.voxpopuli.packs.Pack;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

import java.util.List;

/**
 * Recibes 4 bloques de oro PERO pierdes toda la experiencia
 */
public class GoldBlocks4ExperienceLossPack extends Pack {

    private final VoxPopuli plugin;

    public GoldBlocks4ExperienceLossPack(VoxPopuli plugin) {
        super(
            "gold_blocks_4_experience_loss",
            "Recibes 4 bloques de oro",
            "Pierdes toda la experiencia"
        );
        this.plugin = plugin;
    }

    @Override
    public void applyPositiveEffect(List<Player> players) {
        ItemStack goldBlocks = new ItemStack(Material.GOLD_BLOCK, 4);

        for (Player player : players) {
            var overflow = player.getInventory().addItem(goldBlocks);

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
            player.setExp(0);
        }
    }
}
