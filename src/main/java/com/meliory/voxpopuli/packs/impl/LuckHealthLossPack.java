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
 * Recibes Luck permanente PERO pierdes 1 corazón permanentemente
 */
public class LuckHealthLossPack extends Pack {

    private final VoxPopuli plugin;

    public LuckHealthLossPack(VoxPopuli plugin) {
        super(
            "luck_health_loss",
            "Recibes Luck permanente",
            "Pierdes 1 corazón permanentemente"
        );
        this.plugin = plugin;
    }

    @Override
    public void applyPositiveEffect(List<Player> players) {
        PotionEffect luck = new PotionEffect(
            PotionEffectType.LUCK,
            PotionEffect.INFINITE_DURATION,
            0,
            false,
            false
        );

        for (Player player : players) {
            plugin.getPermanentEffectsManager().addPermanentEffect(player, luck);
        }
    }

    @Override
    public void applyNegativeEffect(List<Player> players) {
        for (Player player : players) {
            AttributeHelper.reduceHealth(player, 2.0); // 1 corazón = 2 HP
        }
    }

    @Override
    public void cleanup(Player player) {
        plugin.getPermanentEffectsManager().removePermanentEffect(player, PotionEffectType.LUCK);
    }
}
