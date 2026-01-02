package com.meliory.voxpopuli.packs;

import org.bukkit.entity.Player;

import java.util.List;

/**
 * Clase base para todos los packs del sistema "¿Pulsarías el Botón?"
 * Cada pack tiene una consecuencia positiva y una negativa inseparables
 */
public abstract class Pack {

    protected final String positiveText;
    protected final String negativeText;
    protected final String id; // Identificador único del pack

    public Pack(String id, String positiveText, String negativeText) {
        this.id = id;
        this.positiveText = positiveText;
        this.negativeText = negativeText;
    }

    /**
     * Aplica el efecto positivo del pack
     */
    public abstract void applyPositiveEffect(List<Player> players);

    /**
     * Aplica el efecto negativo del pack
     */
    public abstract void applyNegativeEffect(List<Player> players);

    /**
     * Limpia cualquier efecto del pack (llamado al terminar la partida o al morir)
     */
    public void cleanup(Player player) {
        // Implementación por defecto vacía
        // Los packs que necesiten limpieza específica deben sobreescribir este método
    }

    public String getPositiveText() {
        return positiveText;
    }

    public String getNegativeText() {
        return negativeText;
    }

    public String getId() {
        return id;
    }
}
