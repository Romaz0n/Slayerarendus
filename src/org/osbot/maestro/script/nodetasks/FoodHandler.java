package org.osbot.maestro.script.nodetasks;

import org.osbot.maestro.framework.*;
import org.osbot.maestro.script.slayer.utils.banking.WithdrawRequest;
import org.osbot.maestro.script.slayer.utils.slayeritem.consumables.Food;
import org.osbot.rs07.api.ui.Tab;

import static java.lang.Thread.sleep;

public class FoodHandler extends NodeTask implements BroadcastReceiver {

    private final Food food;
    private boolean bankRequestSent = false;
    private long lastBankRequestTime = 0;
    private static final long BANK_REQUEST_COOLDOWN = 30000;

    public FoodHandler(Food food) {
        super(Priority.CRITICAL);
        this.food = food;
    }

    @Override
    public Response runnable() {
        boolean hasFood = provider.getInventory().contains(food.getName());

        if (!hasFood) {
            long currentTime = System.currentTimeMillis();
            if (!bankRequestSent || (currentTime - lastBankRequestTime > BANK_REQUEST_COOLDOWN)) {
                provider.log("No " + food.getName() + " in inventory, requesting from bank...");
                sendBroadcast(new Broadcast("bank-request", new WithdrawRequest(food, false)));
                bankRequestSent = true;
                lastBankRequestTime = currentTime;

                try {
                    sleep(2000);
                } catch (InterruptedException e) {}
            }
            return Response.CONTINUE;
        } else {
            bankRequestSent = false;

            if (food.needConsume(provider)) {
                return Response.EXECUTE;
            }
        }
        return Response.CONTINUE;
    }

    @Override
    public void execute() {
        if (provider.getTabs().open(Tab.INVENTORY)) {
            if (provider.getInventory().getSelectedItemName() == null) {
                food.consume(provider);
                provider.log("Ate " + food.getName() + ", next eat at: " + food.getNextEatAt() + "% HP");
            } else {
                provider.getInventory().deselectItem();
            }
        }
    }

    @Override
    public void receivedBroadcast(Broadcast broadcast) {
        if (broadcast.getKey().equalsIgnoreCase("hover-food-antiban")) {
            if (provider.getInventory().contains(food.getName())) {
                provider.getInventory().getItem(food.getName()).hover();
            }
        }
    }
}