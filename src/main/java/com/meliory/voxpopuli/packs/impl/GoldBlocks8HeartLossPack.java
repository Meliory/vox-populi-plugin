package com.meliory.voxpopuli.packs.impl;

import com.meliory.voxpopuli.VoxPopuli;
import com.meliory.voxpopuli.packs.Pack;
import com.meliory.voxpopuli.utils.AttributeHelper;
import org.bukkit.Material;
import org.bukkit.attribute.AttributeInstance;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

import java.util.List;

/**
 * Recibes 8 bloques de oro PERO pierdes 1 corazón permanente
 */
public class GoldBlocks8HeartLossPack extends Pack {

    private final VoxPopuli plugin;

    public GoldBlocks8HeartLossPack(VoxPopuli plugin) {
        super(
            "gold_blocks_8_heart_loss",
            "Recibes 8 bloques de oro",
            "Pierdes 1 corazón permanente"
        );
        this.plugin = plugin;
    }

    @Override
    public void applyPositiveEffect(List<Player> players) {
        ItemStack goldBlocks = new ItemStack(Material.GOLD_BLOCK, 8);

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
            AttributeHelper.reduceHealth(player, 2.0); // 1 corazón = 2 HP
        }
    }
}
