package com.meliory.voxpopuli.packs;

import com.meliory.voxpopuli.VoxPopuli;
import com.meliory.voxpopuli.packs.impl.*;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/**
 * Registro de todos los packs disponibles
 * Gestiona la selección aleatoria sin repetición
 */
public class PackRegistry {

    private final VoxPopuli plugin;
    private final List<Pack> allPacks;
    private final List<Pack> availablePacks;
    private final Random random;

    public PackRegistry(VoxPopuli plugin) {
        this.plugin = plugin;
        this.allPacks = new ArrayList<>();
        this.availablePacks = new ArrayList<>();
        this.random = new Random();

        registerAllPacks();
    }

    /**
     * Registra todos los packs disponibles
     */
    private void registerAllPacks() {
        // Pack de ejemplo (obligatorio para modo show)
        allPacks.add(new ExamplePack(plugin));

        // Packs de efectos permanentes
        allPacks.add(new SpeedSlownessPack(plugin));
        allPacks.add(new ResistanceArmorDurabilityPack(plugin));
        allPacks.add(new StrengthHealthLossPack(plugin));
        allPacks.add(new FireResistanceWeaknessPack(plugin));
        allPacks.add(new JumpBoostFallDamagePack(plugin));
        allPacks.add(new WaterBreathingHelmetLossPack(plugin));
        allPacks.add(new HastePickaxeBreakPack(plugin));
        allPacks.add(new SaturationWeaknessPack(plugin));
        allPacks.add(new LuckHealthLossPack(plugin));
        allPacks.add(new NightVisionBlindnessPack(plugin));
        allPacks.add(new SlowFallingNauseaPack(plugin));

        // Packs de recursos
        allPacks.add(new GoldBlocks8HeartLossPack(plugin));
        allPacks.add(new GoldBlocks4ExperienceLossPack(plugin));
        allPacks.add(new PoisonPotato2ApplesLossPack(plugin));
        allPacks.add(new GoldenAppleBowLossPack(plugin));
        allPacks.add(new ApplesSwordLossPack(plugin));
        allPacks.add(new Potatoes10ConditionalHungerPack(plugin));
        allPacks.add(new PoisonPotato4GoldLossPack(plugin));
        allPacks.add(new PoisonPotatoShieldFoodLossPack(plugin));
        allPacks.add(new DiamondBlocks2IronLossPack(plugin));
        allPacks.add(new Experience20SwordLossPack(plugin));
        allPacks.add(new ArrowsPearlShieldBreakPack(plugin));
        allPacks.add(new EnchantedBookSugarCanePaperLossPack(plugin));
        allPacks.add(new DiamondArmorHealthLossPack(plugin));

        // Packs de encantamientos
        allPacks.add(new ProtectionBindingPack(plugin));
        allPacks.add(new UnbreakingHealthLossPack(plugin));

        // Packs de corazones
        allPacks.add(new Hearts5InventoryClearPack(plugin));
        allPacks.add(new Hearts2OozingPack(plugin));
        allPacks.add(new Hearts2AnvilPack(plugin));

        // Packs de mobs
        allPacks.add(new BlazeWaterBucketLossPack(plugin));
        allPacks.add(new RandomMobPack(plugin));
        allPacks.add(new ShulkerBoxChorusFruitPack(plugin));

        // Inicializar packs disponibles
        resetAvailablePacks();
    }

    /**
     * Reinicia la lista de packs disponibles
     */
    private void resetAvailablePacks() {
        availablePacks.clear();
        availablePacks.addAll(allPacks);
    }

    /**
     * Reinicia manualmente la lista de packs disponibles
     * Usado cuando el usuario ejecuta /vox-populi reset
     */
    public void resetPacks() {
        resetAvailablePacks();
    }

    /**
     * Obtiene un pack aleatorio sin repetir
     * Si no quedan packs, reinicia la lista
     */
    public Pack getRandomPack() {
        if (availablePacks.isEmpty()) {
            resetAvailablePacks();
        }

        int index = random.nextInt(availablePacks.size());
        return availablePacks.remove(index);
    }

    /**
     * Obtiene el pack de ejemplo (para modo demostración)
     */
    public Pack getExamplePack() {
        return allPacks.stream()
                .filter(pack -> pack instanceof ExamplePack)
                .findFirst()
                .orElse(allPacks.get(0));
    }

    /**
     * Obtiene la cantidad de packs disponibles restantes
     */
    public int getAvailablePacksCount() {
        return availablePacks.size();
    }

    /**
     * Obtiene la cantidad total de packs
     */
    public int getTotalPacksCount() {
        return allPacks.size();
    }

    /**
     * Obtiene la lista completa de packs (para testing)
     */
    public List<Pack> getAllPacks() {
        return new ArrayList<>(allPacks);
    }
}
