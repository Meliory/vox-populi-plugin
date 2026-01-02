package com.meliory.voxpopuli.packs.impl;

import com.meliory.voxpopuli.VoxPopuli;
import com.meliory.voxpopuli.packs.Pack;
import org.bukkit.entity.Player;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;

import java.util.List;

/**
 * Recibes Saturation permanente PERO también Weakness II permanente
 */
public class SaturationWeaknessPack extends Pack {

    private final VoxPopuli plugin;

    public SaturationWeaknessPack(VoxPopuli plugin) {
        super(
            "saturation_weakness",
            "Recibes Saturation permanente",
            "Recibes Weakness I permanente"
        );
        this.plugin = plugin;
    }

    @Override
    public void applyPositiveEffect(List<Player> players) {
        PotionEffect saturation = new PotionEffect(
            PotionEffectType.SATURATION,
            PotionEffect.INFINITE_DURATION,
            0,
            false,
            false
        );

        for (Player player : players) {
            plugin.getPermanentEffectsManager().addPermanentEffect(player, saturation);
        }
    }

    @Override
    public void applyNegativeEffect(List<Player> players) {
        PotionEffect weakness = new PotionEffect(
            PotionEffectType.WEAKNESS,
            PotionEffect.INFINITE_DURATION,
            0, // Level I
            false,
            false
        );

        for (Player player : players) {
            plugin.getPermanentEffectsManager().addPermanentEffect(player, weakness);
        }
    }

    @Override
    public void cleanup(Player player) {
        plugin.getPermanentEffectsManager().removePermanentEffect(player, PotionEffectType.SATURATION);
        plugin.getPermanentEffectsManager().removePermanentEffect(player, PotionEffectType.WEAKNESS);
    }
}
