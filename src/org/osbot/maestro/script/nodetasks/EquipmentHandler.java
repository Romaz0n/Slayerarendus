package org.osbot.maestro.script.nodetasks;

import org.osbot.maestro.framework.*;
import org.osbot.maestro.script.data.RuntimeVariables;
import org.osbot.maestro.script.slayer.utils.EquipmentPreset;
import org.osbot.maestro.script.slayer.utils.banking.WithdrawRequest;
import org.osbot.maestro.script.slayer.utils.slayeritem.SlayerWornItem;
import org.osbot.rs07.api.model.Item;
import org.osbot.rs07.api.ui.EquipmentSlot;
import org.osbot.rs07.utility.ConditionalSleep;

import java.util.HashSet;
import java.util.Set;

public class EquipmentHandler extends NodeTask implements BroadcastReceiver {

    private EquipmentPreset cachedPreset;
    private EquipmentPreset currentPreset;
    private SlayerWornItem toWear;
    private final Set<String> pendingBankRequests = new HashSet<>();
    private long lastBankRequestTime = 0;
    private static final long BANK_REQUEST_COOLDOWN = 10000;

    public EquipmentHandler() {
        super(Priority.URGENT);
    }

    @Override
    public Response runnable() throws InterruptedException {
        if (cachedPreset == null) {
            this.cachedPreset = getEquipmentAsPreset();
            this.currentPreset = cachedPreset;
            provider.log("Current equipment preset saved");
            return Response.CONTINUE;
        }

        // FIX: Töötle varustust ainult kui on AKTIIVNE slayer task
        if (RuntimeVariables.currentTask == null || RuntimeVariables.currentTask.isFinished()) {
            return Response.CONTINUE;
        }

        for (SlayerWornItem slayerWornItem : currentPreset.getItems()) {
            if (!slayerWornItem.hasItem(provider)) {
                String itemKey = slayerWornItem.getName() + "_" + slayerWornItem.getSlot();
                long currentTime = System.currentTimeMillis();

                if (!pendingBankRequests.contains(itemKey) ||
                        (currentTime - lastBankRequestTime > BANK_REQUEST_COOLDOWN)) {

                    provider.log("Need equipment: " + slayerWornItem.getName());
                    sendBroadcast(new Broadcast("bank-request", new WithdrawRequest(slayerWornItem, true)));
                    pendingBankRequests.add(itemKey);
                    lastBankRequestTime = currentTime;
                }
                continue;
            } else if (!slayerWornItem.isWearing(provider)) {
                String itemKey = slayerWornItem.getName() + "_" + slayerWornItem.getSlot();
                pendingBankRequests.remove(itemKey);
                toWear = slayerWornItem;
                return Response.EXECUTE;
            } else {
                String itemKey = slayerWornItem.getName() + "_" + slayerWornItem.getSlot();
                pendingBankRequests.remove(itemKey);
            }
        }
        return Response.CONTINUE;
    }

    @Override
    protected void execute() throws InterruptedException {
        if (toWear != null) {
            if (toWear.hasInInventory(provider) && !toWear.isWearing(provider)) {
                provider.log("Equipping item: " + toWear.getName());
                toWear.equip(provider);
                new ConditionalSleep(2000, 500) {
                    @Override
                    public boolean condition() throws InterruptedException {
                        return toWear.isWearing(provider);
                    }
                }.sleep();

                if (toWear.isWearing(provider)) {
                    provider.log("Successfully equipped: " + toWear.getName());
                    toWear = null;
                } else {
                    provider.log("Failed to equip: " + toWear.getName());
                    toWear = null;
                }
            } else {
                toWear = null;
            }
        }
    }

    private EquipmentPreset getEquipmentAsPreset() {
        EquipmentPreset.Builder builder = new EquipmentPreset.Builder();
        for (EquipmentSlot slot : EquipmentSlot.values()) {
            Item item = provider.getEquipment().getItemInSlot(slot.slot);
            if (item != null) {
                builder.addItem(new SlayerWornItem(item.getName(), slot, item.getAmount(), item.getAmount() > 1, true));
            }
        }
        return builder.build();
    }

    @Override
    public void receivedBroadcast(Broadcast broadcast) {
        switch (broadcast.getKey()) {
            case "request-equipment-update":
                currentPreset = cachedPreset;
                if (RuntimeVariables.currentTask != null) {
                    for (SlayerWornItem item : RuntimeVariables.currentTask.getAllWornItems()) {
                        currentPreset.overrideItem(item);
                    }
                }
                // FIX: Clear pending requests when equipment updates
                pendingBankRequests.clear();
                break;

            case "bank-request-completed":
                // FIX: Clear pending requests when bank operation completes
                if (broadcast.getMessage() instanceof SlayerWornItem) {
                    SlayerWornItem item = (SlayerWornItem) broadcast.getMessage();
                    String itemKey = item.getName() + "_" + item.getSlot();
                    pendingBankRequests.remove(itemKey);
                }
                break;

            case "need-slayer-task":
                // FIX: Clear equipment requests when we need new task
                boolean needTask = (boolean) broadcast.getMessage();
                if (needTask) {
                    pendingBankRequests.clear();
                    toWear = null;
                }
                break;
        }
    }
}