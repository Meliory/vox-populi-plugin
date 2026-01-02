package com.meliory.voxpopuli.managers;

import com.meliory.voxpopuli.VoxPopuli;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityPotionEffectEvent;
import org.bukkit.event.entity.PlayerDeathEvent;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;

import java.util.*;

/**
 * Gestor de efectos permanentes del plugin
 * Previene que la leche/miel eliminen efectos permanentes
 * Elimina efectos permanentes al morir
 */
public class PermanentEffectsManager implements Listener {

    private final VoxPopuli plugin;

    // Almacena qué jugadores tienen qué efectos permanentes
    // UUID -> Set de tipos de efectos permanentes
    private final Map<UUID, Set<PotionEffectType>> permanentEffects;

    public PermanentEffectsManager(VoxPopuli plugin) {
        this.plugin = plugin;
        this.permanentEffects = new HashMap<>();
    }

    /**
     * Añade un efecto permanente a un jugador
     * Este efecto no se eliminará con leche/miel
     */
    public void addPermanentEffect(Player player, PotionEffect effect) {
        // Aplicar el efecto
        player.addPotionEffect(effect);

        // Registrarlo como permanente
        UUID playerId = player.getUniqueId();
        permanentEffects.computeIfAbsent(playerId, k -> new HashSet<>()).add(effect.getType());
    }

    /**
     * Elimina un efecto permanente de un jugador
     */
    public void removePermanentEffect(Player player, PotionEffectType type) {
        player.removePotionEffect(type);

        UUID playerId = player.getUniqueId();
        if (permanentEffects.containsKey(playerId)) {
            permanentEffects.get(playerId).remove(type);
            if (permanentEffects.get(playerId).isEmpty()) {
                permanentEffects.remove(playerId);
            }
        }
    }

    /**
     * Verifica si un jugador tiene un efecto marcado como permanente
     */
    public boolean isPermanentEffect(Player player, PotionEffectType type) {
        UUID playerId = player.getUniqueId();
        return permanentEffects.containsKey(playerId) &&
               permanentEffects.get(playerId).contains(type);
    }

    /**
     * Elimina TODOS los efectos permanentes de un jugador
     * Usado cuando muere en UHC
     */
    public void clearAllPermanentEffects(Player player) {
        UUID playerId = player.getUniqueId();

        if (permanentEffects.containsKey(playerId)) {
            Set<PotionEffectType> effects = new HashSet<>(permanentEffects.get(playerId));
            for (PotionEffectType type : effects) {
                player.removePotionEffect(type);
            }
            permanentEffects.remove(playerId);
        }
    }

    /**
     * Previene que la leche/miel eliminen efectos permanentes
     */
    @EventHandler(priority = EventPriority.HIGHEST)
    public void onPotionEffectRemove(EntityPotionEffectEvent event) {
        // Solo para jugadores
        if (!(event.getEntity() instanceof Player)) {
            return;
        }

        Player player = (Player) event.getEntity();

        // Verificar si es causado por leche
        if (event.getCause() != EntityPotionEffectEvent.Cause.MILK) {
            return;
        }

        // Verificar si se está eliminando un efecto (CLEARED = eliminado por leche)
        if (event.getAction() != EntityPotionEffectEvent.Action.CLEARED) {
            return;
        }

        // Obtener el tipo de efecto que se está intentando eliminar
        PotionEffectType effectType = event.getModifiedType();

        // Si es un efecto permanente del plugin, cancelar la eliminación
        if (isPermanentEffect(player, effectType)) {
            event.setCancelled(true);
        }
    }

    /**
     * Elimina efectos permanentes cuando el jugador muere
     * En UHC, la muerte es permanente
     */
    @EventHandler
    public void onPlayerDeath(PlayerDeathEvent event) {
        Player player = event.getEntity();
        clearAllPermanentEffects(player);
    }

    /**
     * Obtiene todos los efectos permanentes de un jugador
     */
    public Set<PotionEffectType> getPermanentEffects(Player player) {
        UUID playerId = player.getUniqueId();
        return permanentEffects.getOrDefault(playerId, new HashSet<>());
    }

    /**
     * Limpia los datos de un jugador
     */
    public void cleanup(UUID playerId) {
        permanentEffects.remove(playerId);
    }
}
