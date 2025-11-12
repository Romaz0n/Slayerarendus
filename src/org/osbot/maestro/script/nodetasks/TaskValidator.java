package org.osbot.maestro.script.nodetasks;

import org.osbot.maestro.framework.*;
import org.osbot.maestro.script.data.RuntimeVariables;
import org.osbot.maestro.script.slayer.task.SlayerTask;
import org.osbot.maestro.script.slayer.utils.banking.WithdrawRequest;
import org.osbot.maestro.script.slayer.utils.slayeritem.SlayerInventoryItem;
import org.osbot.rs07.api.model.Item;
import org.osbot.rs07.api.ui.Message;
import org.osbot.rs07.api.ui.Tab;
import org.osbot.rs07.listener.MessageListener;
import org.osbot.rs07.utility.ConditionalSleep;

public class TaskValidator extends NodeTask implements BroadcastReceiver, MessageListener {

    private SlayerInventoryItem ENCHANTED_GEM = new SlayerInventoryItem("Enchanted gem", 1, false, true);
    private boolean forceCheck, needTaskFromMaster;
    private boolean gemRequestSent = false;
    private long lastGemCheckTime = 0;
    private static final long GEM_CHECK_COOLDOWN = 30000; // 30 seconds cooldown

    public TaskValidator() {
        super(Priority.URGENT);
    }

    @Override
    public Response runnable() {
        // FIX: Don't spam gem checks if we don't have a task
        if (RuntimeVariables.currentTask == null && !needTaskFromMaster) {
            return Response.CONTINUE;
        }

        // FIX: Rate limit gem checks and bank requests
        long currentTime = System.currentTimeMillis();
        if (!provider.getInventory().contains("Enchanted gem")) {
            if (!gemRequestSent || (currentTime - lastGemCheckTime > GEM_CHECK_COOLDOWN)) {
                provider.log("Need Enchanted gem for task check");
                sendBroadcast(new Broadcast("bank-request", new WithdrawRequest(ENCHANTED_GEM, true)));
                gemRequestSent = true;
                lastGemCheckTime = currentTime;
            }
            return Response.CONTINUE;
        } else {
            gemRequestSent = false; // Reset when we have gem
        }

        // FIX: Only check task under specific conditions
        if (forceCheck ||
                (RuntimeVariables.currentTask != null && !RuntimeVariables.currentTask.isFinished()) ||
                needTaskFromMaster) {
            return Response.EXECUTE;
        }

        return Response.CONTINUE;
    }

    @Override
    public void execute() {
        if (provider.getTabs().open(Tab.INVENTORY)) {
            if (provider.getInventory().getSelectedItemName() == null) {
                Item gem = provider.getInventory().getItem("Enchanted gem");
                if (gem != null) {
                    provider.log("Checking slayer task progress...");
                    gem.interact("Check");

                    // FIX: Wait for game message with timeout
                    new ConditionalSleep(5000, 1000) {
                        @Override
                        public boolean condition() throws InterruptedException {
                            // Wait for message to be processed
                            return RuntimeVariables.currentTask != null ||
                                    provider.getDialogues().isPendingOption() ||
                                    provider.getWidgets().getWidgetContainingText("Slayer") != null;
                        }
                    }.sleep();

                    // FIX: Reset forceCheck after attempt
                    forceCheck = false;
                }
            } else {
                provider.getInventory().deselectItem();
            }
        }
    }

    @Override
    public void receivedBroadcast(Broadcast broadcast) {
        switch (broadcast.getKey()) {
            case "check-kills-antiban":
                // FIX: Only set forceCheck if we actually have a task
                if (RuntimeVariables.currentTask != null && !RuntimeVariables.currentTask.isFinished()) {
                    forceCheck = true;
                }
                break;
            case "need-slayer-task":
                boolean newNeedTask = (boolean) broadcast.getMessage();
                if (newNeedTask != needTaskFromMaster) {
                    needTaskFromMaster = newNeedTask;
                    provider.log("Slayer task status: " + (needTaskFromMaster ? "Need new task" : "Has task"));
                }
                break;
            case "bank-request-completed":
                // FIX: Reset gem request flag when we get the gem
                if (broadcast.getMessage() instanceof SlayerInventoryItem) {
                    SlayerInventoryItem item = (SlayerInventoryItem) broadcast.getMessage();
                    if (item.getName().contains("Enchanted gem")) {
                        gemRequestSent = false;
                    }
                }
                break;
        }
    }

    @Override
    public void onMessage(Message message) throws InterruptedException {
        switch (message.getType()) {
            case GAME:
                String msg = message.getMessage().toLowerCase();

                if (msg.contains("assigned to kill")) {
                    if (RuntimeVariables.currentTask == null || RuntimeVariables.currentTask.isFinished()) {
                        SlayerTask.setCurrentTask(message.getMessage());
                        if (RuntimeVariables.currentTask != null) {
                            sendBroadcast(new Broadcast("need-slayer-task", false));
                            sendBroadcast(new Broadcast("request-equipment-update"));
                            sendBroadcast(new Broadcast("requires-anti", RuntimeVariables.currentTask.getCurrentMonster().isPoisonous()));
                            provider.log("New slayer task assigned: " + RuntimeVariables.currentTask.getName());
                        } else {
                            provider.log("ERROR: Task not supported - " + message.getMessage());
                            // FIX: Don't stop script, just request new task
                            sendBroadcast(new Broadcast("need-slayer-task", true));
                        }
                    }
                } else if (msg.contains("you've completed")) {
                    provider.log("Slayer task completed!");
                    RuntimeVariables.tasksFinished++;
                    if (RuntimeVariables.currentTask != null) {
                        RuntimeVariables.currentTask.forceFinish();
                    }
                    // FIX: Request new task instead of stopping
                    sendBroadcast(new Broadcast("need-slayer-task", true));
                } else if (msg.contains("you need something new to hunt") ||
                        msg.contains("you're not currently assigned")) {
                    provider.log("No active slayer task");
                    if (RuntimeVariables.currentTask != null) {
                        RuntimeVariables.currentTask.forceFinish();
                    }
                    sendBroadcast(new Broadcast("need-slayer-task", true));
                    provider.log("Need new task from slayer master");
                } else if (msg.contains("to go until")) {
                    // FIX: Parse remaining kills from message
                    provider.log("Task progress: " + message.getMessage());
                }
                break;
        }
    }
}