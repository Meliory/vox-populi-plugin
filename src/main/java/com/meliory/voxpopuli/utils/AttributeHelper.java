package com.meliory.voxpopuli.utils;

import org.bukkit.NamespacedKey;
import org.bukkit.Registry;
import org.bukkit.attribute.Attribute;
import org.bukkit.attribute.AttributeInstance;
import org.bukkit.entity.Player;

/**
 * Helper para acceder a atributos en Paper 1.21+
 */
public class AttributeHelper {

    public static final Attribute MAX_HEALTH = Registry.ATTRIBUTE.get(NamespacedKey.minecraft("max_health"));

    private AttributeHelper() {
        // Utility class
    }

    /**
     * Reduce la salud máxima y actual del jugador.
     * Si la salud actual es menor o igual que la cantidad a reducir, mata al jugador.
     *
     * @param player El jugador
     * @param healthToRemove Cantidad de HP a quitar (2 HP = 1 corazón)
     * @return true si el jugador murió, false si sobrevivió
     */
    public static boolean reduceHealth(Player player, double healthToRemove) {
        AttributeInstance healthAttr = player.getAttribute(MAX_HEALTH);
        if (healthAttr == null) return false;

        double currentHealth = player.getHealth();
        double currentMax = healthAttr.getBaseValue();

        // Si el jugador tiene menos vida de la que queremos quitar, muere
        if (currentHealth <= healthToRemove) {
            // Marcar que murió por el pueblo (se usará en el listener)
            player.setMetadata("vox_populi_death", new org.bukkit.metadata.FixedMetadataValue(
                org.bukkit.Bukkit.getPluginManager().getPlugin("VoxPopuli"), true
            ));

            // Matar al jugador
            player.setHealth(0.0);
            return true;
        }

        // Reducir salud máxima
        double newMax = Math.max(1.0, currentMax - healthToRemove);
        healthAttr.setBaseValue(newMax);

        // Reducir salud actual (quitar los corazones "rojos")
        double newHealth = Math.max(1.0, currentHealth - healthToRemove);
        // Asegurarse de que la nueva salud no exceda el nuevo máximo
        newHealth = Math.min(newHealth, newMax);
        player.setHealth(newHealth);

        return false;
    }
}
