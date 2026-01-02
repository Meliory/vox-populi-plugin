package com.meliory.voxpopuli.packs.impl;

import com.meliory.voxpopuli.VoxPopuli;
import com.meliory.voxpopuli.packs.Pack;
import com.meliory.voxpopuli.utils.AttributeHelper;
import org.bukkit.attribute.AttributeInstance;
import org.bukkit.entity.Player;

import java.util.List;

/**
 * Recibes 5 corazones de forma permanente pero se hace un clear de tu inventario
 */
public class Hearts5InventoryClearPack extends Pack {

    private final VoxPopuli plugin;

    public Hearts5InventoryClearPack(VoxPopuli plugin) {
        super(
            "hearts_5_inventory_clear",
            "Recibes 5 corazones de forma permanente",
            "Se hace un clear de tu inventario"
        );
        this.plugin = plugin;
    }

    @Override
    public void applyPositiveEffect(List<Player> players) {
        for (Player player : players) {
            AttributeInstance healthAttr = player.getAttribute(AttributeHelper.MAX_HEALTH);
            if (healthAttr != null) {
                double currentMax = healthAttr.getBaseValue();
                double newMax = currentMax + 10.0; // 5 corazones = 10 HP
                healthAttr.setBaseValue(newMax);

                // Curar al jugador
                player.setHealth(Math.min(player.getHealth() + 10.0, newMax));
            }
        }
    }

    @Override
    public void applyNegativeEffect(List<Player> players) {
        for (Player player : players) {
            player.getInventory().clear();
        }
    }
}
