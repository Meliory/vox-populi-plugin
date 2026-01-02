package com.meliory.voxpopuli.packs.impl;

import com.meliory.voxpopuli.VoxPopuli;
import com.meliory.voxpopuli.packs.Pack;
import org.bukkit.Material;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.EnchantmentStorageMeta;

import java.util.List;
import java.util.Random;

/**
 * Recibes un libro encantado aleatorio pero pierdes toda la caña de azúcar y papel
 */
public class EnchantedBookSugarCanePaperLossPack extends Pack {

    private final VoxPopuli plugin;
    private final Random random;

    public EnchantedBookSugarCanePaperLossPack(VoxPopuli plugin) {
        super(
            "enchanted_book_sugar_cane_paper_loss",
            "Recibes un libro encantado aleatorio",
            "Pierdes toda la caña de azúcar y papel"
        );
        this.plugin = plugin;
        this.random = new Random();
    }

    @Override
    public void applyPositiveEffect(List<Player> players) {
        for (Player player : players) {
            ItemStack enchantedBook = new ItemStack(Material.ENCHANTED_BOOK);
            EnchantmentStorageMeta meta = (EnchantmentStorageMeta) enchantedBook.getItemMeta();

            // Obtener un encantamiento aleatorio
            Enchantment[] enchantments = Enchantment.values();
            Enchantment randomEnchant = enchantments[random.nextInt(enchantments.length)];

            // Nivel aleatorio entre 1 y el máximo del encantamiento
            int level = 1 + random.nextInt(randomEnchant.getMaxLevel());

            meta.addStoredEnchant(randomEnchant, level, true);
            enchantedBook.setItemMeta(meta);

            var overflow = player.getInventory().addItem(enchantedBook);

            if (!overflow.isEmpty()) {
                for (ItemStack drop : overflow.values()) {
                    player.getWorld().dropItemNaturally(player.getLocation(), drop);
                }
            }
        }
    }

    @Override
    public void applyNegativeEffect(List<Player> players) {
        for (Player player : players) {
            ItemStack[] contents = player.getInventory().getContents();

            for (int i = 0; i < contents.length; i++) {
                ItemStack item = contents[i];
                if (item != null && (item.getType() == Material.SUGAR_CANE || item.getType() == Material.PAPER)) {
                    player.getInventory().setItem(i, null);
                }
            }
        }
    }
}
