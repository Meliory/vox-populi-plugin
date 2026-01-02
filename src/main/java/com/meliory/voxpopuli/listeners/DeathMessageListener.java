package com.meliory.voxpopuli.listeners;

import com.meliory.voxpopuli.VoxPopuli;
import net.kyori.adventure.text.Component;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.PlayerDeathEvent;

/**
 * Listener para personalizar mensajes de muerte del plugin
 */
public class DeathMessageListener implements Listener {

    private final VoxPopuli plugin;

    public DeathMessageListener(VoxPopuli plugin) {
        this.plugin = plugin;
    }

    @EventHandler(priority = EventPriority.HIGH)
    public void onPlayerDeath(PlayerDeathEvent event) {
        Player player = event.getEntity();

        // Verificar si el jugador murió por causa del pueblo (VoxPopuli)
        if (player.hasMetadata("vox_populi_death")) {
            // Cambiar el mensaje de muerte (texto blanco, estilo vanilla)
            event.deathMessage(Component.text(player.getName() + " murió por culpa del pueblo"));

            // Remover metadata
            player.removeMetadata("vox_populi_death", plugin);
        }
    }
}
