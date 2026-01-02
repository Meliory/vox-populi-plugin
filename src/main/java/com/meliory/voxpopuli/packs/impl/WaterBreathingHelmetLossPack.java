package com.meliory.voxpopuli.packs.impl;

import com.meliory.voxpopuli.VoxPopuli;
import com.meliory.voxpopuli.packs.Pack;
import org.bukkit.entity.Player;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;

import java.util.List;

/**
 * Recibes Water Breathing permanente PERO pierdes tu casco
 */
public class WaterBreathingHelmetLossPack extends Pack {

    private final VoxPopuli plugin;

    public WaterBreathingHelmetLossPack(VoxPopuli plugin) {
        super(
            "water_breathing_helmet_loss",
            "Recibes Water Breathing permanente",
            "Pierdes tu casco"
        );
        this.plugin = plugin;
    }

    @Override
    public void applyPositiveEffect(List<Player> players) {
        PotionEffect waterBreathing = new PotionEffect(
            PotionEffectType.WATER_BREATHING,
            PotionEffect.INFINITE_DURATION,
            0,
            false,
            false
        );

        for (Player player : players) {
            plugin.getPermanentEffectsManager().addPermanentEffect(player, waterBreathing);
        }
    }

    @Override
    public void applyNegativeEffect(List<Player> players) {
        for (Player player : players) {
            player.getInventory().setHelmet(null);
        }
    }

    @Override
    public void cleanup(Player player) {
        plugin.getPermanentEffectsManager().removePermanentEffect(player, PotionEffectType.WATER_BREATHING);
    }
}
