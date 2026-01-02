package com.meliory.voxpopuli.packs.impl;

import com.meliory.voxpopuli.VoxPopuli;
import com.meliory.voxpopuli.packs.Pack;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

import java.util.List;

/**
 * Recibes 16 patatas envenenadas PERO pierdes tu escudo y toda tu comida
 */
public class PoisonPotatoShieldFoodLossPack extends Pack {

    private final VoxPopuli plugin;

    public PoisonPotatoShieldFoodLossPack(VoxPopuli plugin) {
        super(
            "poison_potato_shield_food_loss",
            "Recibes 1 patata venenosa",
            "Pierdes tu escudo y toda la comida"
        );
        this.plugin = plugin;
    }

    @Override
    public void applyPositiveEffect(List<Player> players) {
        ItemStack poisonPotatoes = new ItemStack(Material.POISONOUS_POTATO, 1);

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
                if (item != null && (item.getType() == Material.SHIELD || item.getType().isEdible())) {
                    player.getInventory().setItem(i, null);
                }
            }

            // También verificar offhand para el escudo
            if (player.getInventory().getItemInOffHand().getType() == Material.SHIELD) {
                player.getInventory().setItemInOffHand(null);
            }
        }
    }
}
