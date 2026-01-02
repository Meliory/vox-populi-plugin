package com.meliory.voxpopuli.models;

import org.bukkit.entity.Player;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;

import java.util.List;

/**
 * Representa una propuesta de "Pulsarias el boton" con consecuencias positivas y negativas
 */
public class VotingOption {

    private final String positiveText;
    private final String negativeText;

    public VotingOption(String positiveText, String negativeText) {
        this.positiveText = positiveText;
        this.negativeText = negativeText;
    }

    public String getPositiveText() {
        return positiveText;
    }

    public String getNegativeText() {
        return negativeText;
    }

    /**
     * Aplica los efectos positivos de esta propuesta a todos los jugadores
     * Este metodo debe ser implementado segun los efectos especificos de cada propuesta
     */
    public void applyPositiveEffects(List<Player> players) {
        // Por ahora este metodo es un placeholder
        // Los efectos especificos se implementaran segun las necesidades
        // Por ejemplo: dar items, aplicar pociones, cambiar gamemode, etc.
    }

    /**
     * Aplica los efectos negativos de esta propuesta a todos los jugadores
     * Este metodo debe ser implementado segun los efectos especificos de cada propuesta
     */
    public void applyNegativeEffects(List<Player> players) {
        // Por ahora este metodo es un placeholder
        // Los efectos especificos se implementaran segun las necesidades
        // Por ejemplo: dar items, aplicar pociones, cambiar gamemode, etc.
    }
}
