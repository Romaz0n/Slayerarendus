package org.osbot.maestro.script.slayer.utils.slayeritem.consumables;

import org.osbot.rs07.script.MethodProvider;
import org.osbot.rs07.utility.ConditionalSleep;

import java.io.Serializable;
import java.util.Random;

public class Food extends Consumable implements Serializable {

    private final int minPercentToEatAt, maxPercentToEatAt;
    private int percentToEatAt;

    public Food(String name, int amount, int minPercentToEatAt, int maxPercentToEatAt) {
        super(name, amount, false, true);
        this.maxPercentToEatAt = maxPercentToEatAt;
        this.minPercentToEatAt = minPercentToEatAt;
        generateRandomPercentToEatAt();
    }

    public int getMinPercentToEatAt() {
        return minPercentToEatAt;
    }

    public int getMaxPercentToEatAt() {
        return maxPercentToEatAt;
    }

    private void generateRandomPercentToEatAt() {
        percentToEatAt = new Random().nextInt(maxPercentToEatAt - minPercentToEatAt + 1) + minPercentToEatAt;
    }

    public int getNextEatAt() {
        return percentToEatAt;
    }

    @Override
    public boolean needConsume(MethodProvider provider) {
        // FIX: Kasuta getHealthPercent() meetodit otse - see on kõige lihtsam
        try {
            int healthPercent = provider.myPlayer().getHealthPercent();
            return healthPercent <= percentToEatAt;
        } catch (Exception e) {
            provider.log("Error checking health: " + e.getMessage());
            return false;
        }
    }

    public void consume(MethodProvider provider) {
        provider.log("Eating: " + getName());
        // FIX: Lihtsustatud interaktsioon
        if (provider.getInventory().interact("Eat", getName())) {
            // FIX: Oota kuni söömine on lõpetatud
            new ConditionalSleep(3000) {
                @Override
                public boolean condition() throws InterruptedException {
                    return !needConsume(provider);
                }
            }.sleep();

            // FIX: Genereeri uus protsent peale söömist
            generateRandomPercentToEatAt();
        }
    }

    // FIX: Lisa meetod inventory instance saamiseks
    public org.osbot.rs07.api.model.Item getInventoryInstance(MethodProvider provider) {
        return provider.getInventory().getItem(getName());
    }

    // FIX: Lisa meetod inventory kontrolliks
    public boolean hasInInventory(MethodProvider provider) {
        return provider.getInventory().contains(getName());
    }
}