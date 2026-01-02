package com.meliory.voxpopuli.packs.impl;

import com.meliory.voxpopuli.VoxPopuli;
import com.meliory.voxpopuli.packs.Pack;
import com.meliory.voxpopuli.utils.AttributeHelper;
import org.bukkit.attribute.AttributeInstance;
import org.bukkit.entity.Player;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;

import java.util.List;

/**
 * Recibes 2 corazones de forma permanente pero recibes de forma permanente Oozing
 */
public class Hearts2OozingPack extends Pack {

    private final VoxPopuli plugin;

    public Hearts2OozingPack(VoxPopuli plugin) {
        super(
            "hearts_2_oozing",
            "Recibes 2 corazones de forma permanente",
            "Recibes de forma permanente Oozing"
        );
        this.plugin = plugin;
    }

    @Override
    public void applyPositiveEffect(List<Player> players) {
        for (Player player : players) {
            AttributeInstance healthAttr = player.getAttribute(AttributeHelper.MAX_HEALTH);
            if (healthAttr != null) {
                double currentMax = healthAttr.getBaseValue();
                double newMax = currentMax + 4.0; // 2 corazones = 4 HP
                healthAttr.setBaseValue(newMax);

                // Curar al jugador
                player.setHealth(Math.min(player.getHealth() + 4.0, newMax));
            }
        }
    }

    @Override
    public void applyNegativeEffect(List<Player> players) {
        PotionEffect oozing = new PotionEffect(
            PotionEffectType.OOZING,
            PotionEffect.INFINITE_DURATION,
            0,
            false,
            false
        );

        for (Player player : players) {
            plugin.getPermanentEffectsManager().addPermanentEffect(player, oozing);
        }
    }

    @Override
    public void cleanup(Player player) {
        plugin.getPermanentEffectsManager().removePermanentEffect(player, PotionEffectType.OOZING);
    }
}
