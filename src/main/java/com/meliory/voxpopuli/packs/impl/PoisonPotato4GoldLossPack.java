package com.meliory.voxpopuli.packs.impl;

import com.meliory.voxpopuli.VoxPopuli;
import com.meliory.voxpopuli.packs.Pack;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

import java.util.List;

/**
 * Recibes 4 patatas venenosas PERO Pierdes todo el oro que tienes
 */
public class PoisonPotato4GoldLossPack extends Pack {

    private final VoxPopuli plugin;

    public PoisonPotato4GoldLossPack(VoxPopuli plugin) {
        super(
            "poison_potato_4_gold_loss",
            "Recibes 4 patatas venenosas",
            "Pierdes todo el oro que tienes"
        );
        this.plugin = plugin;
    }

    @Override
    public void applyPositiveEffect(List<Player> players) {
        ItemStack poisonPotatoes = new ItemStack(Material.POISONOUS_POTATO, 4);

        for (Player player : players) {
            var overflow = player.getInventory().addItem(poisonPotatoes);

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
            ItemStack[] contents = player.getInventory().getContents();

            for (int i = 0; i < contents.length; i++) {
                ItemStack item = contents[i];
                if (item != null && isGold(item.getType())) {
                    player.getInventory().setItem(i, null);
                }
            }

            // También verificar armadura de oro
            ItemStack[] armor = player.getInventory().getArmorContents();
            for (int i = 0; i < armor.length; i++) {
                if (armor[i] != null && isGold(armor[i].getType())) {
                    armor[i] = null;
                }
            }
            player.getInventory().setArmorContents(armor);
        }
    }

    private boolean isGold(Material material) {
        return material == Material.GOLD_INGOT ||
               material == Material.GOLD_BLOCK ||
               material == Material.GOLD_NUGGET ||
               material == Material.RAW_GOLD ||
               material == Material.RAW_GOLD_BLOCK ||
               material == Material.GOLDEN_HELMET ||
               material == Material.GOLDEN_CHESTPLATE ||
               material == Material.GOLDEN_LEGGINGS ||
               material == Material.GOLDEN_BOOTS ||
               material == Material.GOLDEN_SWORD ||
               material == Material.GOLDEN_PICKAXE ||
               material == Material.GOLDEN_AXE ||
               material == Material.GOLDEN_SHOVEL ||
               material == Material.GOLDEN_HOE ||
               material == Material.GOLDEN_APPLE ||
               material == Material.ENCHANTED_GOLDEN_APPLE ||
               material == Material.GOLDEN_CARROT ||
               material == Material.GOLD_ORE ||
               material == Material.DEEPSLATE_GOLD_ORE ||
               material == Material.NETHER_GOLD_ORE;
    }
}
