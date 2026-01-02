package com.meliory.voxpopuli.packs.impl;

import com.meliory.voxpopuli.VoxPopuli;
import com.meliory.voxpopuli.packs.Pack;
import com.meliory.voxpopuli.utils.AttributeHelper;
import org.bukkit.attribute.AttributeInstance;
import org.bukkit.entity.Player;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.inventory.ItemStack;

import java.util.List;

/**
 * Tu armadura se encanta con unbreaking pero pierdes 1 corazón de forma permanente
 */
public class UnbreakingHealthLossPack extends Pack {

    private final VoxPopuli plugin;

    public UnbreakingHealthLossPack(VoxPopuli plugin) {
        super(
            "unbreaking_health_loss",
            "Tu armadura se encanta con unbreaking",
            "Pierdes 1 corazón de forma permanente"
        );
        this.plugin = plugin;
    }

    @Override
    public void applyPositiveEffect(List<Player> players) {
        for (Player player : players) {
            ItemStack[] armor = player.getInventory().getArmorContents();

            for (ItemStack piece : armor) {
                if (piece != null && piece.getType() != org.bukkit.Material.AIR) {
                    piece.addEnchantment(Enchantment.UNBREAKING, 3);
                }
            }

            player.getInventory().setArmorContents(armor);
        }
    }

    @Override
    public void applyNegativeEffect(List<Player> players) {
        for (Player player : players) {
            AttributeHelper.reduceHealth(player, 2.0); // 1 corazón = 2 HP
        }
    }
}
