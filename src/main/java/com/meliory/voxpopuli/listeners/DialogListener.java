package com.meliory.voxpopuli.listeners;

import com.meliory.voxpopuli.VoxPopuli;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerCommandPreprocessEvent;

/**
 * Listener para eventos de comandos de votacion
 * Maneja los votos ejecutados mediante comandos desde los dialogos
 */
public class DialogListener implements Listener {

    private final VoxPopuli plugin;

    public DialogListener(VoxPopuli plugin) {
        this.plugin = plugin;
    }

    /**
     * Intercepta comandos internos de decision
     * Los botones del dialogo ejecutan comandos que son capturados aqui
     */
    @EventHandler
    public void onCommandPreprocess(PlayerCommandPreprocessEvent event) {
        Player player = event.getPlayer();
        String message = event.getMessage().toLowerCase();

        // Verificar si es un comando interno de votacion
        if (message.startsWith("/voxpopuli:vote ") || message.startsWith("/vpvote ")) {
            event.setCancelled(true); // Cancelar el comando para que no se ejecute normalmente

            // Verificar si hay una votacion activa
            if (!plugin.getVotingManager().isVotingActive()) {
                return;
            }

            // Extraer la decision
            String[] parts = message.split(" ");
            if (parts.length >= 2) {
                String decision = parts[1];

                // El dialogo envia "true", "false", "1", o "0"
                boolean pressButton;

                if (decision.equals("true") || decision.equals("1")) {
                    pressButton = true;
                } else if (decision.equals("false") || decision.equals("0")) {
                    pressButton = false;
                } else {
                    return; // Valor invalido
                }

                plugin.getVotingManager().registerVote(player, pressButton);
            }
        }
    }
}
