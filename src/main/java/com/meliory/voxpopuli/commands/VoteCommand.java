package com.meliory.voxpopuli.commands;

import com.meliory.voxpopuli.VoxPopuli;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

/**
 * Comando interno para registrar decisiones desde los dialogos
 * No requiere permisos especiales ya que solo se ejecuta desde dialogos
 */
public class VoteCommand implements CommandExecutor {

    private final VoxPopuli plugin;

    public VoteCommand(VoxPopuli plugin) {
        this.plugin = plugin;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        // Solo jugadores pueden decidir
        if (!(sender instanceof Player)) {
            return true;
        }

        Player player = (Player) sender;

        // Verificar que hay una votacion activa
        if (!plugin.getVotingManager().isVotingActive()) {
            return true;
        }

        // Verificar argumentos
        if (args.length < 1) {
            return true;
        }

        String decision = args[0].toLowerCase();

        // Registrar la decision
        // El dialogo envia "true" o "false" como string desde el input booleano
        // O puede enviar "1" o "0" segun la implementacion de Minecraft
        boolean pressButton;

        if (decision.equals("true") || decision.equals("1")) {
            pressButton = true;
        } else if (decision.equals("false") || decision.equals("0")) {
            pressButton = false;
        } else {
            // Si no es un valor valido, ignorar
            return true;
        }

        plugin.getVotingManager().registerVote(player, pressButton);

        return true;
    }
}
