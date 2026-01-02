package com.meliory.voxpopuli.packs.impl;

import com.meliory.voxpopuli.VoxPopuli;
import com.meliory.voxpopuli.packs.Pack;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.Player;

import java.util.List;
import java.util.Random;

/**
 * Te spawnea un mob aleatorio pero te spawnea un mob aleatorio
 */
public class RandomMobPack extends Pack {

    private final VoxPopuli plugin;
    private final Random random;

    // Lista de mobs hostiles comunes
    private static final EntityType[] HOSTILE_MOBS = {
        EntityType.ZOMBIE,
        EntityType.SKELETON,
        EntityType.CREEPER,
        EntityType.SPIDER,
        EntityType.ENDERMAN,
        EntityType.WITCH,
        EntityType.BLAZE,
        EntityType.WITHER_SKELETON,
        EntityType.PILLAGER,
        EntityType.VINDICATOR,
        EntityType.EVOKER,
        EntityType.VEX,
        EntityType.RAVAGER,
        EntityType.HOGLIN,
        EntityType.PIGLIN_BRUTE
    };

    public RandomMobPack(VoxPopuli plugin) {
        super(
            "random_mob",
            "Te spawnea un mob aleatorio",
            "Te spawnea un mob aleatorio"
        );
        this.plugin = plugin;
        this.random = new Random();
    }

    @Override
    public void applyPositiveEffect(List<Player> players) {
        for (Player player : players) {
            // Spawnear un mob aleatorio
            EntityType randomMob = HOSTILE_MOBS[random.nextInt(HOSTILE_MOBS.length)];
            player.getWorld().spawnEntity(player.getLocation(), randomMob);
        }
    }

    @Override
    public void applyNegativeEffect(List<Player> players) {
        for (Player player : players) {
            // Spawnear otro mob aleatorio
            EntityType randomMob = HOSTILE_MOBS[random.nextInt(HOSTILE_MOBS.length)];
            player.getWorld().spawnEntity(player.getLocation(), randomMob);
        }
    }
}
