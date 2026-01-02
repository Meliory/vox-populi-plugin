package com.meliory.voxpopuli.commands;

import com.meliory.voxpopuli.VoxPopuli;
import com.meliory.voxpopuli.packs.Pack;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.scheduler.BukkitTask;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * Gestor de comandos del plugin VoxPopuli
 * Maneja todos los subcomandos: start, stop, show, reload, config
 */
public class VoxPopuliCommand implements CommandExecutor, TabCompleter {

    private final VoxPopuli plugin;
    private BukkitTask testTask; // Tarea para el comando test

    public VoxPopuliCommand(VoxPopuli plugin) {
        this.plugin = plugin;
        this.testTask = null;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!sender.hasPermission("voxpopuli.admin")) {
            sender.sendMessage(plugin.getMessagesConfig().getMessage("cmd_no_permission"));
            return true;
        }

        if (args.length == 0) {
            sendHelp(sender);
            return true;
        }

        String subCommand = args[0].toLowerCase();

        switch (subCommand) {
            case "start":
                handleStart(sender);
                break;

            case "stop":
                handleStop(sender);
                break;

            case "show":
                handleShow(sender);
                break;

            case "example":
                handleExample(sender);
                break;

            case "reset":
                handleReset(sender);
                break;

            case "test":
                handleTest(sender, args);
                break;

            case "reload":
                handleReload(sender);
                break;

            case "config":
                handleConfig(sender, args);
                break;

            default:
                sendHelp(sender);
                break;
        }

        return true;
    }

    /**
     * Maneja el subcomando start
     */
    private void handleStart(CommandSender sender) {
        if (plugin.getTimerManager().isRunning()) {
            sender.sendMessage(plugin.getMessagesConfig().getMessage("cmd_start_already"));
            return;
        }

        plugin.getTimerManager().startTimer();
        sender.sendMessage(plugin.getMessagesConfig().getMessage("cmd_start_success"));
    }

    /**
     * Maneja el subcomando stop
     */
    private void handleStop(CommandSender sender) {
        boolean wasRunning = plugin.getTimerManager().isRunning();
        boolean hadTestRunning = (testTask != null);

        // Detener timer automático
        if (wasRunning) {
            plugin.getTimerManager().stopTimer();
        }

        // Detener test si está corriendo
        if (hadTestRunning) {
            testTask.cancel();
            testTask = null;
        }

        // LIMPIAR TODOS LOS EFECTOS Y ESTADOS
        plugin.cleanupAllEffects();

        if (wasRunning || hadTestRunning) {
            Bukkit.broadcast(plugin.getMessagesConfig().getMiniMessage().deserialize("<bold><green>✓ Sistema detenido</green></bold>"));
            Bukkit.broadcast(plugin.getMessagesConfig().getMiniMessage().deserialize("<gray>Todos los efectos han sido eliminados</gray>"));
            Bukkit.broadcast(plugin.getMessagesConfig().getMiniMessage().deserialize("<gray>Salud restaurada a 10 corazones</gray>"));
            sender.sendMessage(plugin.getMessagesConfig().getMessage("cmd_stop_success"));
        } else {
            sender.sendMessage(plugin.getMessagesConfig().getMessage("cmd_stop_not_active"));
        }
    }

    /**
     * Maneja el subcomando show
     */
    private void handleShow(CommandSender sender) {
        if (plugin.getVotingManager().isVotingActive()) {
            sender.sendMessage(plugin.getMessagesConfig().getMessage("cmd_show_active"));
            return;
        }

        plugin.getVotingManager().startVoting(false);
        sender.sendMessage(plugin.getMessagesConfig().getMessage("cmd_show_success"));
    }

    /**
     * Maneja el subcomando example
     * Muestra un dialogo de ejemplo sin aplicar efectos
     */
    private void handleExample(CommandSender sender) {
        if (plugin.getVotingManager().isVotingActive()) {
            sender.sendMessage(plugin.getMessagesConfig().getMessage("cmd_example_active"));
            return;
        }

        plugin.getVotingManager().startVoting(true);
        sender.sendMessage(plugin.getMessagesConfig().getMessage("cmd_example_success"));
        sender.sendMessage(plugin.getMessagesConfig().getMiniMessage().deserialize("<gray>Los efectos NO se aplicarán.</gray>"));
    }

    /**
     * Maneja el subcomando reset
     * Reinicia la lista de packs disponibles
     */
    private void handleReset(CommandSender sender) {
        plugin.getPackRegistry().resetPacks();
        int total = plugin.getPackRegistry().getTotalPacksCount();
        sender.sendMessage(plugin.getMessagesConfig().getMessage("cmd_reset_success"));
        sender.sendMessage(plugin.getMessagesConfig().getMiniMessage().deserialize(
            "<gray>Ahora hay <yellow>" + total + "</yellow> packs disponibles.</gray>"));
    }

    /**
     * Maneja el subcomando test
     * Muestra y APLICA packs cada 5 segundos para testing
     * Si se proporciona un número, prueba 5 packs específicos (1 = packs 1-5, 2 = packs 6-10, etc.)
     * Si no se proporciona número, prueba todos los packs
     */
    private void handleTest(CommandSender sender, String[] args) {
        if (plugin.getVotingManager().isVotingActive()) {
            sender.sendMessage(plugin.getMessagesConfig().getMessage("cmd_test_active"));
            return;
        }

        if (testTask != null) {
            sender.sendMessage(plugin.getMessagesConfig().getMessage("cmd_test_active"));
            return;
        }

        List<Pack> allPacks = plugin.getPackRegistry().getAllPacks();

        // Determinar qué packs probar
        int startIndex = 0;
        int endIndex = allPacks.size();

        if (args.length > 1) {
            try {
                int groupNumber = Integer.parseInt(args[1]);

                if (groupNumber < 1) {
                    sender.sendMessage(plugin.getMessagesConfig().getMiniMessage().deserialize(
                        "<bold><red>✗ El número de grupo debe ser mayor a 0.</red></bold>"));
                    return;
                }

                // Calcular índices (grupo 1 = packs 0-4, grupo 2 = packs 5-9, etc.)
                startIndex = (groupNumber - 1) * 5;
                endIndex = Math.min(startIndex + 5, allPacks.size());

                if (startIndex >= allPacks.size()) {
                    int maxGroups = (int) Math.ceil(allPacks.size() / 5.0);
                    sender.sendMessage(plugin.getMessagesConfig().getMiniMessage().deserialize(
                        "<bold><red>✗ Número de grupo inválido. Hay " + maxGroups + " grupos disponibles.</red></bold>"));
                    return;
                }

                sender.sendMessage(plugin.getMessagesConfig().getMiniMessage().deserialize(
                    "<bold><green>✓ Iniciando test del grupo " + groupNumber + " (packs " + (startIndex + 1) + "-" + endIndex + ")...</green></bold>"));
            } catch (NumberFormatException e) {
                sender.sendMessage(plugin.getMessagesConfig().getMiniMessage().deserialize(
                    "<bold><red>✗ Uso: /vox-populi test [número de grupo]</red></bold>"));
                return;
            }
        } else {
            sender.sendMessage(plugin.getMessagesConfig().getMessage("cmd_test_success"));
        }

        sender.sendMessage(plugin.getMessagesConfig().getMiniMessage().deserialize(
            "<bold><yellow>⚠ Los efectos SI se aplicarán cada 5 segundos.</yellow></bold>"));
        sender.sendMessage(plugin.getMessagesConfig().getMiniMessage().deserialize(
            "<gray>Usa /vox-populi stop para detener el test y limpiar efectos.</gray>"));

        final int finalStartIndex = startIndex;
        final int finalEndIndex = endIndex;

        // Crear tarea que aplique un pack cada 5 segundos
        testTask = new BukkitRunnable() {
            private int currentIndex = finalStartIndex;

            @Override
            public void run() {
                if (currentIndex >= finalEndIndex) {
                    Bukkit.broadcast(net.kyori.adventure.text.Component.text(""));
                    Bukkit.broadcast(plugin.getMessagesConfig().getMiniMessage().deserialize("<bold><green>✓ Test completado</green></bold>"));
                    Bukkit.broadcast(plugin.getMessagesConfig().getMiniMessage().deserialize("<gray>Se aplicaron " + (finalEndIndex - finalStartIndex) + " packs</gray>"));
                    Bukkit.broadcast(plugin.getMessagesConfig().getMiniMessage().deserialize("<bold><yellow>Usa /vox-populi stop para limpiar todos los efectos</yellow></bold>"));
                    testTask = null;
                    cancel();
                    return;
                }

                Pack pack = allPacks.get(currentIndex);

                Bukkit.broadcast(net.kyori.adventure.text.Component.text(""));
                Bukkit.broadcast(plugin.getMessagesConfig().getMiniMessage().deserialize("<bold><gradient:#FFD700:#FF8C00>=== TEST PACK " + (currentIndex + 1) + "/" + allPacks.size() + " ===</gradient></bold>"));
                Bukkit.broadcast(plugin.getMessagesConfig().getMiniMessage().deserialize("<green>▲</green> <white>" + pack.getPositiveText() + "</white>"));
                Bukkit.broadcast(plugin.getMessagesConfig().getMiniMessage().deserialize("<red>▼</red> <white>" + pack.getNegativeText() + "</white>"));

                // APLICAR LOS EFECTOS A TODOS LOS JUGADORES
                List<org.bukkit.entity.Player> onlinePlayers = new java.util.ArrayList<>(Bukkit.getOnlinePlayers());
                pack.applyPositiveEffect(onlinePlayers);
                pack.applyNegativeEffect(onlinePlayers);

                Bukkit.broadcast(plugin.getMessagesConfig().getMiniMessage().deserialize("<gray>✓ Efectos aplicados</gray>"));
                Bukkit.broadcast(net.kyori.adventure.text.Component.text(""));

                currentIndex++;
            }
        }.runTaskTimer(plugin, 0L, 100L); // 0 delay inicial, 100 ticks = 5 segundos
    }

    /**
     * Maneja el subcomando reload
     */
    private void handleReload(CommandSender sender) {
        plugin.reloadPluginConfig();
        sender.sendMessage(plugin.getMessagesConfig().getMessage("cmd_reload_success"));
    }

    /**
     * Maneja el subcomando config time <minutos>
     */
    private void handleConfig(CommandSender sender, String[] args) {
        if (args.length < 3) {
            sender.sendMessage(plugin.getMessagesConfig().getMessage("cmd_config_time_usage"));
            return;
        }

        if (!args[1].equalsIgnoreCase("time")) {
            sender.sendMessage(plugin.getMessagesConfig().getMessage("cmd_config_time_usage"));
            return;
        }

        try {
            int minutes = Integer.parseInt(args[2]);

            if (minutes < 1) {
                sender.sendMessage(plugin.getMessagesConfig().getMessage("cmd_config_time_invalid"));
                return;
            }

            plugin.getConfig().set("time", minutes);
            plugin.saveConfig();

            sender.sendMessage(plugin.getMessagesConfig().getMessage("cmd_config_time_success",
                net.kyori.adventure.text.minimessage.tag.resolver.Placeholder.unparsed("time", String.valueOf(minutes))));
            sender.sendMessage(plugin.getMessagesConfig().getMessage("cmd_config_time_restart"));

        } catch (NumberFormatException e) {
            sender.sendMessage(plugin.getMessagesConfig().getMiniMessage().deserialize(
                "<bold><red>✗ El valor debe ser un número entero.</red></bold>"));
        }
    }

    /**
     * Muestra la ayuda de comandos
     */
    private void sendHelp(CommandSender sender) {
        sender.sendMessage(plugin.getMessagesConfig().getMessage("help_header"));
        sender.sendMessage(plugin.getMessagesConfig().getMessage("help_start"));
        sender.sendMessage(plugin.getMessagesConfig().getMessage("help_stop"));
        sender.sendMessage(plugin.getMessagesConfig().getMessage("help_show"));
        sender.sendMessage(plugin.getMessagesConfig().getMessage("help_example"));
        sender.sendMessage(plugin.getMessagesConfig().getMessage("help_test"));
        sender.sendMessage(plugin.getMessagesConfig().getMessage("help_reset"));
        sender.sendMessage(plugin.getMessagesConfig().getMessage("help_reload"));
        sender.sendMessage(plugin.getMessagesConfig().getMessage("help_config"));
    }

    @Override
    public List<String> onTabComplete(CommandSender sender, Command command, String alias, String[] args) {
        List<String> completions = new ArrayList<>();

        if (args.length == 1) {
            completions.addAll(Arrays.asList("start", "stop", "show", "example", "test", "reset", "reload", "config"));
        } else if (args.length == 2 && args[0].equalsIgnoreCase("config")) {
            completions.add("time");
        } else if (args.length == 2 && args[0].equalsIgnoreCase("test")) {
            // Sugerir números de grupos basados en la cantidad de packs
            int totalPacks = plugin.getPackRegistry().getTotalPacksCount();
            int maxGroups = (int) Math.ceil(totalPacks / 5.0);
            for (int i = 1; i <= maxGroups; i++) {
                completions.add(String.valueOf(i));
            }
        }

        return completions;
    }
}
