package com.meliory.voxpopuli.managers;

import com.meliory.voxpopuli.VoxPopuli;
import com.meliory.voxpopuli.packs.Pack;
import com.meliory.voxpopuli.utils.SilentConsoleSender;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.minimessage.MiniMessage;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.scheduler.BukkitTask;

import java.util.*;

/**
 * Gestor del sistema "Pulsarias el boton"
 * Maneja el proceso completo: dialogo, decisiones, conteo y aplicacion de efectos
 */
public class VotingManager {

    private final VoxPopuli plugin;
    private final MiniMessage miniMessage;

    // Estado de la votacion actual
    private boolean votingActive;
    private Pack currentPack;
    private Map<UUID, Boolean> votes; // UUID del jugador -> true (pulsa) / false (no pulsa) / null (sin respuesta)
    private BukkitTask votingTask;
    private boolean exampleMode; // Modo demostración - no aplica efectos

    public VotingManager(VoxPopuli plugin) {
        this.plugin = plugin;
        this.miniMessage = MiniMessage.miniMessage();
        this.votingActive = false;
        this.votes = new HashMap<>();
        this.exampleMode = false;
    }

    /**
     * Inicia una nueva votacion
     */
    public void startVoting() {
        startVoting(false);
    }

    /**
     * Inicia una nueva votacion
     * @param isExample true si es modo demostración (no aplica efectos)
     */
    public void startVoting(boolean isExample) {
        if (votingActive) {
            return;
        }

        this.exampleMode = isExample;

        // Obtener un pack aleatorio del registro
        // Si es modo ejemplo, usar el pack de ejemplo obligatorio
        if (isExample) {
            this.currentPack = plugin.getPackRegistry().getExamplePack();
        } else {
            // Verificar si quedan packs disponibles
            if (plugin.getPackRegistry().getAvailablePacksCount() == 0) {
                Bukkit.broadcast(miniMessage.deserialize("<bold><yellow>¡TODOS LOS PACKS HAN SIDO USADOS!</yellow></bold>"));
                Bukkit.broadcast(miniMessage.deserialize("<gray>No hay más packs disponibles para esta sesión.</gray>"));
                Bukkit.broadcast(miniMessage.deserialize("<gray>Usa <gold>/vox-populi reset</gold> para reiniciar los packs.</gray>"));
                return;
            }
            this.currentPack = plugin.getPackRegistry().getRandomPack();
        }

        // Inicializar votos
        votes.clear();
        for (Player player : Bukkit.getOnlinePlayers()) {
            votes.put(player.getUniqueId(), null); // null = sin respuesta
        }

        votingActive = true;

        // Mostrar dialogo a todos los jugadores
        showDialogToAllPlayers();

        // Programar el fin de la votacion
        int votingTime = plugin.getConfig().getInt("voting-time", 30);
        votingTask = Bukkit.getScheduler().runTaskLater(plugin, this::endVoting, votingTime * 20L);
    }

    /**
     * Muestra el dialogo de votacion a todos los jugadores conectados
     */
    private void showDialogToAllPlayers() {
        for (Player player : Bukkit.getOnlinePlayers()) {
            showDialogToPlayer(player);
        }
    }

    /**
     * Muestra el dialogo de votacion a un jugador especifico
     * Usa el comando /dialog show con dos botones de accion
     */
    private void showDialogToPlayer(Player player) {
        String dialogJson = createDialogJson();

        // Ejecutar el comando desde un sender silencioso para evitar mensajes de feedback
        Bukkit.dispatchCommand(
            new SilentConsoleSender(),
            String.format("dialog show %s %s", player.getName(), dialogJson)
        );
    }

    /**
     * Crea el JSON del dialogo con dos botones de accion
     * Formato minimalista basado en la estructura exacta de Minecraft
     */
    private String createDialogJson() {
        // Obtener textos del pack
        String positiveText = currentPack.getPositiveText();
        String negativeText = currentPack.getNegativeText();

        // Obtener textos de configuración
        String title = plugin.getConfig().getString("messages.dialog_title", "¿Pulsarías el botón...?");
        String separator = plugin.getConfig().getString("messages.dialog_separator", "Pero");
        String buttonPress = plugin.getConfig().getString("messages.dialog_button_press", "PULSAR BOTÓN");
        String buttonNoPress = plugin.getConfig().getString("messages.dialog_button_no_press", "NO PULSAR");

        // Formato SNBT minimo - orden de campos importante
        return String.format(
            "{" +
            "type:\"minecraft:multi_action\"," +
            "body:[" +
                "{type:\"minecraft:plain_message\",contents:{text:\"%s\",color:\"green\"}}," +
                "{type:\"minecraft:plain_message\",contents:{text:\"%s\",color:\"gold\"}}," +
                "{type:\"minecraft:plain_message\",contents:{text:\"%s\",color:\"red\"}}" +
            "]," +
            "inputs:[]," +
            "can_close_with_escape:0b," +
            "pause:1b," +
            "after_action:\"close\"," +
            "columns:2," +
            "title:{text:\"%s\"}," +
            "actions:[" +
                "{label:\"%s\",action:{type:\"minecraft:run_command\",command:\"vpvote true\"}}," +
                "{label:\"%s\",action:{type:\"minecraft:run_command\",command:\"vpvote false\"}}" +
            "]" +
            "}",
            escapeJsonString(positiveText),
            escapeJsonString(separator),
            escapeJsonString(negativeText),
            escapeJsonString(title),
            escapeJsonString(buttonPress),
            escapeJsonString(buttonNoPress)
        );
    }

    /**
     * Escapa caracteres especiales para JSON/SNBT
     */
    private String escapeJsonString(String str) {
        return str.replace("\\", "\\\\")
                  .replace("\"", "\\\"")
                  .replace("\n", "\\n")
                  .replace("\r", "\\r")
                  .replace("\t", "\\t");
    }

    /**
     * Registra la decision de un jugador
     * @param player El jugador que decide
     * @param pressButton true si pulsa el boton, false si no
     */
    public void registerVote(Player player, boolean pressButton) {
        if (!votingActive) {
            return;
        }

        if (votes.containsKey(player.getUniqueId())) {
            votes.put(player.getUniqueId(), pressButton);

            // Obtener mensaje de configuración
            String messageKey = pressButton ? "vote_registered_press" : "vote_registered_no_press";
            Component message = plugin.getMessagesConfig().getMessage(messageKey);

            // Enviar mensaje usando MiniMessage
            player.sendMessage(message);

            // Verificar si todos han votado
            checkIfAllVoted();
        }
    }

    /**
     * Verifica si todos los jugadores han respondido
     * Si es asi, termina la votacion anticipadamente
     */
    private void checkIfAllVoted() {
        boolean allVoted = votes.values().stream().noneMatch(vote -> vote == null);

        if (allVoted) {
            if (votingTask != null) {
                votingTask.cancel();
            }
            endVoting();
        }
    }

    /**
     * Finaliza la votacion, cuenta las decisiones y aplica efectos
     */
    public void endVoting() {
        if (!votingActive) {
            return;
        }

        votingActive = false;

        // Contar decisiones
        int pressCount = 0;
        int noPressCount = 0;

        List<String> pressedButton = new ArrayList<>();
        List<String> didNotPress = new ArrayList<>();

        for (Map.Entry<UUID, Boolean> entry : votes.entrySet()) {
            Player player = Bukkit.getPlayer(entry.getKey());
            if (player == null) continue;

            String playerName = player.getName();
            Boolean decision = entry.getValue();

            // Si no respondio, se cuenta como "pulsa" (segun los requisitos)
            if (decision == null || decision) {
                pressCount++;
                pressedButton.add(playerName);
            } else {
                noPressCount++;
                didNotPress.add(playerName);
            }
        }

        // Determinar resultado
        boolean buttonPressed = pressCount > noPressCount;

        // Mostrar resultados de forma compacta
        Bukkit.broadcast(Component.text(""));
        Bukkit.broadcast(plugin.getMessagesConfig().getMessage("results_header"));

        // Jugadores que pulsaron - Todo en una línea
        if (!pressedButton.isEmpty()) {
            Bukkit.broadcast(plugin.getMessagesConfig().getMessage("results_pressed",
                Placeholder.unparsed("count", String.valueOf(pressCount)),
                Placeholder.unparsed("players", String.join(", ", pressedButton))
            ));
        } else {
            Bukkit.broadcast(plugin.getMessagesConfig().getMessage("results_pressed_none",
                Placeholder.unparsed("count", String.valueOf(pressCount))
            ));
        }

        // Jugadores que NO pulsaron - Todo en una línea
        if (!didNotPress.isEmpty()) {
            Bukkit.broadcast(plugin.getMessagesConfig().getMessage("results_not_pressed",
                Placeholder.unparsed("count", String.valueOf(noPressCount)),
                Placeholder.unparsed("players", String.join(", ", didNotPress))
            ));
        } else {
            Bukkit.broadcast(plugin.getMessagesConfig().getMessage("results_not_pressed_none",
                Placeholder.unparsed("count", String.valueOf(noPressCount))
            ));
        }

        Bukkit.broadcast(Component.text(""));

        // Mostrar resultado final y aplicar efectos
        if (buttonPressed) {
            Bukkit.broadcast(plugin.getMessagesConfig().getMessage("results_button_pressed"));

            // Efectos en una sola línea compacta
            Bukkit.broadcast(plugin.getMessagesConfig().getMessage("results_effects",
                Placeholder.unparsed("positive", currentPack.getPositiveText()),
                Placeholder.unparsed("negative", currentPack.getNegativeText())
            ));
            Bukkit.broadcast(Component.text(""));

            // Aplicar ambos efectos SOLO si NO es modo ejemplo
            if (!exampleMode) {
                List<Player> onlinePlayers = new ArrayList<>(Bukkit.getOnlinePlayers());
                currentPack.applyPositiveEffect(onlinePlayers);
                currentPack.applyNegativeEffect(onlinePlayers);
            } else {
                Bukkit.broadcast(miniMessage.deserialize("<bold><yellow>[MODO DEMOSTRACIÓN]</yellow></bold> <gray>Los efectos no se han aplicado.</gray>"));
            }
        } else {
            Bukkit.broadcast(plugin.getMessagesConfig().getMessage("results_button_not_pressed"));
            Bukkit.broadcast(plugin.getMessagesConfig().getMessage("results_no_effects"));
            Bukkit.broadcast(Component.text(""));
        }

        // Reiniciar modo example
        exampleMode = false;

        // Cerrar dialogos de TODOS los jugadores silenciosamente
        SilentConsoleSender silentSender = new SilentConsoleSender();
        for (Player player : Bukkit.getOnlinePlayers()) {
            Bukkit.dispatchCommand(silentSender, "dialog clear " + player.getName());
        }
    }

    /**
     * Verifica si hay una votacion activa
     */
    public boolean isVotingActive() {
        return votingActive;
    }

    /**
     * Obtiene el pack actual
     */
    public Pack getCurrentPack() {
        return currentPack;
    }
}
