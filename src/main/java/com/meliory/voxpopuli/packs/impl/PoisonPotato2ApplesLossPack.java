package com.meliory.voxpopuli.packs.impl;

import com.meliory.voxpopuli.VoxPopuli;
import com.meliory.voxpopuli.packs.Pack;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

import java.util.List;

/**
 * Recibes 2 patata venenosa PERO pierdes todas las manzanas
 */
public class PoisonPotato2ApplesLossPack extends Pack {

    private final VoxPopuli plugin;

    public PoisonPotato2ApplesLossPack(VoxPopuli plugin) {
        super(
            "poison_potato_2_apples_loss",
            "Recibes 2 patata venenosa",
            "Pierdes todas las manzanas"
        );
        this.plugin = plugin;
    }

    @Override
    public void applyPositiveEffect(List<Player> players) {
        ItemStack poisonPotatoes = new ItemStack(Material.POISONOUS_POTATO, 2);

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
                if (item != null && (item.getType() == Material.APPLE ||
                                     item.getType() == Material.GOLDEN_APPLE ||
                                     item.getType() == Material.ENCHANTED_GOLDEN_APPLE)) {
                    player.getInventory().setItem(i, null);
                }
            }
        }
    }
}
