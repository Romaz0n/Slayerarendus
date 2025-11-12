package org.osbot.maestro.script.nodetasks;

import org.osbot.maestro.framework.*;
import org.osbot.maestro.script.data.Config;
import org.osbot.maestro.script.data.RuntimeVariables;
import org.osbot.maestro.script.slayer.utils.banking.BankRequest;
import org.osbot.maestro.script.slayer.utils.banking.BankRequestManager;
import org.osbot.maestro.script.slayer.utils.banking.DepositRequest;
import org.osbot.maestro.script.slayer.utils.banking.WithdrawRequest;
import org.osbot.maestro.script.slayer.utils.events.BankItemDepositEvent;
import org.osbot.maestro.script.slayer.utils.events.BankItemWithdrawEvent;
import org.osbot.maestro.script.slayer.utils.events.EntityInteractionEvent;
import org.osbot.rs07.api.filter.Filter;
import org.osbot.rs07.api.model.RS2Object;
import org.osbot.rs07.event.WebWalkEvent;
import org.osbot.rs07.event.webwalk.PathPreferenceProfile;
import org.osbot.rs07.utility.Condition;
import org.osbot.rs07.utility.ConditionalSleep;

import java.util.LinkedList;

public class BankHandler extends NodeTask implements BroadcastReceiver {

    private final BankRequestManager manager;
    private int errorCount = 0;
    private static final int MAX_ERROR_COUNT = 3;

    public BankHandler() {
        super(Priority.HIGH);
        this.manager = new BankRequestManager();
    }

    @Override
    public Response runnable() throws InterruptedException {
        try {
            if (errorCount > 0) {
                errorCount = 0;
            }

            boolean bankOpen = provider.getBank() != null && provider.getBank().isOpen();
            boolean hasRequests = manager.requestPending();

            if (bankOpen || hasRequests) {
                return Response.EXECUTE;
            }

            return Response.CONTINUE;

        } catch (Exception e) {
            errorCount++;
            if (errorCount >= MAX_ERROR_COUNT) {
                errorCount = 0;
            }
            return Response.CONTINUE;
        }
    }

    @Override
    protected void execute() throws InterruptedException {
        try {
            if (provider.getBank() == null) {
                return;
            }

            boolean bankOpen = provider.getBank().isOpen();

            if (!bankOpen) {
                openBankSimple();
            } else {
                processBankRequestsRobust();
            }

        } catch (Exception e) {
            errorCount++;
            if (errorCount >= MAX_ERROR_COUNT) {
                provider.log("BankHandler in error state, resetting...");
                errorCount = 0;
                safelyCloseBank();
                // FIX: Always flush manager on critical error
                try {
                    manager.flush();
                } catch (Exception ex) {
                    // Ignore flush errors
                }
            }
        }
    }

    private void openBankSimple() {
        try {
            RS2Object bank = getClosestBank();
            if (bank == null) {
                walkToBankSimple();
                return;
            }

            provider.log("Opening bank: " + bank.getName());
            EntityInteractionEvent bankInteraction = new EntityInteractionEvent(bank, "Bank");
            bankInteraction.setWalkTo(true);

            provider.execute(bankInteraction);

            new ConditionalSleep(8000) {
                @Override
                public boolean condition() throws InterruptedException {
                    return provider.getBank() != null && provider.getBank().isOpen();
                }
            }.sleep();

        } catch (Exception e) {
            provider.log("Open bank simple failed: " + e.getMessage());
        }
    }

    private void processBankRequestsRobust() {
        try {
            // FIX: Get requests with comprehensive null protection
            LinkedList<BankRequest> requests = null;

            try {
                requests = manager.getOptimizedList(provider);
            } catch (Exception e) {
                provider.log("CRITICAL: Error getting bank requests: " + e.getMessage());
                emergencyFlush();
                return;
            }

            // FIX: Comprehensive null and empty checks
            if (requests == null) {
                provider.log("Bank requests list is NULL, emergency flush");
                emergencyFlush();
                return;
            }

            if (requests.isEmpty()) {
                provider.log("No bank requests to process, closing bank");
                safelyCloseBank();
                emergencyFlush();
                return;
            }

            provider.log("Processing " + requests.size() + " bank requests");

            // FIX: Process requests with individual error handling
            boolean anySuccess = false;
            for (BankRequest request : requests) {
                if (request == null) {
                    provider.log("Skipping null bank request");
                    continue;
                }

                try {
                    if (processSingleRequest(request)) {
                        anySuccess = true;
                    }

                    // Small delay between requests
                    try {
                        Thread.sleep(300);
                    } catch (InterruptedException e) {
                        Thread.currentThread().interrupt();
                        break;
                    }

                } catch (Exception e) {
                    provider.log("Error processing single request: " + e.getMessage());
                }
            }

            if (anySuccess) {
                provider.log("Bank requests completed successfully");
            } else {
                provider.log("All bank requests failed, emergency flush");
            }

            // FIX: Always flush after processing
            emergencyFlush();

        } catch (Exception e) {
            provider.log("Fatal error in processBankRequests: " + e.getMessage());
            emergencyFlush();
        }
    }

    private boolean processSingleRequest(BankRequest request) {
        try {
            if (request instanceof WithdrawRequest) {
                WithdrawRequest withdrawRequest = (WithdrawRequest) request;
                provider.log("Withdrawing: " + withdrawRequest.getItemName() + " x" + withdrawRequest.getAmount());

                BankItemWithdrawEvent withdrawEvent = new BankItemWithdrawEvent(withdrawRequest);
                provider.execute(withdrawEvent);

                // Wait for completion
                new ConditionalSleep(3000) {
                    @Override
                    public boolean condition() throws InterruptedException {
                        return withdrawEvent.hasFinished() || withdrawEvent.hasFailed();
                    }
                }.sleep();

                if (withdrawEvent.hasFailed()) {
                    provider.log("Withdraw failed for: " + withdrawRequest.getItemName());
                    return false;
                }
                return true;

            } else if (request instanceof DepositRequest) {
                DepositRequest depositRequest = (DepositRequest) request;
                provider.log("Depositing: " + depositRequest.getItemName());

                BankItemDepositEvent depositEvent = new BankItemDepositEvent(depositRequest);
                provider.execute(depositEvent);

                // Wait for completion
                new ConditionalSleep(3000) {
                    @Override
                    public boolean condition() throws InterruptedException {
                        return depositEvent.hasFinished() || depositEvent.hasFailed();
                    }
                }.sleep();

                if (depositEvent.hasFailed()) {
                    provider.log("Deposit failed for: " + depositRequest.getItemName());
                    return false;
                }
                return true;
            }

        } catch (Exception e) {
            provider.log("Error in processSingleRequest: " + e.getMessage());
        }
        return false;
    }

    private void emergencyFlush() {
        try {
            provider.log("Performing emergency flush...");
            manager.flush();
            provider.log("Emergency flush completed");
        } catch (Exception e) {
            provider.log("Emergency flush failed: " + e.getMessage());
            // Last resort - create new manager
            try {
                // Use reflection to reset manager if possible
                manager.getClass().getMethod("clear").invoke(manager);
            } catch (Exception ex) {
                provider.log("Could not reset manager");
            }
        }
    }

    private void walkToBankSimple() {
        try {
            provider.log("Walking to bank...");
            WebWalkEvent walkToBank = new WebWalkEvent(Config.GAME_BANKS);
            walkToBank.setBreakCondition(new Condition() {
                @Override
                public boolean evaluate() {
                    return getClosestBank() != null;
                }
            });
            provider.execute(walkToBank);
        } catch (Exception e) {
            provider.log("Walk to bank failed: " + e.getMessage());
        }
    }

    private RS2Object getClosestBank() {
        try {
            return provider.getObjects().closest(new Filter<RS2Object>() {
                @Override
                public boolean match(RS2Object obj) {
                    try {
                        if (obj == null || obj.getName() == null) return false;
                        String name = obj.getName().toLowerCase();
                        return (name.contains("bank") || name.contains("booth") || name.contains("chest"))
                                && provider.getMap().canReach(obj);
                    } catch (Exception e) {
                        return false;
                    }
                }
            });
        } catch (Exception e) {
            return null;
        }
    }

    private void safelyCloseBank() {
        try {
            if (provider.getBank() != null && provider.getBank().isOpen()) {
                provider.getBank().close();
                provider.log("Bank closed safely");
            }
        } catch (Exception e) {
            // Ignore close errors
        }
    }

    @Override
    public void receivedBroadcast(Broadcast broadcast) {
        try {
            if (broadcast != null && "bank-request".equals(broadcast.getKey())) {
                BankRequest request = (BankRequest) broadcast.getMessage();
                if (request != null) {
                    manager.addRequest(request);
                    provider.log("Received bank request: " + request.getClass().getSimpleName());
                } else {
                    provider.log("Received null bank request");
                }
            }
        } catch (Exception e) {
            provider.log("Error processing broadcast: " + e.getMessage());
        }
    }
}