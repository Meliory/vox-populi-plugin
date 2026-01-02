package com.meliory.voxpopuli;

import com.meliory.voxpopuli.commands.VoteCommand;
import com.meliory.voxpopuli.commands.VoxPopuliCommand;
import com.meliory.voxpopuli.managers.VotingManager;
import com.meliory.voxpopuli.managers.TimerManager;
import com.meliory.voxpopuli.managers.QuestionManager;
import com.meliory.voxpopuli.managers.PermanentEffectsManager;
import com.meliory.voxpopuli.packs.PackRegistry;
import com.meliory.voxpopuli.packs.Pack;
import com.meliory.voxpopuli.packs.impl.*;
import com.meliory.voxpopuli.utils.MessagesConfig;
import com.meliory.voxpopuli.listeners.DeathMessageListener;
import org.bukkit.event.Listener;
import org.bukkit.plugin.java.JavaPlugin;

/**
 * Clase principal del plugin VoxPopuli
 * Sistema de votaciones globales con dialogos para Minecraft
 */
public class VoxPopuli extends JavaPlugin {

    private static VoxPopuli instance;
    private MessagesConfig messagesConfig;
    private VotingManager votingManager;
    private TimerManager timerManager;
    private QuestionManager questionManager;
    private PermanentEffectsManager permanentEffectsManager;
    private PackRegistry packRegistry;

    @Override
    public void onEnable() {
        instance = this;

        // Guardar configuracion por defecto si no existe
        saveDefaultConfig();

        // Inicializar sistema de mensajes
        this.messagesConfig = new MessagesConfig(this);

        // Inicializar sistema de efectos permanentes
        this.permanentEffectsManager = new PermanentEffectsManager(this);
        getServer().getPluginManager().registerEvents(permanentEffectsManager, this);

        // Registrar listener de mensajes de muerte
        getServer().getPluginManager().registerEvents(new DeathMessageListener(this), this);

        // Inicializar registro de packs
        this.packRegistry = new PackRegistry(this);
        registerPackListeners();

        // Inicializar managers
        this.questionManager = new QuestionManager(this);
        this.votingManager = new VotingManager(this);
        this.timerManager = new TimerManager(this);

        // Registrar comandos
        VoxPopuliCommand commandExecutor = new VoxPopuliCommand(this);
        getCommand("vox-populi").setExecutor(commandExecutor);
        getCommand("vox-populi").setTabCompleter(commandExecutor);

        // Registrar comando de votacion interno
        getCommand("vpvote").setExecutor(new VoteCommand(this));

        getLogger().info("VoxPopuli ha sido activado correctamente!");
        getLogger().info("Sistema de votaciones listo.");
    }

    @Override
    public void onDisable() {
        // Detener el temporizador si esta activo
        if (timerManager != null) {
            timerManager.stopTimer();
        }

        getLogger().info("VoxPopuli ha sido desactivado.");
    }

    /**
     * Obtiene la instancia del plugin
     */
    public static VoxPopuli getInstance() {
        return instance;
    }

    /**
     * Obtiene el gestor de votaciones
     */
    public VotingManager getVotingManager() {
        return votingManager;
    }

    /**
     * Obtiene el gestor de temporizador
     */
    public TimerManager getTimerManager() {
        return timerManager;
    }

    /**
     * Obtiene el gestor de preguntas
     */
    public QuestionManager getQuestionManager() {
        return questionManager;
    }

    /**
     * Obtiene el gestor de mensajes
     */
    public MessagesConfig getMessagesConfig() {
        return messagesConfig;
    }

    /**
     * Obtiene el gestor de efectos permanentes
     */
    public PermanentEffectsManager getPermanentEffectsManager() {
        return permanentEffectsManager;
    }

    /**
     * Obtiene el registro de packs
     */
    public PackRegistry getPackRegistry() {
        return packRegistry;
    }

    /**
     * Registra los listeners de los packs que los necesitan
     */
    private void registerPackListeners() {
        // Registrar packs que implementan Listener
        registerPackListener(new FireResistanceWeaknessPack(this));
        registerPackListener(new Potatoes10ConditionalHungerPack(this));
    }

    /**
     * Registra un pack como listener si implementa la interfaz Listener
     */
    private void registerPackListener(Pack pack) {
        if (pack instanceof Listener) {
            getServer().getPluginManager().registerEvents((Listener) pack, this);
        }
    }

    /**
     * Limpia TODOS los efectos y estados de todos los jugadores
     * Usado cuando se ejecuta /vox-populi stop
     */
    public void cleanupAllEffects() {
        for (org.bukkit.entity.Player player : org.bukkit.Bukkit.getOnlinePlayers()) {
            // Llamar al cleanup de cada pack
            for (com.meliory.voxpopuli.packs.Pack pack : packRegistry.getAllPacks()) {
                pack.cleanup(player);
            }

            // Limpiar efectos permanentes registrados
            permanentEffectsManager.clearAllPermanentEffects(player);

            // Restaurar salud máxima a 20 (10 corazones)
            org.bukkit.attribute.AttributeInstance healthAttr = player.getAttribute(
                com.meliory.voxpopuli.utils.AttributeHelper.MAX_HEALTH
            );
            if (healthAttr != null) {
                healthAttr.setBaseValue(20.0);
            }

            // Curar al jugador completamente
            player.setHealth(20.0);
        }

        getLogger().info("Limpieza completa de efectos realizada para todos los jugadores.");
    }

    /**
     * Recarga la configuracion del plugin
     */
    public void reloadPluginConfig() {
        reloadConfig();
        this.messagesConfig = new MessagesConfig(this);
        getLogger().info("Configuracion recargada.");
    }
}
