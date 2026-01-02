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
 * Recibes armadura completa de diamante PERO pierdes 4 corazones permanentemente
 */
public class DiamondArmorHealthLossPack extends Pack {

    private final VoxPopuli plugin;

    public DiamondArmorHealthLossPack(VoxPopuli plugin) {
        super(
            "diamond_armor_health_loss",
            "Recibes armadura completa de diamante",
            "Pierdes 4 corazones permanentemente"
        );
        this.plugin = plugin;
    }

    @Override
    public void applyPositiveEffect(List<Player> players) {
        for (Player player : players) {
            ItemStack helmet = new ItemStack(Material.DIAMOND_HELMET);
            ItemStack chestplate = new ItemStack(Material.DIAMOND_CHESTPLATE);
            ItemStack leggings = new ItemStack(Material.DIAMOND_LEGGINGS);
            ItemStack boots = new ItemStack(Material.DIAMOND_BOOTS);

            // Intentar equipar, si hay algo, dropearlo
            dropIfOccupied(player, player.getInventory().getHelmet());
            dropIfOccupied(player, player.getInventory().getChestplate());
            dropIfOccupied(player, player.getInventory().getLeggings());
            dropIfOccupied(player, player.getInventory().getBoots());

            player.getInventory().setHelmet(helmet);
            player.getInventory().setChestplate(chestplate);
            player.getInventory().setLeggings(leggings);
            player.getInventory().setBoots(boots);
        }
    }

    private void dropIfOccupied(Player player, ItemStack item) {
        if (item != null && item.getType() != Material.AIR) {
            player.getWorld().dropItemNaturally(player.getLocation(), item);
        }
    }

    @Override
    public void applyNegativeEffect(List<Player> players) {
        for (Player player : players) {
            AttributeHelper.reduceHealth(player, 8.0); // 4 corazones = 8 HP
        }
    }
}
