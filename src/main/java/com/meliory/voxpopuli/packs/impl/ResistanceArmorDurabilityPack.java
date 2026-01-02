package com.meliory.voxpopuli.packs.impl;

import com.meliory.voxpopuli.VoxPopuli;
import com.meliory.voxpopuli.packs.Pack;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.Damageable;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;

import java.util.List;

/**
 * Recibes Resistance I permanente PERO toda tu armadura pierde 50% de durabilidad
 */
public class ResistanceArmorDurabilityPack extends Pack {

    private final VoxPopuli plugin;

    public ResistanceArmorDurabilityPack(VoxPopuli plugin) {
        super(
            "resistance_armor_durability",
            "Recibes Resistance I permanente",
            "Toda tu armadura pierde 50% de durabilidad"
        );
        this.plugin = plugin;
    }

    @Override
    public void applyPositiveEffect(List<Player> players) {
        PotionEffect resistance = new PotionEffect(
            PotionEffectType.RESISTANCE,
            PotionEffect.INFINITE_DURATION,
            0,
            false,
            false
        );

        for (Player player : players) {
            plugin.getPermanentEffectsManager().addPermanentEffect(player, resistance);
        }
    }

    @Override
    public void applyNegativeEffect(List<Player> players) {
        for (Player player : players) {
            damageArmorPiece(player.getInventory().getHelmet());
            damageArmorPiece(player.getInventory().getChestplate());
            damageArmorPiece(player.getInventory().getLeggings());
            damageArmorPiece(player.getInventory().getBoots());
        }
    }

    private void damageArmorPiece(ItemStack item) {
        if (item == null || item.getType() == Material.AIR) return;

        if (item.getItemMeta() instanceof Damageable) {
            Damageable meta = (Damageable) item.getItemMeta();
            int maxDurability = item.getType().getMaxDurability();
            int currentDamage = meta.getDamage();

            // Añadir 50% de la durabilidad máxima como daño
            int damageToAdd = maxDurability / 2;
            meta.setDamage(Math.min(currentDamage + damageToAdd, maxDurability - 1));

            item.setItemMeta(meta);
        }
    }

    @Override
    public void cleanup(Player player) {
        plugin.getPermanentEffectsManager().removePermanentEffect(player, PotionEffectType.RESISTANCE);
    }
}
