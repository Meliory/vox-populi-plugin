package com.meliory.voxpopuli.packs.impl;

import com.meliory.voxpopuli.VoxPopuli;
import com.meliory.voxpopuli.packs.Pack;
import org.bukkit.entity.Player;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.inventory.ItemStack;

import java.util.List;

/**
 * Tu armadura se encanta con protección III pero tu armadura se encanta con curse of Binding
 */
public class ProtectionBindingPack extends Pack {

    private final VoxPopuli plugin;

    public ProtectionBindingPack(VoxPopuli plugin) {
        super(
            "protection_binding",
            "Tu armadura se encanta con protección III",
            "Tu armadura se encanta con curse of Binding"
        );
        this.plugin = plugin;
    }

    @Override
    public void applyPositiveEffect(List<Player> players) {
        for (Player player : players) {
            ItemStack[] armor = player.getInventory().getArmorContents();

            for (ItemStack piece : armor) {
                if (piece != null && piece.getType() != org.bukkit.Material.AIR) {
                    piece.addUnsafeEnchantment(Enchantment.PROTECTION, 3);
                }
            }

            player.getInventory().setArmorContents(armor);
        }
    }

    @Override
    public void applyNegativeEffect(List<Player> players) {
        for (Player player : players) {
            ItemStack[] armor = player.getInventory().getArmorContents();

            for (ItemStack piece : armor) {
                if (piece != null && piece.getType() != org.bukkit.Material.AIR) {
                    piece.addUnsafeEnchantment(Enchantment.BINDING_CURSE, 1);
                }
            }

            player.getInventory().setArmorContents(armor);
        }
    }
}
