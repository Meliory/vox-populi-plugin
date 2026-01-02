package com.meliory.voxpopuli.managers;

import com.meliory.voxpopuli.VoxPopuli;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import org.bukkit.Bukkit;
import org.bukkit.scheduler.BukkitTask;

/**
 * Gestor del temporizador de votaciones (VoxPopuliReloj)
 * Maneja el ciclo automatico de votaciones periodicas
 */
public class TimerManager {

    private final VoxPopuli plugin;
    private BukkitTask timerTask;
    private boolean running;

    public TimerManager(VoxPopuli plugin) {
        this.plugin = plugin;
        this.running = false;
    }

    /**
     * Inicia el temporizador automatico de votaciones
     */
    public void startTimer() {
        if (running) {
            return;
        }

        running = true;
        scheduleNextVoting();
    }

    /**
     * Detiene el temporizador automatico de votaciones
     */
    public void stopTimer() {
        if (!running) {
            return;
        }

        running = false;

        if (timerTask != null) {
            timerTask.cancel();
            timerTask = null;
        }
    }

    /**
     * Verifica si el temporizador esta activo
     */
    public boolean isRunning() {
        return running;
    }

    /**
     * Programa la proxima votacion
     */
    private void scheduleNextVoting() {
        if (!running) {
            return;
        }

        // Obtener el tiempo configurado en minutos
        int timeInMinutes = plugin.getConfig().getInt("time", 5);
        int warningTime = plugin.getConfig().getInt("warning-time", 30);

        // Convertir a ticks (20 ticks = 1 segundo)
        long delayInTicks = (timeInMinutes * 60L - warningTime) * 20L;
        long warningInTicks = warningTime * 20L;

        // Programar el aviso de 30 segundos
        timerTask = Bukkit.getScheduler().runTaskLater(plugin, () -> {
            if (!running) {
                return;
            }

            // Mensaje de aviso usando MiniMessage
            Bukkit.broadcast(plugin.getMessagesConfig().getMessage("warning"));

            // Programar cuenta regresiva de 10 segundos
            scheduleCountdown();

        }, delayInTicks);
    }

    /**
     * Programa la cuenta regresiva de 10 segundos antes de la votacion
     */
    private void scheduleCountdown() {
        // Programar la cuenta regresiva desde 10 hasta 1
        for (int i = 10; i >= 1; i--) {
            final int seconds = i;
            long delay = (30 - 10 + (10 - i)) * 20L; // 20 segundos + offset

            Bukkit.getScheduler().runTaskLater(plugin, () -> {
                if (!running) {
                    return;
                }

                Bukkit.broadcast(plugin.getMessagesConfig().getMessage("countdown_number",
                    Placeholder.unparsed("time", String.valueOf(seconds))));
            }, delay);
        }

        // Al llegar a 0, iniciar la votacion
        long finalDelay = 30 * 20L;
        Bukkit.getScheduler().runTaskLater(plugin, () -> {
            if (!running) {
                return;
            }

            // Iniciar votacion
            plugin.getVotingManager().startVoting();

            // Programar la siguiente votacion despues de que termine esta
            int votingTime = plugin.getConfig().getInt("voting-time", 30);
            Bukkit.getScheduler().runTaskLater(plugin, this::scheduleNextVoting, votingTime * 20L);

        }, finalDelay);
    }
}
