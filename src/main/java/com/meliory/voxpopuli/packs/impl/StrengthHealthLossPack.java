package com.meliory.voxpopuli.packs.impl;

import com.meliory.voxpopuli.VoxPopuli;
import com.meliory.voxpopuli.packs.Pack;
import org.bukkit.entity.Entity;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;

import java.util.List;

/**
 * Recibes Strength I permanente PERO todas las entidades reciben Wind Charged
 */
public class StrengthHealthLossPack extends Pack {

    private final VoxPopuli plugin;

    public StrengthHealthLossPack(VoxPopuli plugin) {
        super(
            "strength_wind_charged",
            "Recibes Strength I permanente",
            "Todas las entidades reciben Wind Charged"
        );
        this.plugin = plugin;
    }

    @Override
    public void applyPositiveEffect(List<Player> players) {
        PotionEffect strength = new PotionEffect(
            PotionEffectType.STRENGTH,
            PotionEffect.INFINITE_DURATION,
            0,
            false,
            false
        );

        for (Player player : players) {
            plugin.getPermanentEffectsManager().addPermanentEffect(player, strength);
        }
    }

    @Override
    public void applyNegativeEffect(List<Player> players) {
        PotionEffect windCharged = new PotionEffect(
            PotionEffectType.WIND_CHARGED,
            PotionEffect.INFINITE_DURATION,
            0,
            false,
            false
        );

        for (Player player : players) {
            // Aplicar Wind Charged a TODAS las entidades del mundo (@e)
            for (org.bukkit.World world : org.bukkit.Bukkit.getWorlds()) {
                for (Entity entity : world.getEntities()) {
                    if (entity instanceof LivingEntity) {
                        ((LivingEntity) entity).addPotionEffect(windCharged);
                    }
                }
            }
        }
    }

    @Override
    public void cleanup(Player player) {
        plugin.getPermanentEffectsManager().removePermanentEffect(player, PotionEffectType.STRENGTH);
    }
}
